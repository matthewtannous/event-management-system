package com.mat.Backend;


import com.mat.Backend.application.announcement.AnnouncementEventBroadcaster;
import com.mat.application.grpc.v1.*;
import io.grpc.*;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.grpc.server.lifecycle.GrpcServerStartedEvent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Talks to the real gRPC server over the network, while changing data through REST,
 * to show that both APIs share the same service layer.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GrpcIntegrationTests {

    /**
     * Captures the random port the gRPC server picked (spring.grpc.server.port=0).
     */
    @TestConfiguration
    static class GrpcPort {
        static final AtomicInteger port = new AtomicInteger();

        @Bean
        Object grpcPortListener() {
            return new Object() {
                @EventListener
                void onStart(GrpcServerStartedEvent event) {
                    port.set(event.getPort());
                }
            };
        }
    }

    @Autowired
    private Environment environment;
    @Autowired
    private AnnouncementEventBroadcaster broadcaster;

    private final HttpClient http = HttpClient.newHttpClient();
    private ManagedChannel channel;

    @BeforeEach
    void openChannel() {
        channel = ManagedChannelBuilder.forAddress("localhost", GrpcPort.port.get()).usePlaintext().build();
    }

    @AfterEach
    void closeChannel() throws InterruptedException {
        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    void eventMatchesRestData() throws Exception {
        // Create event from REST API
        long eventId = id(rest("POST", "/api/events", "{\"name\":\"gRPC test event\", \"description\":\"aaa\", \"fromTime\":\"2023-11-11T12:30:11\", \"toTime\":\"2024-11-11T12:30:22\",\"ticketPrice\":123,\"location\":\"In test\", \"capacity\": 1000, \"registered\": 1}"));

        // Check it exists when fetching from gRPC
        EventList eventList = EventServiceGrpc.newBlockingStub(channel).withDeadlineAfter(5, TimeUnit.SECONDS).getEvents(Null.getDefaultInstance());

        // Check that eventList contains newly created event
        assertThat(eventList.getEventsList()).anyMatch(event -> event.getId() == eventId && event.getName().equals("gRPC test event"));
    }

    @Test
    void errorsBecomeGrpcStatusCodes() {
        AnnouncementServiceGrpc.AnnouncementServiceBlockingStub stub = AnnouncementServiceGrpc.newBlockingStub(channel);

        assertThatThrownBy(() -> stub.getAnnouncement(GetAnnouncementRequest.newBuilder().setAnnouncementId(999_999).build())).isInstanceOfSatisfying(StatusRuntimeException.class, e -> {
            assertThat(e.getStatus().getCode()).isEqualTo(Status.Code.NOT_FOUND);
            assertThat(e.getStatus().getDescription()).isEqualTo("Announcement not found");
        });

        assertThatThrownBy(() -> stub.getAnnouncement(GetAnnouncementRequest.getDefaultInstance())).isInstanceOfSatisfying(StatusRuntimeException.class, e -> assertThat(e.getStatus().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT));
    }

    private String rest(String method, String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + environment.getProperty("local.server.port") + path)).header("Content-Type", "application/json").method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json)).build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).as(method + " " + path + " -> " + response.body()).isBetween(200, 299);
        return response.body();
    }

    private static void waitUntil(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!condition.getAsBoolean()) {
            assertThat(System.nanoTime()).as("condition not met within 5s").isLessThan(deadline);
            Thread.sleep(20);
        }
    }

    private long id(String body) {
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(body);
        assertThat(m.find()).isTrue();
        return Long.parseLong(m.group(1));
    }
}

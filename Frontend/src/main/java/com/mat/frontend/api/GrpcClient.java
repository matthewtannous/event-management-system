package com.mat.frontend.api;

import com.mat.application.grpc.v1.*;
import com.mat.frontend.api.dto.AnnouncementChange;
import com.mat.frontend.api.dto.AnnouncementResponse;
import com.mat.frontend.api.dto.AnnouncementResponseDetailed;
import com.mat.frontend.api.dto.EventResponse;
import io.grpc.Context;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.netty.NettyChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class GrpcClient {
    public static final String HOST = System.getProperty("grpc.host", "localhost");
    public static final int PORT = Integer.getInteger("grpc.port", 9090);
    private static final long DEADLINE_SECONDS = 5;

    // Channel for the app
    private static final ManagedChannel channel = NettyChannelBuilder.forAddress(HOST, PORT)
            .usePlaintext()
            .build();

    private GrpcClient() {
    }

    /* Events */
    /* Unary calls */
    public static List<EventResponse> getEvents() {
        return call(() -> EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getEvents(Null.getDefaultInstance())
                .getEventsList()
                .stream()
                .map(GrpcMapper::toEventResponse).toList());
    }

    public static EventResponse getEvent(Long id) {
        Event e = call(() -> EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getEvent(GetEventRequest.newBuilder().setEventId(id).build()));

        return GrpcMapper.toEventResponse(e);
    }

    public static EventResponse createEvent(String name, String description, LocalDateTime fromTime, LocalDateTime toTime, Double ticketPrice, String location, Integer capacity, Integer registered) {
        Event e = call(() -> EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .createEvent(GrpcMapper.toSetEventRequest(name, description, fromTime, toTime, ticketPrice, location, capacity, registered)));

        return GrpcMapper.toEventResponse(e);
    }

    public static EventResponse updateEvent(Long id, String name, String description, LocalDateTime fromTime, LocalDateTime toTime, Double ticketPrice, String location, Integer capacity, Integer registered) {
        Event e = call(() -> EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .updateEvent(GrpcMapper.toUpdateEventRequest(id, name, description, fromTime, toTime, ticketPrice, location, capacity, registered)));

        return GrpcMapper.toEventResponse(e);
    }

    public static void deleteEvent(Long id) {
        EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .deleteEvent(DeleteEventRequest.newBuilder().setEventId(id).build());
    }

    // Other for Events (get users)
    public static List<EventResponse> getEventsWithUserParticipating(Long userId) {
        return call(() -> EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getEventsWithUserParticipating(GetEventsWithUserRequest.newBuilder().setUserId(userId).build())
                .getEventsList()
                .stream()
                .map(GrpcMapper::toEventResponse).toList());
    }

    public static List<EventResponse> getEventsWithUserOrganizing(Long userId) {
        return call(() -> EventServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getEventsWithUserOrganizing(GetEventsWithUserRequest.newBuilder().setUserId(userId).build())
                .getEventsList()
                .stream()
                .map(GrpcMapper::toEventResponse).toList());
    }

    /* Announcements */
    public static List<AnnouncementResponse> getAnnouncements() {
        return call(() -> AnnouncementServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getAnnouncements(Null.getDefaultInstance())
                .getAnnouncementsList()
                .stream()
                .map(GrpcMapper::toAnnouncementResponse)
                .toList());
    }

    public static AnnouncementResponse getAnnouncement(Long id) {
        Announcement announcement = call(() -> AnnouncementServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getAnnouncement(GetAnnouncementRequest.newBuilder().setAnnouncementId(id).build()));

        return GrpcMapper.toAnnouncementResponse(announcement);
    }

    public static AnnouncementResponse createAnnouncement(String message, boolean isPublic, Long userId, Long eventId) {
        Announcement announcement = call(() -> AnnouncementServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .createAnnouncement(GrpcMapper.toSetAnnouncementRequest(message, isPublic, userId, eventId)));

        return GrpcMapper.toAnnouncementResponse(announcement);
    }

    public static AnnouncementResponse updateAnnouncement(Long id, String message, boolean isPublic, Long userId, Long eventId) {
        Announcement announcement = call(() -> AnnouncementServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .updateAnnouncement(GrpcMapper.toUpdateAnnouncementRequest(id, message, isPublic, userId, eventId)));

        return GrpcMapper.toAnnouncementResponse(announcement);
    }

    public static void deleteAnnouncement(Long id) {
        AnnouncementServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .deleteAnnouncement(DeleteAnnouncementRequest.newBuilder().setAnnouncementId(id).build());
    }

    public static List<AnnouncementResponseDetailed> getAnnouncementsForEvent(Long eventId, boolean onlyPublic) {
        return call(() -> AnnouncementServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getAnnouncementsByEvent(GetAnnouncementsByEventRequest.newBuilder().setEventId(eventId).setOnlyPublic(onlyPublic).build())
                .getAnnouncementsList()
                .stream()
                .map(GrpcMapper::toAnnouncementDetailedResponse)
                .toList());
    }

    /* Helpers */
    private interface GrpcCall<T> {
        T run();
    }

    private static <T> T call(GrpcCall<T> grpcCall) {
        try {
            return grpcCall.run();
        } catch (StatusRuntimeException e) {
            throw toApiException(e);
        }
    }

    // Map gRPC status codes onto the HTTP-style codes the rest of the app already understands.
    private static ApiException toApiException(Throwable t) {
        Status status = Status.fromThrowable(t);
        String description = status.getDescription() != null ? status.getDescription() : status.getCode().name();
        return switch (status.getCode()) {
            case UNAVAILABLE -> new ApiException(0, "Could not connect to gRPC server at " + HOST + ":" + PORT);
            case DEADLINE_EXCEEDED -> new ApiException(0, "gRPC server did not answer in time");
            case NOT_FOUND -> new ApiException(404, description);
            case INVALID_ARGUMENT -> new ApiException(400, description);
            case ALREADY_EXISTS, FAILED_PRECONDITION -> new ApiException(409, description);
            case UNAUTHENTICATED -> new ApiException(401, description);
            case PERMISSION_DENIED -> new ApiException(403, description);
            default -> new ApiException(500, "gRPC error: " + description);
        };
    }

    /* Server streaming */

    /**
     * A live stream that can be stopped.
     */
    @FunctionalInterface
    public interface Subscription extends AutoCloseable {
        @Override
        void close();
    }

    /**
     * Closes the connection; call when the application exits.
     */
    public static void shutdown() {
        channel.shutdownNow();
    }

    public static Subscription watchAnnouncementsForEvent(
            Long eventId,
            boolean onlyPublic,
            Consumer<AnnouncementChange> onChange,
            Consumer<ApiException> onError
    ) {

        WatchAnnouncementsRequest.Builder request = WatchAnnouncementsRequest.newBuilder();
        if (eventId != null) {
            request.setEventId(eventId);
        }

        request.setOnlyPublic(onlyPublic);

        // Running the call inside a cancellable context lets us cancel it later from any thread.
        Context.CancellableContext context = Context.current().withCancellation();

        context.run(
                () -> AnnouncementServiceGrpc
                        .newStub(channel)
                        .watchAnnouncementsForEvent(
                                request.build(),
                                new StreamObserver<AnnouncementEvent>() {
                                    @Override
                                    public void onNext(AnnouncementEvent annoucementEvent) {
                                        onChange.accept(new AnnouncementChange(
                                                annoucementEvent.getType().name(),
                                                GrpcMapper.toAnnouncementResponse(annoucementEvent.getAnnouncement()),
                                                GrpcMapper.toLocalDateTime(annoucementEvent.getOccurredAt())
                                        ));
                                    }

                                    @Override
                                    public void onError(Throwable t) {
                                        if (!context.isCancelled()) {
                                            onError.accept(toApiException(t));
                                        }
                                    }

                                    @Override
                                    public void onCompleted() {
                                    }
                                }));

        return () -> context.cancel(null);
    }
}
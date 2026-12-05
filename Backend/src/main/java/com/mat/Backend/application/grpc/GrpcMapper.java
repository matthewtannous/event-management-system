package com.mat.Backend.application.grpc;

import com.mat.Backend.application.event.EventRequest;
import com.mat.Backend.application.event.EventResponse;
import com.mat.application.grpc.v1.DateTime;
import com.mat.application.grpc.v1.Event;
import com.mat.application.grpc.v1.SetEventRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Converts the service layer's DTOs into protobuf messages.
 */
@Component
public class GrpcMapper {

    /**
     * Converts EventResponse to protobuf Event
     *
     * @param event the event built by EventService
     * @return the data as a protobuf
     */
    public static Event toProto(EventResponse event) {
        return Event.newBuilder()
                .setId(event.id())
                .setName(event.name())
                .setDescription(event.description())
                .setFromTime(toProto(event.fromTime()))
                .setToTime(toProto(event.toTime()))
                .setTicketPrice(event.ticketPrice())
                .setLocation(event.location())
                .setCapacity(event.capacity())
                .setRegistered(event.registered())
                .build();
    }

    public static EventRequest toProto(SetEventRequest event) {
        return new EventRequest(
                event.getName(),
                event.getDescription(),
                toLocalDateTime(event.getFromTime()),
                toLocalDateTime(event.getToTime()),
                event.getTicketPrice(),
                event.getLocation(),
                event.getCapacity(),
                event.getRegistered()
        );
    }

    public static DateTime toProto(LocalDateTime localDateTime) {
        return DateTime.newBuilder()
                .setYear(localDateTime.getYear())
                .setMonth(localDateTime.getMonthValue())
                .setDay(localDateTime.getDayOfMonth())
                .setHour(localDateTime.getHour())
                .setMinute(localDateTime.getMinute())
                .setSeconds(localDateTime.getSecond())
                .build();
    }

    public static LocalDateTime toLocalDateTime(DateTime dateTime) {
        return LocalDateTime.of(
                dateTime.getYear(),
                dateTime.getMonth(),
                dateTime.getDay(),
                dateTime.getHour(),
                dateTime.getMinute(),
                dateTime.hasSeconds() ? dateTime.getSeconds() : 0
        );
    }
}

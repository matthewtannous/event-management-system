package com.mat.frontend.api;

import com.mat.application.grpc.v1.DateTime;
import com.mat.application.grpc.v1.Event;
import com.mat.application.grpc.v1.SetEventRequest;
import com.mat.application.grpc.v1.UpdateEventRequest;
import com.mat.frontend.api.dto.EventResponse;

import java.time.LocalDateTime;

public class GrpcMapper {

    /* From proto */
    public static EventResponse toEventResponse(Event event) {
        return new EventResponse(
                event.getId(),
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

    public static SetEventRequest toSetEventRequest(String name, String description, LocalDateTime fromTime, LocalDateTime toTime, Double ticketPrice, String location, Integer capacity, Integer registered) {
        return SetEventRequest.newBuilder()
                .setName(name)
                .setDescription(description)
                .setFromTime(toProto(fromTime))
                .setToTime(toProto(toTime))
                .setTicketPrice(ticketPrice)
                .setLocation(location)
                .setCapacity(capacity)
                .setRegistered(registered)
                .build();
    }

    public static UpdateEventRequest toUpdateEventRequest(Long id, String name, String description, LocalDateTime fromTime, LocalDateTime toTime, Double ticketPrice, String location, Integer capacity, Integer registered) {
        return UpdateEventRequest.newBuilder()
                .setEventId(id)
                .setRequest(toSetEventRequest(name, description, fromTime, toTime, ticketPrice, location, capacity, registered))
                .build();
    }

    /* To proto */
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
}

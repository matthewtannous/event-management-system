package com.mat.frontend.api;

import com.mat.application.grpc.v1.DateTime;
import com.mat.application.grpc.v1.Event;
import com.mat.frontend.api.dto.EventResponse;

import java.time.LocalDateTime;

public class GrpcMapper {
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
}

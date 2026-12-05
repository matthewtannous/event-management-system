package com.mat.Backend.application.grpc;

import com.mat.Backend.application.announcement.AnnouncementChangedEvent;
import com.mat.Backend.application.announcement.AnnouncementRequest;
import com.mat.Backend.application.announcement.AnnouncementResponse;
import com.mat.Backend.application.announcement.AnnouncementResponseDetailed;
import com.mat.Backend.application.event.EventRequest;
import com.mat.Backend.application.event.EventResponse;
import com.mat.application.grpc.v1.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Converts the service layer's DTOs into protobuf messages.
 */
@Component
public class GrpcMapper {

    /* Event */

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

    public static EventRequest toEventRequest(SetEventRequest event) {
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

    /* LocalDateTime */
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

    /* Announcement */
    public static Announcement toProto(AnnouncementResponse announcement) {
        return Announcement.newBuilder()
                .setId(announcement.id())
                .setMessage(announcement.message())
                .setIsPublic(announcement.isPublic())
                .setUserId(announcement.userId())
                .setEventId(announcement.eventId())
                .setCreatedAt(toProto(announcement.createdAt()))
                .build();
    }

    public static AnnouncementRequest toAnnouncementRequest(SetAnnouncementRequest request) {
        return new AnnouncementRequest(
                request.getMessage(),
                request.getIsPublic(),
                request.getUserId(),
                request.getEventId()
        );
    }


    public static AnnouncementDetailed toProto(AnnouncementResponseDetailed announcement) {
        return AnnouncementDetailed.newBuilder()
                .setId(announcement.id())
                .setMessage(announcement.message())
                .setIsPublic(announcement.isPublic())
                .setUserId(announcement.userId())
                .setEventId(announcement.eventId())
                .setCreatedAt(toProto(announcement.createdAt()))
                .setUsername(announcement.username())
                .build();
    }

    public static AnnouncementEvent toProto(AnnouncementChangedEvent e) {
        return AnnouncementEvent.newBuilder()
                .setType(AnnouncementEvent.Type.valueOf(e.type().name()))
                .setAnnouncement(toProto(e.announcement()))
                .setOccurredAt(toProto(e.occurredAt()))
                .build();
    }
}

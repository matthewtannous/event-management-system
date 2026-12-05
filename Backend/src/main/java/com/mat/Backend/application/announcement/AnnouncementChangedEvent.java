package com.mat.Backend.application.announcement;

import java.time.LocalDateTime;

public record AnnouncementChangedEvent(Type type, AnnouncementResponse announcement, LocalDateTime occurredAt) {
    public enum Type {CREATED, UPDATED, DELETED}

    public AnnouncementChangedEvent(Type type, AnnouncementResponse announcement) {
        this(type, announcement, LocalDateTime.now());
    }
}

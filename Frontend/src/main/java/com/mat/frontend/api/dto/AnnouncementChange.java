package com.mat.frontend.api.dto;

import java.time.LocalDateTime;

public record AnnouncementChange(String type, AnnouncementResponse announcement, LocalDateTime occurredAt) {
}

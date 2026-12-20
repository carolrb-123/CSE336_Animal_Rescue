package com.rescue.core.proxy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record AuditLogEntry(
        LocalDateTime timestamp,
        String username,
        String role,
        String resource,
        Operation operation,
        String outcome,
        String details
) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String formattedTimestamp() {
        return timestamp.format(FORMATTER);
    }
}
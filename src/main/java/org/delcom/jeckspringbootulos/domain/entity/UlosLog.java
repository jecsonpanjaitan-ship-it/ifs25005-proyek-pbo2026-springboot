package org.delcom.jeckspringbootulos.domain.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public record UlosLog(
        Integer id,
        Integer ulosId,
        Integer userId,
        LogType logType,
        String eventName,
        LocalDate logDate,
        String note,
        String proofPath,
        LocalDateTime createdAt
) {
    public UlosLog {
        Objects.requireNonNull(ulosId, "ulosId");
        Objects.requireNonNull(userId, "userId");
        Objects.requireNonNull(logType, "logType");
        Objects.requireNonNull(logDate, "logDate");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    public UlosLog withId(Integer newId) {
        return new UlosLog(
                newId, ulosId, userId, logType, eventName, logDate, note, proofPath, createdAt);
    }
}

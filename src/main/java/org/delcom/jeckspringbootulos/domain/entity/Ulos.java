package org.delcom.jeckspringbootulos.domain.entity;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.Objects;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;

public record Ulos(
        Integer id,
        String name,
        String type,
        String ceremonialUse,
        String origin,
        String dominantColor,
        int quantity,
        UlosCondition condition,
        Integer acquiredYear,
        String imagePath,
        LocalDateTime updatedAt
) {
    public Ulos {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(ceremonialUse, "ceremonialUse");
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (name.isBlank() || type.isBlank() || ceremonialUse.isBlank()) {
            throw new ValidationException("Nama, jenis, dan fungsi adat wajib diisi");
        }
        if (quantity < 0) {
            throw new ValidationException("Jumlah minimal 0");
        }
        int currentYear = Year.now().getValue();
        if (acquiredYear != null && (acquiredYear < 1900 || acquiredYear > currentYear)) {
            throw new ValidationException("Tahun perolehan tidak valid");
        }
    }

    public Ulos withId(Integer newId) {
        return new Ulos(
                newId, name, type, ceremonialUse, origin, dominantColor,
                quantity, condition, acquiredYear, imagePath, updatedAt);
    }

    public Ulos withCondition(UlosCondition newCondition) {
        return new Ulos(
                id, name, type, ceremonialUse, origin, dominantColor,
                quantity, newCondition, acquiredYear, imagePath, updatedAt);
    }

    public Ulos withUpdatedAt(LocalDateTime newUpdatedAt) {
        return new Ulos(
                id, name, type, ceremonialUse, origin, dominantColor,
                quantity, condition, acquiredYear, imagePath, newUpdatedAt);
    }
}

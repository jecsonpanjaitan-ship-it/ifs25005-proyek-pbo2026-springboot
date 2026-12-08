package org.delcom.jeckspringbootulos.domain.entity;

import java.time.LocalDate;

public record AdviceRequest(String event, String role, LocalDate eventDate, String note) {
}

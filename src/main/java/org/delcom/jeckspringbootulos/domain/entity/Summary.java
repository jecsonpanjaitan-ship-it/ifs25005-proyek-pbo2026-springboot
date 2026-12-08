package org.delcom.jeckspringbootulos.domain.entity;

public record Summary(int totalTypes, int totalQuantity, int needCare, int usageLast30Days,
                      String mostUsed) {
}

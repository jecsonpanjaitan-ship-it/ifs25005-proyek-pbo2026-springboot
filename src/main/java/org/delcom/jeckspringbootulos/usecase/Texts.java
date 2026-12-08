package org.delcom.jeckspringbootulos.usecase;

final class Texts {

    private Texts() {
    }

    static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    static String requireText(String value, String message) {
        if (blank(value)) {
            throw new org.delcom.jeckspringbootulos.domain.exception.ValidationException(message);
        }
        return value.strip();
    }

    static String trimToNull(String value) {
        return blank(value) ? null : value.strip();
    }
}

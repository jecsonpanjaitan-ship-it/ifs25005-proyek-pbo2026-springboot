package org.delcom.jeckspringbootulos.domain.entity;

import java.util.List;

/** Daftar jenis ulos yang ditawarkan di form. */
public final class UlosType {

    public static final List<String> ALL = List.of(
            "Ragidup", "Sadum", "Mangiring", "Bintang Maratur", "Sibolang",
            "Ragi Hotang", "Sitoluntuho", "Bolean", "Lainnya");

    private UlosType() {
    }
}

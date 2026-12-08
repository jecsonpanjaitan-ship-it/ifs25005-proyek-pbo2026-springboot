package org.delcom.jeckspringbootulos.support;

import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.repository.IPasswordHasher;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Objek bantu bersama untuk test (tanpa database). */
public final class Fixtures {

    private Fixtures() {
    }

    /** Selasa 2026-12-08 10:00 waktu Bangkok. */
    public static Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-08T03:00:00Z"), ZoneId.of("Asia/Bangkok"));
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(clock());
    }

    public static IPasswordHasher hasher() {
        return new IPasswordHasher() {
            @Override
            public String hash(String raw) {
                return "h:" + raw;
            }

            @Override
            public boolean matches(String raw, String hash) {
                return hash.equals("h:" + raw);
            }
        };
    }

    public static Ulos ulos(String name, String type, UlosCondition condition, int quantity) {
        return new Ulos(null, name, type, "Fungsi " + name, "Toba", "Merah", quantity, condition,
                2010, null, now());
    }
}

package org.delcom.jeckspringbootulos.config;

import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.User;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUserRepository;
import org.delcom.jeckspringbootulos.usecase.AuthUseCase;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Data contoh: akun ADMIN dari ROOT_*, enam ulos, dan tiga log pemakaian. */
public class SeedData {

    private static final String RAGIDUP = "Ulos Ragidup Silinggom";
    private static final String SADUM_CERIA = "Ulos Sadum Ceria";

    private final AuthUseCase auth;
    private final IUserRepository users;
    private final IUlosRepository ulosRepository;
    private final IUlosLogRepository logRepository;
    private final Clock clock;
    private final RootAccount root;

    /** Kredensial akun ADMIN awal (dari ROOT_*). */
    public record RootAccount(String username, String password, String fullName) {
    }

    public SeedData(AuthUseCase auth, IUserRepository users, IUlosRepository ulosRepository,
                    IUlosLogRepository logRepository, Clock clock, RootAccount root) {
        this.auth = auth;
        this.users = users;
        this.ulosRepository = ulosRepository;
        this.logRepository = logRepository;
        this.clock = clock;
        this.root = root;
    }

    public void seed() {
        auth.seedAdmin(root.username(), root.password(), root.fullName());
        if (!ulosRepository.findAll().isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        Map<String, Ulos> saved = new LinkedHashMap<>();
        add(saved, now, RAGIDUP, "Ragidup", "Upacara adat penting, simbol kehidupan", 2, UlosCondition.BAIK);
        add(saved, now, SADUM_CERIA, "Sadum", "Acara suka cita", 4, UlosCondition.BAIK);
        add(saved, now, "Ulos Mangiring Parompa", "Mangiring", "Penyambutan kelahiran anak", 3, UlosCondition.PERLU_RAWAT);
        add(saved, now, "Ulos Bintang Maratur", "Bintang Maratur", "Pemberian kepada keluarga, simbol kerukunan", 2, UlosCondition.BAIK);
        add(saved, now, "Ulos Sibolang", "Sibolang", "Acara duka cita", 2, UlosCondition.PERLU_RAWAT);
        add(saved, now, "Ulos Ragi Hotang", "Ragi Hotang", "Pernikahan adat dan mangulosi", 1, UlosCondition.BAIK);
        User admin = users.findByUsername(root.username() == null ? "" : root.username().strip()).orElse(null);
        if (admin == null) {
            return;
        }
        LocalDate today = LocalDate.now(clock);
        log(saved.get(SADUM_CERIA), admin, "Syukuran keluarga", today.minusDays(10), now);
        log(saved.get(SADUM_CERIA), admin, "Pesta tahun baru", today.minusDays(5), now);
        log(saved.get(RAGIDUP), admin, "Pernikahan kerabat", today.minusDays(20), now);
    }

    private void add(Map<String, Ulos> saved, LocalDateTime now, String name, String type,
                     String use, int quantity, UlosCondition condition) {
        saved.put(name, ulosRepository.save(new Ulos(null, name, type, use, "Toba", null,
                quantity, condition, null, null, now)));
    }

    private void log(Ulos ulos, User admin, String event, LocalDate date, LocalDateTime now) {
        logRepository.save(new UlosLog(null, ulos.id(), admin.id(), LogType.PAKAI, event, date, null, null, now));
    }
}
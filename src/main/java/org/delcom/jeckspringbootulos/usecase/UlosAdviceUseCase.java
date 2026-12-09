package org.delcom.jeckspringbootulos.usecase;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.domain.repository.IUlosAdviceService;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UlosAdviceUseCase {

    static final int MAX_EVENT = 500;

    private final IUlosRepository ulosRepository;
    private final IUlosAdviceService adviceService;
    private final UlosLogUseCase logUseCase;
    private final Clock clock;

    public UlosAdviceUseCase(IUlosRepository ulosRepository, IUlosAdviceService adviceService,
                             UlosLogUseCase logUseCase, Clock clock) {
        this.ulosRepository = ulosRepository;
        this.adviceService = adviceService;
        this.logUseCase = logUseCase;
        this.clock = clock;
    }

    public List<UlosSuggestion> suggest(AdviceRequest request) {
        String event = Texts.requireText(request.event(), "Acara wajib diisi");
        if (event.length() > MAX_EVENT) {
            throw new ValidationException("Acara maksimal 500 karakter");
        }
        if (request.eventDate() != null && request.eventDate().isBefore(LocalDate.now(clock))) {
            throw new ValidationException("Tanggal acara tidak boleh sebelum hari ini");
        }
        return adviceService.advise(request, ulosRepository.findAll());
    }

    /** Menyimpan log RENCANA untuk saran yang cocok dengan koleksi dan berkondisi bukan RUSAK. */
    public List<UlosLog> apply(int userId, AdviceRequest request, List<UlosSuggestion> suggestions) {
        Map<String, Ulos> byName = new HashMap<>();
        for (Ulos u : ulosRepository.findAll()) {
            byName.putIfAbsent(u.name().toLowerCase(Locale.ROOT), u);
        }
        LocalDate date = request.eventDate() == null ? LocalDate.now(clock) : request.eventDate();
        List<UlosLog> created = new ArrayList<>();
        for (UlosSuggestion s : suggestions) {
            Ulos owned = findUsable(byName, s);
            if (owned != null) {
                created.add(logUseCase.recordLog(userId, owned.id(), LogType.RENCANA, request.event(),
                        date, s.purpose() + ": " + s.reason(), null));
            }
        }
        return created;
    }

    /** Ulos milik koleksi yang cocok dengan saran dan tidak RUSAK; null bila tidak ada. */
    private static Ulos findUsable(Map<String, Ulos> byName, UlosSuggestion suggestion) {
        if (suggestion.ownedUlosName() == null) {
            return null;
        }
        Ulos owned = byName.get(suggestion.ownedUlosName().strip().toLowerCase(Locale.ROOT));
        return owned == null || owned.condition() == UlosCondition.RUSAK ? null : owned;
    }
}
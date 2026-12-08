package org.delcom.jeckspringbootulos.usecase;

import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Summary;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.entity.UlosSort;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class UlosUseCase {

    static final int USAGE_WINDOW_DAYS = 30;

    private final IUlosRepository ulosRepository;
    private final IUlosLogRepository logRepository;
    private final Clock clock;

    public UlosUseCase(IUlosRepository ulosRepository, IUlosLogRepository logRepository, Clock clock) {
        this.ulosRepository = ulosRepository;
        this.logRepository = logRepository;
        this.clock = clock;
    }

    /** Cari/filter dilakukan repository (urut terbaru di atas); sort NAME mengurutkan ulang per nama. */
    public List<Ulos> list(String keyword, String type, UlosCondition condition, UlosSort sort) {
        List<Ulos> found = ulosRepository.search(keyword, type, condition);
        if (sort == UlosSort.NAME) {
            return found.stream()
                    .sorted(Comparator.comparing((Ulos u) -> u.name().toLowerCase(Locale.ROOT)))
                    .toList();
        }
        return found;
    }

    public Ulos get(int id) {
        return ulosRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ulos", id));
    }

    public Ulos save(UlosInput in) {
        String name = Texts.requireText(in.name(), "Nama ulos wajib diisi");
        String type = Texts.requireText(in.type(), "Jenis ulos wajib diisi");
        String use = Texts.requireText(in.ceremonialUse(), "Fungsi adat wajib diisi");
        if (in.condition() == null) {
            throw new ValidationException("Kondisi wajib dipilih");
        }
        if (in.quantity() == null) {
            throw new ValidationException("Jumlah wajib diisi");
        }
        if (in.id() != null) {
            get(in.id());
        }
        // Entity Ulos memeriksa sisanya (jumlah minimal 0, tahun perolehan 1900..tahun ini).
        return ulosRepository.save(new Ulos(in.id(), name, type, use, Texts.trimToNull(in.origin()),
                Texts.trimToNull(in.dominantColor()), in.quantity(), in.condition(),
                in.acquiredYear(), in.imagePath(), LocalDateTime.now(clock)));
    }

    public void delete(int id) {
        get(id);
        logRepository.findByUlosId(id).forEach(l -> logRepository.deleteById(l.id()));
        ulosRepository.deleteById(id);
    }

    public Summary summary() {
        List<Ulos> all = ulosRepository.findAll();
        LocalDate from = LocalDate.now(clock).minusDays(USAGE_WINDOW_DAYS);
        List<UlosLog> used = logRepository.findAll().stream()
                .filter(l -> l.logType() == LogType.PAKAI)
                .toList();
        long recent = used.stream().filter(l -> !l.logDate().isBefore(from)).count();
        Map<Integer, Long> perUlos = used.stream()
                .collect(Collectors.groupingBy(UlosLog::ulosId, TreeMap::new, Collectors.counting()));
        String mostUsed = perUlos.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .flatMap(e -> all.stream().filter(u -> u.id().equals(e.getKey())).findFirst())
                .map(Ulos::name)
                .orElse("-");
        return new Summary(
                all.size(),
                all.stream().mapToInt(Ulos::quantity).sum(),
                (int) all.stream().filter(u -> u.condition() != UlosCondition.BAIK).count(),
                (int) recent,
                mostUsed);
    }
}

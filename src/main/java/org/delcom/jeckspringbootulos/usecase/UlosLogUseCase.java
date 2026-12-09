package org.delcom.jeckspringbootulos.usecase;

import org.delcom.jeckspringbootulos.domain.entity.LogType;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosLog;
import org.delcom.jeckspringbootulos.domain.exception.EntityNotFoundException;
import org.delcom.jeckspringbootulos.domain.exception.ValidationException;
import org.delcom.jeckspringbootulos.domain.repository.IUlosLogRepository;
import org.delcom.jeckspringbootulos.domain.repository.IUlosRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class UlosLogUseCase {

    private final IUlosRepository ulosRepository;
    private final IUlosLogRepository logRepository;
    private final Clock clock;

    public UlosLogUseCase(IUlosRepository ulosRepository, IUlosLogRepository logRepository, Clock clock) {
        this.ulosRepository = ulosRepository;
        this.logRepository = logRepository;
        this.clock = clock;
    }

    public UlosLog recordLog(int userId, int ulosId, LogType type, String eventName,
                             LocalDate date, String note, String proofPath) {
        Ulos ulos = ulosRepository.findById(ulosId)
                .orElseThrow(() -> new EntityNotFoundException("Ulos", ulosId));
        if (type == null) {
            throw new ValidationException("Jenis log wajib dipilih");
        }
        if (date == null) {
            throw new ValidationException("Tanggal wajib diisi");
        }
        if (type != LogType.RENCANA && date.isAfter(LocalDate.now(clock))) {
            throw new ValidationException("Tanggal tidak boleh di masa depan");
        }
        if (type != LogType.RAWAT) {
            Texts.requireText(eventName, "Nama acara wajib diisi");
            if (ulos.condition() == UlosCondition.RUSAK) {
                throw new ValidationException("Ulos rusak, lakukan perawatan dahulu");
            }
        }
        LocalDateTime now = LocalDateTime.now(clock);
        UlosLog saved = logRepository.save(new UlosLog(null, ulosId, userId, type,
                Texts.trimToNull(eventName), date, Texts.trimToNull(note), proofPath, now));
        if (type == LogType.RAWAT) {
            ulosRepository.save(ulos.withCondition(UlosCondition.BAIK).withUpdatedAt(now));
        }
        return saved;
    }

    public List<UlosLog> listForUser(int userId) {
        return logRepository.findByUserId(userId);
    }

    public List<UlosLog> listAll() {
        return logRepository.findAll();
    }

    public void delete(int logId) {
        logRepository.findById(logId).orElseThrow(() -> new EntityNotFoundException("UlosLog", logId));
        logRepository.deleteById(logId);
    }
}
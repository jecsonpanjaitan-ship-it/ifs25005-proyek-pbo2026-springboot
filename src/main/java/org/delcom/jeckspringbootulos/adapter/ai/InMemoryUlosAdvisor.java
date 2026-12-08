package org.delcom.jeckspringbootulos.adapter.ai;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.repository.IUlosAdviceService;
import java.util.List;

/** Penasihat tanpa jaringan: dipakai di test dan sebagai cadangan bila OPENAI_KEY kosong. */
public class InMemoryUlosAdvisor implements IUlosAdviceService {

    static final int LIMIT = 3;

    @Override
    public List<UlosSuggestion> advise(AdviceRequest request, List<Ulos> collection) {
        return collection.stream()
                .filter(u -> u.condition() == UlosCondition.BAIK)
                .limit(LIMIT)
                .map(u -> new UlosSuggestion(u.type(), "Pilihan dari koleksi", u.name(),
                        "Kondisi BAIK, tersedia " + u.quantity() + " lembar"))
                .toList();
    }
}

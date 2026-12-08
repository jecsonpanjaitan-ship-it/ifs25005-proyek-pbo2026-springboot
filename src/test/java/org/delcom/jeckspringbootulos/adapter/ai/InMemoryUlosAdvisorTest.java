package org.delcom.jeckspringbootulos.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.support.Fixtures;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryUlosAdvisorTest {

    @Test
    void picksUpToThreeGoodUlos() {
        List<Ulos> collection = List.of(
                Fixtures.ulos("A", "Sadum", UlosCondition.BAIK, 1),
                Fixtures.ulos("B", "Sadum", UlosCondition.RUSAK, 1),
                Fixtures.ulos("C", "Ragidup", UlosCondition.BAIK, 2),
                Fixtures.ulos("D", "Sibolang", UlosCondition.BAIK, 3),
                Fixtures.ulos("E", "Mangiring", UlosCondition.BAIK, 4));
        List<UlosSuggestion> result = new InMemoryUlosAdvisor()
                .advise(new AdviceRequest("Pesta", "tamu", null, null), collection);
        assertEquals(List.of("A", "C", "D"), result.stream().map(UlosSuggestion::ownedUlosName).toList());
        assertEquals("Kondisi BAIK, tersedia 2 lembar", result.get(1).reason());
    }
}

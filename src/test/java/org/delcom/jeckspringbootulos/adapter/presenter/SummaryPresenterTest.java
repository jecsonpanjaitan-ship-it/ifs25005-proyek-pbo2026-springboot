package org.delcom.jeckspringbootulos.adapter.presenter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.delcom.jeckspringbootulos.domain.entity.Summary;
import java.util.List;
import org.junit.jupiter.api.Test;

class SummaryPresenterTest {

    @Test
    void buildsFiveCards() {
        List<SummaryPresenter.Card> cards = new SummaryPresenter().cards(new Summary(6, 14, 2, 3, "Ulos Sadum Ceria"));
        assertEquals(5, cards.size());
        assertEquals("Total Jenis Ulos", cards.get(0).label());
        assertEquals("6", cards.get(0).value());
        assertEquals("14", cards.get(1).value());
        assertEquals("2", cards.get(2).value());
        assertEquals("3", cards.get(3).value());
        assertEquals("Ulos Sadum Ceria", cards.get(4).value());
    }
}

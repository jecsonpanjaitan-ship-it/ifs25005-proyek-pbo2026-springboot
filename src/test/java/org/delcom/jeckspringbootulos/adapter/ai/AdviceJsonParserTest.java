package org.delcom.jeckspringbootulos.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdviceJsonParserTest {

    private static final String ITEM =
            "{\"ulosType\":\"Sadum\",\"purpose\":\"Acara\",\"ownedUlosName\":\"Ulos A\",\"reason\":\"Baik\"}";

    @Test
    void parsesPlainArrayAndIgnoresUnknownFields() {
        List<UlosSuggestion> r = AdviceJsonParser.parse("[" + ITEM.replace("}", ",\"extra\":1}") + "]");
        assertEquals(1, r.size());
        assertEquals("Sadum", r.get(0).ulosType());
        assertEquals("Ulos A", r.get(0).ownedUlosName());
    }

    @Test
    void stripsMarkdownFence() {
        assertEquals(1, AdviceJsonParser.parse("```json\n[" + ITEM + "]\n```").size());
        assertEquals(1, AdviceJsonParser.parse("```\n[" + ITEM + "]").size());
    }

    @Test
    void dropsInvalidItems() {
        String json = "[null,"
                + "{\"ulosType\":\"\",\"purpose\":\"P\",\"reason\":\"R\"},"
                + "{\"purpose\":\"P\",\"reason\":\"R\"},"
                + "{\"ulosType\":\"T\",\"purpose\":\" \",\"reason\":\"R\"},"
                + "{\"ulosType\":\"T\",\"reason\":\"R\"},"
                + "{\"ulosType\":\"T\",\"purpose\":\"P\",\"reason\":\"\"},"
                + "{\"ulosType\":\"T\",\"purpose\":\"P\"},"
                + "{\"ulosType\":\"Ok\",\"purpose\":\"P\",\"reason\":\"R\"}]";
        List<UlosSuggestion> r = AdviceJsonParser.parse(json);
        assertEquals(1, r.size());
        assertEquals("Ok", r.get(0).ulosType());
        assertNull(r.get(0).ownedUlosName());
    }

    @Test
    void rejectsGarbage() {
        assertThrows(DomainException.class, () -> AdviceJsonParser.parse(null));
        assertThrows(DomainException.class, () -> AdviceJsonParser.parse("```"));
        assertThrows(DomainException.class, () -> AdviceJsonParser.parse("bukan json"));
        assertThrows(DomainException.class, () -> AdviceJsonParser.parse("null"));
    }
}

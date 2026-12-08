package org.delcom.jeckspringbootulos.adapter.presenter;

import org.delcom.jeckspringbootulos.domain.entity.Summary;
import java.util.List;

/** Mengubah Summary menjadi kartu siap tampil. */
public class SummaryPresenter {

    public record Card(String label, String value) {
    }

    public List<Card> cards(Summary s) {
        return List.of(
                new Card("Total Jenis Ulos", String.valueOf(s.totalTypes())),
                new Card("Total Lembar", String.valueOf(s.totalQuantity())),
                new Card("Perlu Dirawat", String.valueOf(s.needCare())),
                new Card("Pemakaian 30 Hari", String.valueOf(s.usageLast30Days())),
                new Card("Paling Sering Dipakai", s.mostUsed()));
    }
}

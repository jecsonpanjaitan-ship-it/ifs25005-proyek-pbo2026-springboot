package org.delcom.jeckspringbootulos.adapter.ai;

import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import org.delcom.jeckspringbootulos.domain.exception.DomainException;
import java.util.Arrays;
import java.util.List;

/** Mengubah jawaban teks AI (JSON array, boleh dibungkus code fence) menjadi saran yang valid. */
public final class AdviceJsonParser {

    private AdviceJsonParser() {
    }

    public static List<UlosSuggestion> parse(String raw) {
        String json = stripFence(raw);
        try {
            UlosSuggestion[] items = JsonCodec.read(json, UlosSuggestion[].class);
            return Arrays.stream(items).filter(AdviceJsonParser::isValid).toList();
        } catch (RuntimeException e) {
            throw new DomainException("Format jawaban AI tidak valid", e);
        }
    }

    static String stripFence(String raw) {
        String text = raw == null ? "" : raw.strip();
        if (text.startsWith("```")) {
            int newline = text.indexOf('\n');
            text = newline < 0 ? "" : text.substring(newline + 1);
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
        }
        return text.strip();
    }

    private static boolean isValid(UlosSuggestion s) {
        return s != null && notBlank(s.ulosType()) && notBlank(s.purpose()) && notBlank(s.reason());
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}

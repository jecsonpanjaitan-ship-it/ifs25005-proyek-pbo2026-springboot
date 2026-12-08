package org.delcom.jeckspringbootulos.usecase;

import org.delcom.jeckspringbootulos.domain.entity.UlosCondition;

/** Data mentah dari form ulos sebelum divalidasi dan diubah menjadi entity Ulos. */
public record UlosInput(Integer id, String name, String type, String ceremonialUse, String origin,
                        String dominantColor, Integer quantity, UlosCondition condition,
                        Integer acquiredYear, String imagePath) {
}

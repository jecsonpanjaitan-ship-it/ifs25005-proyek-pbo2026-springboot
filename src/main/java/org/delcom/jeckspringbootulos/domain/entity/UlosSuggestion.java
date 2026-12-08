package org.delcom.jeckspringbootulos.domain.entity;

/** Satu saran AI; ownedUlosName null bila tidak ada ulos koleksi yang cocok. */
public record UlosSuggestion(String ulosType, String purpose, String ownedUlosName, String reason) {
}

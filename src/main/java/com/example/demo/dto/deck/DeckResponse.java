package com.example.demo.dto.deck;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

import java.util.List;

public record DeckResponse(Details deck, boolean canEdit) {
    public record Details(
            @JsonUnwrapped DeckSummaryResponse summary,
            Owner user,
            List<DeckCardResponse> deckCards
    ) {}

    public record Owner(Integer id, String username) {}
}

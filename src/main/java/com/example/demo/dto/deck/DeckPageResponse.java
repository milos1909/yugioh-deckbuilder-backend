package com.example.demo.dto.deck;

import java.util.List;

public record DeckPageResponse(
        List<DeckSummaryResponse> decks,
        int totalPages,
        long totalElements
) {}

package com.example.demo.dto.deck;

import com.example.demo.dto.card.CardResponse;
import com.example.demo.enums.DeckSection;

public record DeckCardResponse(
        Integer id,
        Integer cardId,
        DeckSection section,
        int quantity,
        CardResponse card
) {}

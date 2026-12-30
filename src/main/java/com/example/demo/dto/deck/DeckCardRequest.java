package com.example.demo.dto.deck;

import com.example.demo.enums.DeckSection;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DeckCardRequest(
        @NotNull @Positive Integer cardId,
        @NotNull DeckSection section,
        @Min(1) @Max(3) int quantity
) {}

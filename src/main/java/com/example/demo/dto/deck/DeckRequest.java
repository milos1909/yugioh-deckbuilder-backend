package com.example.demo.dto.deck;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record DeckRequest(
        @NotBlank @Size(max = 60) String name,
        @NotNull @Size(max = 90) List<@NotNull @Valid DeckCardRequest> cards
) {}

package com.example.demo.dto.deck;

import com.example.demo.enums.DeckType;

import java.time.LocalDateTime;

public record DeckSummaryResponse(
        Integer id,
        String name,
        String description,
        Integer coverCardId,
        DeckType type,
        boolean isPublic,
        int viewCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

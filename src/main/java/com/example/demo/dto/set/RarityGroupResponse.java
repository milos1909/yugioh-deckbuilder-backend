package com.example.demo.dto.set;

import com.example.demo.dto.card.CardResponse;

import java.util.List;

public record RarityGroupResponse(
        String rarity,
        String rarityCode,
        List<CardResponse> cards
) {}

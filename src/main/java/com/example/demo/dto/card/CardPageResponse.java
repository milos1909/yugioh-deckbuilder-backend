package com.example.demo.dto.card;

import java.util.List;

public record CardPageResponse(
        List<CardResponse> cards,
        int totalPages,
        long totalElements
) {}

package com.example.demo.dto.set;

import java.time.LocalDate;

public record SetSummaryResponse(
        Integer id,
        String setName,
        String setCode,
        Integer numOfCards,
        LocalDate tcgDate
) {}

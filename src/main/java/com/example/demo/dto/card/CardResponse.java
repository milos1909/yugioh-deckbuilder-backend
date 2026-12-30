package com.example.demo.dto.card;

import java.time.LocalDate;

public record CardResponse(
        Integer id,
        String name,
        String type,
        String description,
        Integer atk,
        Integer def,
        Integer level,
        String race,
        String attribute,
        String archetype,
        Integer scale,
        Integer linkval,
        LocalDate tcgDate
) {}

package com.example.demo.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum DeckType {
    META, ROGUE, CASUAL, ANIME;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }
}

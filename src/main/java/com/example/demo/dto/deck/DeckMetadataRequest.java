package com.example.demo.dto.deck;

import com.example.demo.enums.DeckType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class DeckMetadataRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 60)
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "Deck name must not be blank")
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    private DeckType type;

    @JsonSetter(value = "isPublic", nulls = Nulls.FAIL)
    private Boolean isPublic;

    @Size(max = 1000)
    private String description;

    @Positive
    private Integer coverCardId;

    // In a PATCH request, explicit null clears a field and omission preserves it.
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean coverCardIdProvided;

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public void setCoverCardId(Integer coverCardId) {
        this.coverCardId = coverCardId;
        this.coverCardIdProvided = true;
    }
}

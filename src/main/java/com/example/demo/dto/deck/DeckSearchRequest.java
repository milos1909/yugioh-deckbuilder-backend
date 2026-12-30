package com.example.demo.dto.deck;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeckSearchRequest extends DeckPageRequest {
    @Size(max = 1000)
    private String name = "";

    @Pattern(regexp = "createdAt|viewCount", message = "Invalid deck sort field.")
    private String sortBy = "createdAt";
}

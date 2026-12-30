package com.example.demo.dto.deck;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeckPageRequest {
    @Min(0)
    @Max(1_000_000)
    private int pageNumber;

    @Min(1)
    @Max(100)
    private int pageSize = 12;
}

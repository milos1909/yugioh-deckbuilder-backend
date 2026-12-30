package com.example.demo.dto.card;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;

@Getter
@Setter
public class CardSearchRequest {
    @Min(0)
    @Max(1_000_000)
    private int pageNumber;

    @Min(1)
    @Max(100)
    private int pageSize = 30;

    @Size(max = 255)
    private String searchTerm;
    private String type;
    private String archetype;
    private String race;
    private String attribute;
    @Min(0)
    private Integer level;
    @Min(0)
    private Integer scale;
    @Min(1)
    private Integer linkval;

    @Pattern(regexp = "name|releaseDate|atk|def", message = "Invalid card sort field.")
    private String sortBy;
    private Sort.Direction sortDirection = Sort.Direction.ASC;
}

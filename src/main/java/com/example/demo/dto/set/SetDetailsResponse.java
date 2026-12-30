package com.example.demo.dto.set;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SetDetailsResponse(
        @JsonProperty("set_details") SetSummaryResponse setDetails,
        @JsonProperty("rarity_groups") List<RarityGroupResponse> rarityGroups
) {}

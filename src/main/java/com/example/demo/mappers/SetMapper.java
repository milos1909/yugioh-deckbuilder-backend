package com.example.demo.mappers;

import com.example.demo.dto.set.RarityGroupResponse;
import com.example.demo.dto.set.SetDetailsResponse;
import com.example.demo.dto.set.SetPageResponse;
import com.example.demo.dto.set.SetSummaryResponse;
import com.example.demo.entities.Set;
import com.example.demo.entities.SetCard;
import org.springframework.data.domain.Page;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

public class SetMapper {
    // DeckForge display order. Unlisted rarities follow the known groups.
    private static final List<String> RARITY_ORDER = List.of(
            "Quarter Century Secret Rare", "Starlight Rare", "Ghost Rare", "Collector's Rare",
            "Ultimate Rare", "Ultra Rare (Pharaoh's Rare)", "10000 Secret Rare", "Prismatic Secret Rare",
            "Extra Secret Rare", "Platinum Secret Rare", "Gold Secret Rare", "Secret Rare", "Ghost/Gold Rare",
            "Grand Master Rare", "Ultra Secret Rare", "Platinum Rare", "Premium Gold Rare", "Gold Rare",
            "Mosaic Rare", "Ultra Parallel Rare", "Ultra Rare", "Super Parallel Rare", "Super Rare",
            "Duel Terminal Ultra Parallel Rare", "Duel Terminal Super Parallel Rare", "Duel Terminal Rare Parallel Rare",
            "Duel Terminal Normal Rare Parallel Rare", "Duel Terminal Normal Parallel Rare", "Starfoil Rare",
            "Shatterfoil Rare", "Starfoil", "Rare", "Normal Parallel Rare", "Common", "Super Short Print",
            "Short Print", "New artwork", "New", "Reprint", "European & Oceanian debut", "European debut",
            "Oceanian debut", "force-SMW", "Cr", "3", "2");

    public static SetSummaryResponse toSummary(Set set) {
        return new SetSummaryResponse(set.getId(), set.getSetName(), set.getSetCode(),
                set.getNumOfCards(), set.getTcgDate());
    }

    public static SetPageResponse toPage(Page<Set> page) {
        return new SetPageResponse(page.map(SetMapper::toSummary).getContent(),
                page.getTotalElements(), page.getTotalPages());
    }

    public static SetDetailsResponse toDetails(Set set, List<SetCard> entries) {
        var byRarity = entries.stream().collect(Collectors.groupingBy(
                SetMapper::rarityName, LinkedHashMap::new, Collectors.toList()));
        var groups = byRarity.entrySet().stream()
                .map(group -> toGroup(group.getKey(), group.getValue()))
                .sorted(Comparator.comparingInt(SetMapper::rarityRank))
                .toList();
        return new SetDetailsResponse(toSummary(set), groups);
    }

    private static int rarityRank(RarityGroupResponse group) {
        int rank = RARITY_ORDER.indexOf(group.rarity());
        return rank < 0 ? RARITY_ORDER.size() : rank;
    }

    private static String rarityName(SetCard entry) {
        String rarity = entry.getRarity();
        return rarity == null || rarity.isBlank() ? "Unknown" : rarity;
    }

    private static RarityGroupResponse toGroup(String rarity, List<SetCard> entries) {
        var code = entries.stream().map(SetCard::getRarityCode)
                .filter(value -> value != null && !value.isBlank())
                .findFirst().orElse(null);
        var cards = entries.stream().map(entry -> CardMapper.toResponse(entry.getCard())).toList();
        return new RarityGroupResponse(rarity, code, cards);
    }
}

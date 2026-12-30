package com.example.demo.mappers;

import com.example.demo.entities.Deck;
import com.example.demo.entities.DeckCard;
import com.example.demo.dto.deck.DeckCardResponse;
import com.example.demo.dto.deck.DeckPageResponse;
import com.example.demo.dto.deck.DeckResponse;
import com.example.demo.dto.deck.DeckSummaryResponse;

import org.springframework.data.domain.Page;

public class DeckMapper {

    public static DeckSummaryResponse toSummary(Deck deck) {
        var cover = deck.getCoverCard();
        return new DeckSummaryResponse(
                deck.getId(), deck.getName(), deck.getDescription(),
                cover == null ? null : cover.getId(), deck.getType(), deck.isPublic(),
                deck.getViewCount(), deck.getCreatedAt(), deck.getUpdatedAt());
    }

    public static DeckResponse toResponse(Deck deck, Integer viewerId) {
        var owner = deck.getUser();
        var user = new DeckResponse.Owner(owner.getId(), owner.getUsername());
        var cards = deck.getDeckCards().stream().map(DeckMapper::toCardResponse).toList();
        var details = new DeckResponse.Details(toSummary(deck), user, cards);
        return new DeckResponse(details, viewerId != null && viewerId.equals(owner.getId()));
    }

    private static DeckCardResponse toCardResponse(DeckCard entry) {
        var card = CardMapper.toResponse(entry.getCard());
        return new DeckCardResponse(entry.getId(), card.id(), entry.getSection(), entry.getQuantity(), card);
    }

    public static DeckPageResponse toSummaryPage(Page<Deck> pageEntity) {
        return new DeckPageResponse(
                pageEntity.map(DeckMapper::toSummary).getContent(),
                pageEntity.getTotalPages(), pageEntity.getTotalElements());
    }
}

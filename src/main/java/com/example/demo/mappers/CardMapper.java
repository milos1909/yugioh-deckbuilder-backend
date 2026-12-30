package com.example.demo.mappers;

import com.example.demo.dto.card.CardPageResponse;
import com.example.demo.dto.card.CardResponse;
import com.example.demo.entities.Card;
import org.springframework.data.domain.Page;

public class CardMapper {
    public static CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(), card.getName(), card.getType(), card.getDescription(),
                card.getAtk(), card.getDef(), card.getLevel(), card.getRace(),
                card.getAttribute(), card.getArchetype(), card.getScale(), card.getLinkval(),
                card.getTcgDate());
    }

    public static CardPageResponse toPage(Page<Card> page) {
        return new CardPageResponse(
                page.map(CardMapper::toResponse).getContent(),
                page.getTotalPages(), page.getTotalElements());
    }
}

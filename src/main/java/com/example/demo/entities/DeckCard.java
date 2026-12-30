package com.example.demo.entities;

import com.example.demo.enums.DeckSection;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "deck_card", uniqueConstraints = @UniqueConstraint(
        name = "uq_deck_card_section", columnNames = {"deck_id", "card_id", "section"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeckCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "deck_id", nullable = false)
    private Deck deck;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeckSection section;

    @Setter
    @Min(1)
    @Max(3)
    @Column(nullable = false)
    private int quantity;

    public DeckCard(Deck deck, Card card, DeckSection section, int quantity) {
        this.deck = deck;
        this.card = card;
        this.section = section;
        this.quantity = quantity;
    }
}

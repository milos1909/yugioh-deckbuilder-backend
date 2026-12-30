package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "card_set", uniqueConstraints = @UniqueConstraint(
        name = "uq_card_set", columnNames = {"card_id", "set_id", "set_rarity"}))
@Getter
public class SetCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "set_id", nullable = false)
    private Set set;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Column(name = "set_rarity", length = 100)
    private String rarity;

    @Column(name = "set_rarity_code", length = 50)
    private String rarityCode;
}

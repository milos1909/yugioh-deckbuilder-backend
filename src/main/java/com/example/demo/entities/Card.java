package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Table(name = "card")
@Getter
public class Card {
    @Id
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private String type;

    @Column(name = "description" , columnDefinition = "TEXT")
    private String description;

    @Column(name = "atk")
    private Integer atk;

    @Column(name = "def")
    private Integer def;

    @Column(name = "level")
    private Integer level;

    @Column(name = "race")
    private String race;

    @Column(name = "attribute")
    private String attribute;

    @Column(name = "archetype")
    private String archetype;

    @Column(name = "scale")
    private Integer scale;

    @Column(name = "linkval")
    private Integer linkval;

    @Column(name = "tcg_date")
    private LocalDate tcgDate;
}

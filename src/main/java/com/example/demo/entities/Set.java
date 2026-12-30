package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Table(name = "`set`")
@Getter
public class Set {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "set_code", length = 50)
    private String setCode;

    @Column(name = "set_name", unique = true)
    private String setName;

    @Column(name = "num_of_cards")
    private Integer numOfCards;

    @Column(name = "tcg_date")
    private LocalDate tcgDate;
}

package com.example.demo.repositories;

import com.example.demo.entities.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SetRepository extends JpaRepository<Set, Integer> {
    Optional<Set> findBySetName(String setName);

    @Query("""
            select s from Set s
            where exists (
                select sc.id from SetCard sc
                where sc.set = s and sc.card.id = :cardId
            )
            order by s.tcgDate desc, s.id desc
            """)
    Page<Set> findByCardId(Integer cardId, Pageable pageable);
}

package com.example.demo.repositories;

import com.example.demo.entities.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Integer>, JpaSpecificationExecutor<Card> {
    @Query("select distinct c.type from Card c where c.type <> '' order by c.type")
    List<String> findTypes();

    @Query("select distinct c.archetype from Card c where c.archetype <> '' order by c.archetype")
    List<String> findArchetypes();

    @Query("select distinct c.race from Card c where c.type = :type and c.race <> '' order by c.race")
    List<String> findRaces(String type);

    @Query("select distinct c.attribute from Card c where c.attribute <> '' order by c.attribute")
    List<String> findAttributes();
}

package com.example.demo.repositories;

import com.example.demo.entities.SetCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SetCardRepository extends JpaRepository<SetCard, Integer> {
    @Query("""
            select sc from SetCard sc
            join fetch sc.card c
            where sc.set.id = :setId
            order by c.name, sc.id
            """)
    List<SetCard> findBySetId(Integer setId);
}

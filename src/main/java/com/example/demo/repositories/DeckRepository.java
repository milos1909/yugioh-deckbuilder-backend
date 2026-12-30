package com.example.demo.repositories;
import com.example.demo.entities.Deck;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface DeckRepository extends JpaRepository<Deck, Integer> {
    @Query("""
            select d from Deck d
            where d.isPublic = true
              and (:term = '' or locate(lower(:term), lower(d.name)) > 0
                   or locate(lower(:term), lower(d.description)) > 0)
            """)
    Page<Deck> findPublicDecks(String term, Pageable pageable);

    @Query("""
            select d from Deck d
            where d.isPublic = true and exists (
                select dc.id from DeckCard dc
                where dc.deck = d and dc.card.id = :cardId
            )
            order by d.viewCount desc, d.createdAt desc, d.id desc
            """)
    List<Deck> findPublicDecksByCardId(Integer cardId, Pageable pageable);

    Page<Deck> findByUser_Id(Integer userId, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "deckCards.card"})
    @Query("select d from Deck d where d.id = :deckId and (d.isPublic = true or d.user.id = :viewerId)")
    Optional<Deck> findVisibleDeck(Integer deckId, Integer viewerId);

    // Keep MySQL's automatic updated_at timestamp unchanged when counting a view.
    @Modifying
    @Query(value = """
            UPDATE deck SET view_count = view_count + 1, updated_at = updated_at
            WHERE id = :deckId AND is_public = 1 AND (:viewerId IS NULL OR user_id <> :viewerId)
            """, nativeQuery = true)
    void incrementPublicViews(Integer deckId, Integer viewerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Deck> findByIdAndUser_Id(Integer id, Integer userId);
}

package com.example.demo.services.impl;

import com.example.demo.services.CardService;

import com.example.demo.mappers.CardMapper;
import com.example.demo.dto.card.CardResponse;
import com.example.demo.dto.card.CardPageResponse;
import com.example.demo.dto.card.CardSearchRequest;
import com.example.demo.dto.deck.FeaturedDecksResponse;
import com.example.demo.dto.set.SetPageRequest;
import com.example.demo.dto.set.SetPageResponse;
import com.example.demo.mappers.DeckMapper;
import com.example.demo.mappers.SetMapper;
import com.example.demo.repositories.CardRepository;
import com.example.demo.repositories.DeckRepository;
import com.example.demo.repositories.SetRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {
    private final CardRepository cardRepository;
    private final DeckRepository deckRepository;
    private final SetRepository setRepository;

    @Override
    public CardPageResponse findPagedList(CardSearchRequest request) {
        var page = PageRequest.of(request.getPageNumber(), request.getPageSize());
        var cards = cardRepository.findAll((card, query, cb) -> {
            var filters = new ArrayList<Predicate>();
            if (StringUtils.hasText(request.getSearchTerm())) {
                String term = request.getSearchTerm().strip()
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
                String pattern = "%" + term + "%";
                filters.add(cb.or(cb.like(card.get("name"), pattern, '!'),
                        cb.like(card.get("description"), pattern, '!')));
            }
            if (StringUtils.hasText(request.getType())) filters.add(cb.equal(card.get("type"), request.getType()));
            if (StringUtils.hasText(request.getArchetype())) filters.add(cb.equal(card.get("archetype"), request.getArchetype()));
            if (StringUtils.hasText(request.getRace())) filters.add(cb.equal(card.get("race"), request.getRace()));
            if (StringUtils.hasText(request.getAttribute())) filters.add(cb.equal(card.get("attribute"), request.getAttribute()));
            if (request.getLevel() != null) filters.add(cb.equal(card.get("level"), request.getLevel()));
            if (request.getScale() != null) filters.add(cb.equal(card.get("scale"), request.getScale()));
            if (request.getLinkval() != null) filters.add(cb.equal(card.get("linkval"), request.getLinkval()));

            // Keep missing stats last and give tied cards a stable order across pages.
            if (request.getSortBy() == null) {
                query.orderBy(cb.asc(card.get("id")));
            } else {
                String field = "releaseDate".equals(request.getSortBy()) ? "tcgDate" : request.getSortBy();
                var value = card.get(field);
                query.orderBy(cb.asc(cb.selectCase().when(cb.isNull(value), 1).otherwise(0)),
                        request.getSortDirection() == Sort.Direction.DESC ? cb.desc(value) : cb.asc(value),
                        cb.asc(card.get("id")));
            }
            return cb.and(filters.toArray(Predicate[]::new));
        }, page);
        return CardMapper.toPage(cards);
    }

    @Override
    public CardResponse findById(int id) {
        return cardRepository.findById(id).map(CardMapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public FeaturedDecksResponse findDecksByCard(int cardId, int limit) {
        if (limit < 1 || limit > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit must be between 1 and 100.");
        }
        requireCard(cardId);
        var decks = deckRepository.findPublicDecksByCardId(cardId, PageRequest.of(0, limit));
        return new FeaturedDecksResponse(decks.stream().map(DeckMapper::toSummary).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SetPageResponse findSetsByCard(int cardId, SetPageRequest request) {
        requireCard(cardId);
        var page = PageRequest.of(request.getPageNumber(), request.getPageSize());
        return SetMapper.toPage(setRepository.findByCardId(cardId, page));
    }

    private void requireCard(int cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found.");
        }
    }

    @Override
    public List<String> findTypes() {
        return cardRepository.findTypes();
    }

    @Override
    public List<String> findArchetypes() {
        return cardRepository.findArchetypes();
    }

    @Override
    public List<String> findRaces(String type) {
        return cardRepository.findRaces(type);
    }

    @Override
    public List<String> findAttributes() {
        return cardRepository.findAttributes();
    }
}

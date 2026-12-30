package com.example.demo.services.impl;

import com.example.demo.services.DeckService;
import com.example.demo.services.ImageService;

import com.example.demo.entities.Card;
import com.example.demo.entities.Deck;
import com.example.demo.entities.DeckCard;
import com.example.demo.enums.DeckSection;
import com.example.demo.mappers.DeckMapper;
import com.example.demo.dto.deck.DeckCardRequest;
import com.example.demo.dto.deck.DeckMetadataRequest;
import com.example.demo.dto.deck.DeckPageResponse;
import com.example.demo.dto.deck.DeckPageRequest;
import com.example.demo.dto.deck.DeckRequest;
import com.example.demo.dto.deck.DeckResponse;
import com.example.demo.dto.deck.DeckSearchRequest;
import com.example.demo.dto.deck.DeckSummaryResponse;
import com.example.demo.repositories.CardRepository;
import com.example.demo.repositories.DeckRepository;
import com.example.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeckServiceImpl implements DeckService {
    private final DeckRepository deckRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final ImageService imageService;

    @Override
    @Transactional(readOnly = true)
    public DeckPageResponse findPublicDecks(DeckSearchRequest request) {
        var sort = Sort.by(Sort.Direction.DESC, request.getSortBy(), "id");
        var page = PageRequest.of(request.getPageNumber(), request.getPageSize(), sort);
        return DeckMapper.toSummaryPage(deckRepository.findPublicDecks(request.getName().strip(), page));
    }

    @Override
    @Transactional(readOnly = true)
    public DeckPageResponse findMyDecks(DeckPageRequest request, Integer userId) {
        var sort = Sort.by(Sort.Direction.DESC, "updatedAt", "id");
        var page = PageRequest.of(request.getPageNumber(), request.getPageSize(), sort);
        return DeckMapper.toSummaryPage(deckRepository.findByUser_Id(userId, page));
    }

    @Override
    public DeckResponse findDeckById(Integer deckId, Integer viewerId) {
        deckRepository.incrementPublicViews(deckId, viewerId);
        return DeckMapper.toResponse(visibleDeck(deckId, viewerId), viewerId);
    }

    private Deck visibleDeck(Integer deckId, Integer viewerId) {
        return deckRepository.findVisibleDeck(deckId, viewerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Deck not found"));
    }

    private Deck ownedDeck(Integer deckId, Integer userId) {
        // Serialize concurrent changes to the same deck.
        return deckRepository.findByIdAndUser_Id(deckId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Deck not found"));
    }

    @Override
    public DeckSummaryResponse update(Integer deckId, DeckRequest request, Integer userId) {
        var deck = ownedDeck(deckId, userId);
        replaceCards(deck, request.cards());
        deck.setName(request.name().strip());
        // Changes to deck_card alone do not trigger MySQL's deck timestamp.
        deck.setUpdatedAt(LocalDateTime.now().withNano(0));
        return DeckMapper.toSummary(deck);
    }

    @Override
    public DeckSummaryResponse updateMetadata(Integer deckId, DeckMetadataRequest request, Integer userId) {
        var deck = ownedDeck(deckId, userId);
        var original = DeckMapper.toSummary(deck);

        if (request.getName() != null) {
            deck.setName(request.getName().strip());
        }
        if (request.isDescriptionProvided()) {
            String description = request.getDescription();
            deck.setDescription(description == null || description.isBlank() ? null : description.strip());
        }
        if (request.isCoverCardIdProvided()) {
            var cardId = request.getCoverCardId();
            if (cardId == null) {
                deck.setCoverCard(null);
            } else if (!cardId.equals(original.coverCardId())) {
                var cover = findCoverCard(deck, cardId);
                imageService.ensureCroppedCardImage(cardId);
                deck.setCoverCard(cover);
            }
        }
        if (request.getIsPublic() != null) {
            deck.setPublic(request.getIsPublic());
        }
        if (request.getType() != null) {
            deck.setType(request.getType());
        }

        if (original.equals(DeckMapper.toSummary(deck))) {
            return original;
        }
        deck.setUpdatedAt(LocalDateTime.now().withNano(0));
        return DeckMapper.toSummary(deck);
    }

    private Card findCoverCard(Deck deck, Integer cardId) {
        return deck.getDeckCards().stream()
                .map(DeckCard::getCard)
                .filter(card -> cardId.equals(card.getId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The cover card must be in this deck"));
    }

    @Override
    public void delete(Integer deckId, Integer userId) {
        deckRepository.delete(ownedDeck(deckId, userId));
    }

    @Override
    public DeckSummaryResponse create(DeckRequest request, Integer userId) {
        var owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Deck deck = new Deck();
        deck.setName(request.name().strip());
        deck.setUser(owner);
        replaceCards(deck, request.cards());
        return DeckMapper.toSummary(deckRepository.save(deck));
    }

    @Override
    public DeckSummaryResponse copy(Integer deckId, Integer userId) {
        var source = visibleDeck(deckId, userId);
        var copy = new Deck();
        copy.setUser(userRepository.getReferenceById(userId));
        copy.setName(copyName(source.getName()));
        copy.setDescription(source.getDescription());
        copy.setCoverCard(source.getCoverCard());
        copy.setType(source.getType());
        copy.setPublic(false);

        for (var entry : source.getDeckCards()) {
            copy.getDeckCards().add(new DeckCard(copy, entry.getCard(), entry.getSection(), entry.getQuantity()));
        }
        return DeckMapper.toSummary(deckRepository.save(copy));
    }

    private String copyName(String name) {
        String suffix = " Copy";
        int end = Math.min(name.length(), 60 - suffix.length());
        if (end > 0 && Character.isHighSurrogate(name.charAt(end - 1))) {
            end--;
        }
        return name.substring(0, end).stripTrailing() + suffix;
    }

    private record CardSlot(Integer cardId, DeckSection section) {}

    private void replaceCards(Deck deck, List<DeckCardRequest> entries) {
        var ids = entries.stream().map(DeckCardRequest::cardId).distinct().toList();
        var cards = new HashMap<Integer, Card>();
        for (var card : cardRepository.findAllById(ids)) {
            cards.put(card.getId(), card);
        }

        var quantities = new LinkedHashMap<CardSlot, Integer>();
        var copies = new HashMap<Integer, Integer>();
        var sizes = new EnumMap<DeckSection, Integer>(DeckSection.class);
        for (var entry : entries) {
            var card = cards.get(entry.cardId());
            if (card == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown card ID: " + entry.cardId());
            }
            var section = entry.section();
            validateSection(card, section);
            int total = copies.merge(entry.cardId(), entry.quantity(), Integer::sum);
            int size = sizes.merge(section, entry.quantity(), Integer::sum);
            validateLimits(section, total, size);
            quantities.merge(new CardSlot(entry.cardId(), section), entry.quantity(), Integer::sum);
        }

        // Keep matching rows so Hibernate never inserts a duplicate card/section pair.
        var iterator = deck.getDeckCards().iterator();
        while (iterator.hasNext()) {
            var row = iterator.next();
            var quantity = quantities.remove(new CardSlot(row.getCard().getId(), row.getSection()));
            if (quantity == null) {
                iterator.remove();
            } else {
                row.setQuantity(quantity);
            }
        }
        quantities.forEach((slot, quantity) -> deck.getDeckCards().add(
                new DeckCard(deck, cards.get(slot.cardId()), slot.section(), quantity)));

        if (deck.getCoverCard() != null && !cards.containsKey(deck.getCoverCard().getId())) {
            deck.setCoverCard(null);
        }
    }

    private void validateLimits(DeckSection section, int copies, int sectionSize) {
        if (copies > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum of three copies across all sections");
        }
        int limit = section == DeckSection.MAIN ? 60 : 15;
        if (sectionSize > limit) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The " + section.value() + " deck can contain at most " + limit + " cards");
        }
    }

    private void validateSection(Card card, DeckSection requested) {
        String type = card.getType();
        boolean extra = type.contains("Fusion") || type.contains("Synchro")
                || type.contains("XYZ") || type.contains("Xyz") || type.contains("Link");
        var normalSection = extra ? DeckSection.EXTRA : DeckSection.MAIN;
        if (requested != normalSection && requested != DeckSection.SIDE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Card cannot be placed in this section");
        }
    }
}

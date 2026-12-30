package com.example.demo.services;

import com.example.demo.dto.deck.DeckMetadataRequest;
import com.example.demo.dto.deck.DeckPageResponse;
import com.example.demo.dto.deck.DeckPageRequest;
import com.example.demo.dto.deck.DeckRequest;
import com.example.demo.dto.deck.DeckResponse;
import com.example.demo.dto.deck.DeckSearchRequest;
import com.example.demo.dto.deck.DeckSummaryResponse;

public interface DeckService {
    DeckPageResponse findPublicDecks(DeckSearchRequest request);

    DeckPageResponse findMyDecks(DeckPageRequest request, Integer userId);

    DeckResponse findDeckById(Integer deckId, Integer viewerId);

    DeckSummaryResponse update(Integer deckId, DeckRequest request, Integer userId);

    DeckSummaryResponse updateMetadata(Integer deckId, DeckMetadataRequest request, Integer userId);

    void delete(Integer deckId, Integer userId);

    DeckSummaryResponse create(DeckRequest request, Integer userId);

    DeckSummaryResponse copy(Integer deckId, Integer userId);
}

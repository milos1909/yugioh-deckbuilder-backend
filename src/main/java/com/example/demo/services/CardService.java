package com.example.demo.services;

import com.example.demo.dto.card.CardResponse;
import com.example.demo.dto.card.CardPageResponse;
import com.example.demo.dto.card.CardSearchRequest;
import com.example.demo.dto.deck.FeaturedDecksResponse;
import com.example.demo.dto.set.SetPageRequest;
import com.example.demo.dto.set.SetPageResponse;

import java.util.List;

public interface CardService {
    CardPageResponse findPagedList(CardSearchRequest request);
    CardResponse findById(int id);
    FeaturedDecksResponse findDecksByCard(int cardId, int limit);
    SetPageResponse findSetsByCard(int cardId, SetPageRequest request);
    List<String> findTypes();
    List<String> findArchetypes();
    List<String> findRaces(String type);
    List<String> findAttributes();
}

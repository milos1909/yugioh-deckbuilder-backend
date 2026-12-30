package com.example.demo.controllers;

import com.example.demo.dto.card.CardResponse;
import com.example.demo.dto.card.CardPageResponse;
import com.example.demo.dto.card.CardSearchRequest;
import com.example.demo.dto.deck.FeaturedDecksResponse;
import com.example.demo.dto.set.SetPageRequest;
import com.example.demo.dto.set.SetPageResponse;
import com.example.demo.services.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/card")
@RequiredArgsConstructor
public class CardController {
    private final CardService cardService;

    @GetMapping("/get-page-list")
    public CardPageResponse getPageList(@Valid @ModelAttribute CardSearchRequest request) {
        return cardService.findPagedList(request);
    }

    @GetMapping("/{id:[0-9]+}")
    public CardResponse getCard(@PathVariable int id) {
        return cardService.findById(id);
    }

    @GetMapping("/{id:[0-9]+}/decks")
    public FeaturedDecksResponse getDecksByCard(@PathVariable int id,
                                                @RequestParam(defaultValue = "3") int limit) {
        return cardService.findDecksByCard(id, limit);
    }

    @GetMapping("/{id:[0-9]+}/sets")
    public SetPageResponse getSetsByCard(@PathVariable int id, @Valid @ModelAttribute SetPageRequest request) {
        return cardService.findSetsByCard(id, request);
    }

    @GetMapping("/types")
    public List<String> getTypes() {
        return cardService.findTypes();
    }

    @GetMapping("/archetypes")
    public List<String> getArchetypes() {
        return cardService.findArchetypes();
    }

    @GetMapping("/races")
    public List<String> getRaces(@RequestParam String type) {
        return cardService.findRaces(type);
    }

    @GetMapping("/attributes")
    public List<String> getAttributes() {
        return cardService.findAttributes();
    }
}

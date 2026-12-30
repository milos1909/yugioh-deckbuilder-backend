package com.example.demo.controllers;

import com.example.demo.entities.User;
import com.example.demo.dto.deck.DeckMetadataRequest;
import com.example.demo.dto.deck.DeckPageResponse;
import com.example.demo.dto.deck.DeckPageRequest;
import com.example.demo.dto.deck.DeckRequest;
import com.example.demo.dto.deck.DeckResponse;
import com.example.demo.dto.deck.DeckSearchRequest;
import com.example.demo.dto.deck.DeckSummaryResponse;
import com.example.demo.services.DeckService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("deck")
@RequiredArgsConstructor
public class DeckController {
    private final DeckService deckService;

    @GetMapping
    public DeckPageResponse getPublicDecks(@Valid @ModelAttribute DeckSearchRequest request) {
        return deckService.findPublicDecks(request);
    }

    @GetMapping("my")
    public DeckPageResponse getMyDecks(@Valid @ModelAttribute DeckPageRequest request,
                                    @AuthenticationPrincipal User user) {
        return deckService.findMyDecks(request, user.getId());
    }

    @GetMapping("{id:[0-9]+}")
    public DeckResponse getDeckById(@PathVariable Integer id, @AuthenticationPrincipal User user) {
        return deckService.findDeckById(id, user == null ? null : user.getId());
    }

    @PutMapping("{id:[0-9]+}")
    public DeckSummaryResponse update(@PathVariable Integer id, @Valid @RequestBody DeckRequest request,
                                      @AuthenticationPrincipal User user) {
        return deckService.update(id, request, user.getId());
    }

    @PatchMapping("{id:[0-9]+}")
    public DeckSummaryResponse updateMetadata(@PathVariable Integer id,
                                              @Valid @RequestBody DeckMetadataRequest request,
                                              @AuthenticationPrincipal User user) {
        return deckService.updateMetadata(id, request, user.getId());
    }

    @DeleteMapping("{id:[0-9]+}")
    public ResponseEntity<Void> delete(@PathVariable Integer id, @AuthenticationPrincipal User user) {
        deckService.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<DeckSummaryResponse> createDeck(@Valid @RequestBody DeckRequest request,
                                                          @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deckService.create(request, user.getId()));
    }

    @PostMapping("{id:[0-9]+}/copy")
    public ResponseEntity<DeckSummaryResponse> copyDeck(@PathVariable Integer id,
                                                        @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deckService.copy(id, user.getId()));
    }
}

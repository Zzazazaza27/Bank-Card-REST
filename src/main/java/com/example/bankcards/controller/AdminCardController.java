package com.example.bankcards.controller;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/cards")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCardController {

    private final CardService cardService;

    public AdminCardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    public CardResponse create(@Valid @RequestBody CardCreateRequest request) {
        return cardService.adminCreateCard(request);
    }

    @GetMapping
    public Page<CardResponse> list(Pageable pageable) {
        return cardService.adminListAll(pageable);
    }

    @PostMapping("/{id}/block")
    public CardResponse block(@PathVariable("id") Long id) {
        return cardService.adminSetStatus(id, CardStatus.BLOCKED);
    }

    @PostMapping("/{id}/activate")
    public CardResponse activate(@PathVariable("id") Long id) {
        return cardService.adminSetStatus(id, CardStatus.ACTIVE);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        cardService.adminDelete(id);
    }
}

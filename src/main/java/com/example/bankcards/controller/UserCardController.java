package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.CurrentUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@PreAuthorize("hasRole('USER')")
public class UserCardController {

    private final CardService cardService;
    private final CurrentUserService currentUserService;

    public UserCardController(CardService cardService, CurrentUserService currentUserService) {
        this.cardService = cardService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public Page<CardResponse> list(@RequestParam(value = "last4", required = false) String last4, Pageable pageable) {
        User user = currentUserService.requireCurrentUser();
        return cardService.userList(user, last4, pageable);
    }

    @GetMapping("/{id}")
    public CardResponse get(@PathVariable("id") Long id) {
        User user = currentUserService.requireCurrentUser();
        return cardService.userGetById(user, id);
    }

    @PostMapping("/{id}/request-block")
    public CardResponse requestBlock(@PathVariable("id") Long id) {
        User user = currentUserService.requireCurrentUser();
        return cardService.userRequestBlock(user, id);
    }
}

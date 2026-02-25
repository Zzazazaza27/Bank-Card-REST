package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferCreateRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CurrentUserService;
import com.example.bankcards.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
@PreAuthorize("hasRole('USER')")
public class TransferController {

    private final TransferService transferService;
    private final CurrentUserService currentUserService;

    public TransferController(TransferService transferService, CurrentUserService currentUserService) {
        this.transferService = transferService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    public TransferResponse create(@Valid @RequestBody TransferCreateRequest request) {
        User user = currentUserService.requireCurrentUser();
        return transferService.createTransfer(user, request);
    }
}

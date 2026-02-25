package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.PanCryptoService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardServiceTest {

    @Test
    void adminCreateCard_ownerNotFound_throwsNotFound() {
        CardRepository cardRepository = mock(CardRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        PanCryptoService crypto = mock(PanCryptoService.class);

        CardService service = new CardService(cardRepository, userRepository, crypto);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        CardCreateRequest req = new CardCreateRequest();
        req.setOwnerId(1L);
        req.setPan("4111111111111111");
        req.setExpiryMonth(12);
        req.setExpiryYear(2099);
        req.setInitialBalance(BigDecimal.ZERO);

        assertThrows(NotFoundException.class, () -> service.adminCreateCard(req));
    }

    @Test
    void adminCreateCard_invalidPan_throwsBadRequest() {
        CardRepository cardRepository = mock(CardRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        PanCryptoService crypto = mock(PanCryptoService.class);

        CardService service = new CardService(cardRepository, userRepository, crypto);

        User owner = new User();
        owner.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        CardCreateRequest req = new CardCreateRequest();
        req.setOwnerId(1L);
        req.setPan("abcd");
        req.setExpiryMonth(12);
        req.setExpiryYear(2099);
        req.setInitialBalance(BigDecimal.ZERO);

        assertThrows(BadRequestException.class, () -> service.adminCreateCard(req));
    }

    @Test
    void adminCreateCard_negativeBalance_throwsBadRequest() {
        CardRepository cardRepository = mock(CardRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        PanCryptoService crypto = mock(PanCryptoService.class);

        CardService service = new CardService(cardRepository, userRepository, crypto);

        User owner = new User();
        owner.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        CardCreateRequest req = new CardCreateRequest();
        req.setOwnerId(1L);
        req.setPan("4111111111111111");
        req.setExpiryMonth(12);
        req.setExpiryYear(2099);
        req.setInitialBalance(new BigDecimal("-1"));

        assertThrows(BadRequestException.class, () -> service.adminCreateCard(req));
    }
}

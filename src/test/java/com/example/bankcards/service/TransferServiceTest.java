package com.example.bankcards.service;

import com.example.bankcards.dto.TransferCreateRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransferServiceTest {

    @Test
    void createTransfer_success_updatesBalances_andSavesTransfer() {
        CardRepository cardRepository = mock(CardRepository.class);
        TransferRepository transferRepository = mock(TransferRepository.class);
        TransferService service = new TransferService(cardRepository, transferRepository);

        User user = new User();
        user.setId(10L);

        Card from = new Card();
        from.setId(1L);
        from.setOwner(user);
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(new BigDecimal("100.00"));
        from.setBlockRequested(false);

        Card to = new Card();
        to.setId(2L);
        to.setOwner(user);
        to.setStatus(CardStatus.ACTIVE);
        to.setBalance(new BigDecimal("5.00"));
        to.setBlockRequested(false);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        ArgumentCaptor<Transfer> captor = ArgumentCaptor.forClass(Transfer.class);
        when(transferRepository.save(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        TransferCreateRequest req = new TransferCreateRequest();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(new BigDecimal("20.00"));

        var resp = service.createTransfer(user, req);

        assertEquals(new BigDecimal("80.00"), from.getBalance());
        assertEquals(new BigDecimal("25.00"), to.getBalance());
        assertEquals(1L, resp.getFromCardId());
        assertEquals(2L, resp.getToCardId());
        assertEquals(new BigDecimal("20.00"), resp.getAmount());

        Transfer saved = captor.getValue();
        assertEquals(from, saved.getFromCard());
        assertEquals(to, saved.getToCard());
        assertEquals(new BigDecimal("20.00"), saved.getAmount());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void createTransfer_insufficientFunds_throwsBadRequest() {
        CardRepository cardRepository = mock(CardRepository.class);
        TransferRepository transferRepository = mock(TransferRepository.class);
        TransferService service = new TransferService(cardRepository, transferRepository);

        User user = new User();
        user.setId(10L);

        Card from = new Card();
        from.setId(1L);
        from.setOwner(user);
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(new BigDecimal("10.00"));
        from.setBlockRequested(false);

        Card to = new Card();
        to.setId(2L);
        to.setOwner(user);
        to.setStatus(CardStatus.ACTIVE);
        to.setBalance(new BigDecimal("0.00"));
        to.setBlockRequested(false);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        TransferCreateRequest req = new TransferCreateRequest();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(new BigDecimal("20.00"));

        assertThrows(BadRequestException.class, () -> service.createTransfer(user, req));
        verify(transferRepository, never()).save(any());
    }

    @Test
    void createTransfer_foreignCard_hiddenAsNotFound() {
        CardRepository cardRepository = mock(CardRepository.class);
        TransferRepository transferRepository = mock(TransferRepository.class);
        TransferService service = new TransferService(cardRepository, transferRepository);

        User user = new User();
        user.setId(10L);

        User other = new User();
        other.setId(11L);

        Card from = new Card();
        from.setId(1L);
        from.setOwner(user);
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(new BigDecimal("10.00"));
        from.setBlockRequested(false);

        Card to = new Card();
        to.setId(2L);
        to.setOwner(other);
        to.setStatus(CardStatus.ACTIVE);
        to.setBalance(new BigDecimal("0.00"));
        to.setBlockRequested(false);

        when(cardRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        TransferCreateRequest req = new TransferCreateRequest();
        req.setFromCardId(1L);
        req.setToCardId(2L);
        req.setAmount(new BigDecimal("1.00"));

        assertThrows(NotFoundException.class, () -> service.createTransfer(user, req));
    }
}

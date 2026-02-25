package com.example.bankcards.service;

import com.example.bankcards.dto.TransferCreateRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
public class TransferService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    public TransferService(CardRepository cardRepository, TransferRepository transferRepository) {
        this.cardRepository = cardRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse createTransfer(User user, TransferCreateRequest request) {
        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new BadRequestException("fromCardId and toCardId must be different");
        }

        BigDecimal amount = requirePositive(request.getAmount());

        Long firstLock = Math.min(request.getFromCardId(), request.getToCardId());
        Long secondLock = Math.max(request.getFromCardId(), request.getToCardId());

        Card c1 = cardRepository.findByIdForUpdate(firstLock)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        Card c2 = cardRepository.findByIdForUpdate(secondLock)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        Card from = c1.getId().equals(request.getFromCardId()) ? c1 : c2;
        Card to = c1.getId().equals(request.getToCardId()) ? c1 : c2;

        if (!from.getOwner().getId().equals(user.getId()) || !to.getOwner().getId().equals(user.getId())) {
            throw new NotFoundException("Card not found");
        }

        requireActive(from);
        requireActive(to);

        if (from.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        Transfer transfer = new Transfer();
        transfer.setFromCard(from);
        transfer.setToCard(to);
        transfer.setAmount(amount);
        transfer.setCreatedAt(OffsetDateTime.now());
        transferRepository.save(transfer);

        return toResponse(transfer);
    }

    private static void requireActive(Card card) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Card is not active");
        }
        if (card.isBlockRequested()) {
            throw new BadRequestException("Card block requested");
        }
    }

    private static BigDecimal requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BadRequestException("Amount must be positive");
        }
        return amount;
    }

    private static TransferResponse toResponse(Transfer transfer) {
        TransferResponse resp = new TransferResponse();
        resp.setId(transfer.getId());
        resp.setFromCardId(transfer.getFromCard().getId());
        resp.setToCardId(transfer.getToCard().getId());
        resp.setAmount(transfer.getAmount());
        resp.setCreatedAt(transfer.getCreatedAt());
        return resp;
    }
}

package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardMaskUtil;
import com.example.bankcards.util.PanCryptoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final PanCryptoService panCryptoService;

    public CardService(CardRepository cardRepository, UserRepository userRepository, PanCryptoService panCryptoService) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.panCryptoService = panCryptoService;
    }

    @Transactional
    public CardResponse adminCreateCard(CardCreateRequest request) {
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new NotFoundException("Owner not found"));

        String pan = normalizePan(request.getPan());
        validateExpiry(request.getExpiryMonth(), request.getExpiryYear());

        Card card = new Card();
        card.setOwner(owner);
        card.setPanEncrypted(panCryptoService.encrypt(pan));
        card.setPanLast4(pan.substring(pan.length() - 4));
        card.setExpiryMonth(request.getExpiryMonth());
        card.setExpiryYear(request.getExpiryYear());
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(requireNonNegative(request.getInitialBalance()));
        card.setBlockRequested(false);

        cardRepository.save(card);
        return toResponse(card);
    }

    @Transactional
    public CardResponse adminSetStatus(Long cardId, CardStatus status) {
        Card card = cardRepository.findByIdForUpdate(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        card.setStatus(status);
        if (status == CardStatus.ACTIVE) {
            card.setBlockRequested(false);
        }
        return toResponse(card);
    }

    @Transactional
    public void adminDelete(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new NotFoundException("Card not found");
        }
        cardRepository.deleteById(cardId);
    }

    public Page<CardResponse> adminListAll(Pageable pageable) {
        return cardRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<CardResponse> userList(User user, String last4Query, Pageable pageable) {
        Page<Card> page;
        if (last4Query == null || last4Query.isBlank()) {
            page = cardRepository.findByOwnerId(user.getId(), pageable);
        } else {
            page = cardRepository.findByOwnerIdAndPanLast4Containing(user.getId(), last4Query.trim(), pageable);
        }
        return page.map(this::toResponse);
    }

    @Transactional
    public CardResponse userGetById(User user, Long cardId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, user.getId())
                .orElseThrow(() -> new NotFoundException("Card not found"));
        return toResponse(card);
    }

    @Transactional
    public CardResponse userRequestBlock(User user, Long cardId) {
        Card card = cardRepository.findByIdAndOwnerIdForUpdate(cardId, user.getId())
                .orElseThrow(() -> new NotFoundException("Card not found"));

        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new BadRequestException("Card is expired");
        }

        card.setBlockRequested(true);
        return toResponse(card);
    }

    private CardResponse toResponse(Card card) {
        CardResponse resp = new CardResponse();
        resp.setId(card.getId());
        resp.setOwnerId(card.getOwner().getId());
        resp.setMaskedPan(CardMaskUtil.maskLast4(card.getPanLast4()));
        resp.setExpiryMonth(card.getExpiryMonth());
        resp.setExpiryYear(card.getExpiryYear());
        resp.setStatus(card.getStatus());
        resp.setBalance(card.getBalance());
        resp.setBlockRequested(card.isBlockRequested());
        return resp;
    }

    private static String normalizePan(String pan) {
        if (pan == null) {
            throw new BadRequestException("PAN is required");
        }
        String cleaned = pan.replaceAll("\\s+", "");
        if (!cleaned.matches("\\d{12,19}")) {
            throw new BadRequestException("Invalid PAN format");
        }
        return cleaned;
    }

    private static BigDecimal requireNonNegative(BigDecimal value) {
        if (value == null) {
            throw new BadRequestException("Balance is required");
        }
        if (value.signum() < 0) {
            throw new BadRequestException("Balance cannot be negative");
        }
        return value;
    }

    private static void validateExpiry(Integer month, Integer year) {
        if (month == null || year == null) {
            throw new BadRequestException("Expiry is required");
        }
        YearMonth expiry = YearMonth.of(year, month);
        YearMonth current = YearMonth.now();
        if (expiry.isBefore(current)) {
            throw new BadRequestException("Card is expired");
        }
    }
}

package com.payments.service;

import com.payments.dto.TransferRequest;
import com.payments.dto.TransferResponse;
import com.payments.entity.Account;
import com.payments.entity.LedgerEntry;
import com.payments.enums.EntryType;
import com.payments.exception.AccountNotFoundException;
import com.payments.exception.InsufficientBalanceException;
import com.payments.exception.InvalidTransferException;
import com.payments.repository.AccountRepository;
import com.payments.repository.LedgerEntryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TransferService {

    private static final BigDecimal MAX_BALANCE =
            new BigDecimal("99999999999999999.99");

    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransferService(
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerEntryRepository) {

        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {

        Long fromId = request.fromAccountId();
        Long toId = request.toAccountId();
        BigDecimal amount = request.amount();

        if (fromId == null || toId == null
                || fromId <= 0 || toId <= 0) {
            throw new InvalidTransferException(
                    "Invalid account IDs");
        }

        if (fromId.equals(toId)) {
            throw new InvalidTransferException(
                    "Cannot transfer to the same account");
        }

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.scale() > 2
                || amount.compareTo(MAX_BALANCE) > 0) {
            throw new InvalidTransferException(
                    "Invalid transfer amount");
        }

        // Acquire locks in consistent order
        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        Account firstAccount = accountRepository
                .findByIdForUpdate(firstId)
                .orElseThrow(() ->
                        new AccountNotFoundException(firstId));

        Account secondAccount = accountRepository
                .findByIdForUpdate(secondId)
                .orElseThrow(() ->
                        new AccountNotFoundException(secondId));

        Account sender = fromId.equals(firstId)
                ? firstAccount : secondAccount;

        Account receiver = toId.equals(firstId)
                ? firstAccount : secondAccount;

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient account balance");
        }

        BigDecimal receiverBalance =
                receiver.getBalance().add(amount);

        if (receiverBalance.compareTo(MAX_BALANCE) > 0) {
            throw new InvalidTransferException(
                    "Receiver balance exceeds allowed limit");
        }

        // Update account balances
        sender.setBalance(
                sender.getBalance().subtract(amount));

        receiver.setBalance(receiverBalance);

        UUID transactionId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now();

        // Create debit entry
        LedgerEntry debit = createLedgerEntry(
                transactionId,
                sender,
                EntryType.DEBIT,
                amount,
                createdAt
        );

        // Create credit entry
        LedgerEntry credit = createLedgerEntry(
                transactionId,
                receiver,
                EntryType.CREDIT,
                amount,
                createdAt
        );

        ledgerEntryRepository.saveAll(
                List.of(debit, credit));

        return new TransferResponse(
                transactionId,
                fromId,
                toId,
                amount,
                "SUCCESS",
                createdAt
        );
    }

    private LedgerEntry createLedgerEntry(
            UUID transactionId,
            Account account,
            EntryType entryType,
            BigDecimal amount,
            OffsetDateTime createdAt) {

        LedgerEntry entry = new LedgerEntry();

        entry.setTransactionId(transactionId);
        entry.setAccount(account);
        entry.setEntryType(entryType);
        entry.setAmount(amount);
        entry.setCreatedAt(createdAt);

        return entry;
    }
}
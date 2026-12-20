
package com.fintrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fintrack.model.TransactionType;

class TransactionServiceTest {

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService();
    }

    @Test
    void shouldRejectInvalidUserId() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                0, 1, TransactionType.EXPENSE,
                new BigDecimal("100.00"),
                "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectInvalidCategoryId() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 0, TransactionType.EXPENSE,
                new BigDecimal("100.00"),
                "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectNullTransactionType() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, null,
                new BigDecimal("100.00"),
                "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, TransactionType.EXPENSE,
                BigDecimal.ZERO, "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, TransactionType.EXPENSE,
                new BigDecimal("-50.00"),
                "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectMoreThanTwoDecimalPlaces() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, TransactionType.EXPENSE,
                new BigDecimal("100.555"),
                "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectAmountExceedingDatabaseLimit() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, TransactionType.EXPENSE,
                new BigDecimal("12345678901.00"),
                "Test", LocalDate.now()
            )
        );
    }

    @Test
    void shouldRejectMissingTransactionDate() {
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, TransactionType.EXPENSE,
                new BigDecimal("100.00"),
                "Test", null
            )
        );
    }

    @Test
    void shouldRejectDescriptionLongerThan255Characters() {
        String description = "A".repeat(256);

        assertThrows(IllegalArgumentException.class, () ->
            transactionService.createTransaction(
                1, 1, TransactionType.EXPENSE,
                new BigDecimal("100.00"),
                description, LocalDate.now()
            )
        );
    }
}

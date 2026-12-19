
package com.fintrack.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(
    long id,
    long userId,
    long categoryId,
    TransactionType type,
    BigDecimal amount,
    String description,
    LocalDate transactionDate
) {
}

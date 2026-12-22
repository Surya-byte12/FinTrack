
package com.fintrack.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Budget(
        long id,
        long userId,
        long categoryId,
        BigDecimal budgetAmount,
        LocalDate budgetMonth
) {
}

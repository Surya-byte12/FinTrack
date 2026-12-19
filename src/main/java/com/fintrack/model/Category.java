
package com.fintrack.model;

public record Category(
    long id,
    long userId,
    String name,
    TransactionType type
) {
}

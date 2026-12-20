
package com.fintrack.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.fintrack.model.Category;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService() {
        this.transactionRepository = new TransactionRepository();
        this.categoryRepository = new CategoryRepository();
    }

    public long createTransaction(
            long userId,
            long categoryId,
            TransactionType type,
            BigDecimal amount,
            String description,
            LocalDate transactionDate
    ) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                "Invalid user."
            );
        }

        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                "Please select a valid category."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                "Please select transaction type."
            );
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Amount must be greater than zero."
            );
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                "Amount cannot have more than 2 decimal places."
            );
        }

        if (amount.precision() - amount.scale() > 10) {
            throw new IllegalArgumentException(
                "Amount exceeds the supported limit."
            );
        }

        if (transactionDate == null) {
            throw new IllegalArgumentException(
                "Transaction date is required."
            );
        }

        if (description != null) {
            description = description.trim();

            if (description.isEmpty()) {
                description = null;
            }

            if (description != null &&
                    description.length() > 255) {

                throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters."
                );
            }
        }

        List<Category> categories =
            categoryRepository.findByUserId(userId);

        Category selectedCategory = categories.stream()
            .filter(category ->
                category.id() == categoryId
            )
            .findFirst()
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Category does not belong to this user."
                )
            );

        if (selectedCategory.type() != type) {
            throw new IllegalArgumentException(
                "Category type does not match transaction type."
            );
        }

        Transaction transaction = new Transaction(
            0,
            userId,
            categoryId,
            type,
            amount.setScale(2),
            description,
            transactionDate
        );

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactions(long userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                "Invalid user."
            );
        }

        return transactionRepository.findAllByUserId(userId);
    }

    public boolean deleteTransaction(
            long transactionId,
            long userId
    ) throws SQLException {

        if (transactionId <= 0 || userId <= 0) {
            throw new IllegalArgumentException(
                "Invalid transaction or user."
            );
        }

        return transactionRepository.delete(
            transactionId,
            userId
        );
    }


    public List<Category> getCategories(long userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user.");
        }

        return categoryRepository.findByUserId(userId);
    }

}

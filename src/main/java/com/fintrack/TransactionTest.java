
package com.fintrack;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.model.Category;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.TransactionService;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class TransactionTest {

    public static void main(String[] args) throws Exception {

        try {

            UserRepository userRepository =
                new UserRepository();

            String email = "demo@fintrack.local";

            var user = userRepository.findByEmail(email);

            if (user == null) {
                throw new IllegalStateException(
                    "User not found. Check the registered email."
                );
            }

            long userId = user.id();

            System.out.println(
                "Testing transactions for: " + user.fullName()
            );

            CategoryRepository categoryRepository =
                new CategoryRepository();

            List<Category> categories =
                categoryRepository.findByUserId(userId);

            Category expenseCategory = categories.stream()
                .filter(category ->
                    category.name().equals("Test Expense")
                    && category.type() == TransactionType.EXPENSE
                )
                .findFirst()
                .orElse(null);

            if (expenseCategory == null) {

                long categoryId = categoryRepository.save(
                    userId,
                    "Test Expense",
                    TransactionType.EXPENSE
                );

                expenseCategory = new Category(
                    categoryId,
                    userId,
                    "Test Expense",
                    TransactionType.EXPENSE
                );
            }

            TransactionService transactionService =
                new TransactionService();

            long transactionId =
                transactionService.createTransaction(

                    userId,

                    expenseCategory.id(),

                    TransactionType.EXPENSE,

                    new BigDecimal("125.50"),

                    "FinTrack transaction verification",

                    LocalDate.now()
                );

            System.out.println(
                "\nTransaction inserted successfully!"
            );

            System.out.println(
                "Generated ID: " + transactionId
            );

            List<Transaction> transactions =
                transactionService.getTransactions(userId);

            Transaction savedTransaction = transactions.stream()
                .filter(transaction ->
                    transaction.id() == transactionId
                )
                .findFirst()
                .orElseThrow(() ->
                    new IllegalStateException(
                        "Inserted transaction was not retrieved."
                    )
                );

            System.out.println("\nRetrieved transaction:");

            System.out.println(
                "ID: " + savedTransaction.id()
            );

            System.out.println(
                "Amount: ₹" + savedTransaction.amount()
            );

            System.out.println(
                "Type: " + savedTransaction.type()
            );

            System.out.println(
                "Description: " + savedTransaction.description()
            );

            System.out.println(
                "Date: " + savedTransaction.transactionDate()
            );

            System.out.println(
                "\nTRANSACTION TEST PASSED!"
            );

        } finally {

            DatabaseConfig.closeDataSource();

            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }
}

package Entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class CashTransaction {

    private final UUID transactionId;
    private final LocalDateTime executedAt;
    private final CashTransactionType type;
    private final BigDecimal amount;

    public CashTransaction(
            CashTransactionType type,
            BigDecimal amount
    ) {
        this.transactionId = UUID.randomUUID();
        this.executedAt = LocalDateTime.now();
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null.");

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }

        this.amount = amount;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public CashTransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getCashFlow() {
        return type == CashTransactionType.DEPOSIT
                ? amount
                : amount.negate();
    }
}
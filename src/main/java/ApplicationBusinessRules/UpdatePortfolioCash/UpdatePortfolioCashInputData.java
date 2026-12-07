package ApplicationBusinessRules.UpdatePortfolioCash;

import java.math.BigDecimal;
import java.util.UUID;

public class UpdatePortfolioCashInputData {

    private final UUID portfolioId;
    private final BigDecimal amount;
    private final CashOperation operation;

    // Retain compatibility with existing deposit calls
    public UpdatePortfolioCashInputData(UUID portfolioId, BigDecimal amount) {
        this(portfolioId, amount, CashOperation.DEPOSIT);
    }

    public UpdatePortfolioCashInputData(
            UUID portfolioId,
            BigDecimal amount,
            CashOperation operation
    ) {
        this.portfolioId = portfolioId;
        this.amount = amount;
        this.operation = operation;
    }

    public UUID getPortfolioId() {
        return portfolioId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public CashOperation getOperation() {
        return operation;
    }
}
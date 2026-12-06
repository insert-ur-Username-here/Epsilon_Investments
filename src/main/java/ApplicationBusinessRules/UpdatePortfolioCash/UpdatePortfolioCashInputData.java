package ApplicationBusinessRules.UpdatePortfolioCash;

import java.math.BigDecimal;
import java.util.UUID;

public class UpdatePortfolioCashInputData {

    private final UUID portfolioId;
    private final BigDecimal amount;

    public UpdatePortfolioCashInputData(UUID portfolioId, BigDecimal amount) {
        this.portfolioId = portfolioId;
        this.amount = amount;
    }

    public UUID getPortfolioId() {
        return portfolioId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
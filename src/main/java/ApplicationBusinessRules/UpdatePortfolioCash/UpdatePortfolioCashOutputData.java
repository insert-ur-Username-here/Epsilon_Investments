package ApplicationBusinessRules.UpdatePortfolioCash;

import java.math.BigDecimal;

public class UpdatePortfolioCashOutputData {

    private final String portfolioName;
    private final BigDecimal amountAdded;
    private final BigDecimal newCashBalance;
    private final BigDecimal newPortfolioValue;

    public UpdatePortfolioCashOutputData(
            String portfolioName,
            BigDecimal amountAdded,
            BigDecimal newCashBalance,
            BigDecimal newPortfolioValue
    ) {
        this.portfolioName = portfolioName;
        this.amountAdded = amountAdded;
        this.newCashBalance = newCashBalance;
        this.newPortfolioValue = newPortfolioValue;
    }

    // Getters
    public String getPortfolioName() {
        return portfolioName;
    }

    public BigDecimal getAmountAdded() {
        return amountAdded;
    }

    public BigDecimal getNewCashBalance() {
        return newCashBalance;
    }

    public BigDecimal getNewPortfolioValue() {
        return newPortfolioValue;
    }
}
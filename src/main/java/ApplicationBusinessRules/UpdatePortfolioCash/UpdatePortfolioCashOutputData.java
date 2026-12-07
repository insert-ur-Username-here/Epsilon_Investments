package ApplicationBusinessRules.UpdatePortfolioCash;

import java.math.BigDecimal;

public class UpdatePortfolioCashOutputData {

    private final String portfolioName;
    private final BigDecimal amountAdded;
    private final BigDecimal newCashBalance;
    private final BigDecimal newPortfolioValue;
    private final CashOperation operation;

    public UpdatePortfolioCashOutputData(
            String portfolioName,
            BigDecimal amountAdded,
            BigDecimal newCashBalance,
            BigDecimal newPortfolioValue,
            CashOperation operation
    ) {
        this.portfolioName = portfolioName;
        this.amountAdded = amountAdded;
        this.newCashBalance = newCashBalance;
        this.newPortfolioValue = newPortfolioValue;
        this.operation = operation;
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

    public CashOperation getOperation() {
        return operation;
    }
}
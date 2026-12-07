package ApplicationBusinessRules.UpdatePortfolioCash;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import Entities.Portfolio;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class UpdatePortfolioCashInteractor implements UpdatePortfolioCashInputBoundary {

    private final PortfolioDataAccessInterface portfolioDataAccess;
    private final UpdatePortfolioCashOutputBoundary outputBoundary;

    public UpdatePortfolioCashInteractor(
            PortfolioDataAccessInterface portfolioDataAccess,
            UpdatePortfolioCashOutputBoundary outputBoundary
    ) {
        this.portfolioDataAccess = Objects.requireNonNull(portfolioDataAccess);
        this.outputBoundary = Objects.requireNonNull(outputBoundary);
    }

    @Override
    public void execute(UpdatePortfolioCashInputData inputData) {
        try {
            if (inputData == null) {
                throw new IllegalArgumentException("Cash input cannot be null.");
            }
            UUID portfolioId = Objects.requireNonNull(
                    inputData.getPortfolioId(), "Portfolio ID cannot be null.");
            BigDecimal amount = Objects.requireNonNull(
                    inputData.getAmount(), "Amount cannot be null.");

            Portfolio portfolio = portfolioDataAccess.findById(portfolioId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Portfolio not found: " + portfolioId));

            // Rejects zero/negative amounts; also records the external cash flow
            // so the deposit isn't counted as profit in the stats
            CashOperation operation = Objects.requireNonNull(
                    inputData.getOperation(),
                    "Cash operation cannot be null."
            );
            switch (operation) {
                case DEPOSIT:
                    portfolio.depositCash(amount);
                    break;

                case WITHDRAWAL:
                    portfolio.withdrawCash(amount);
                    break;
            }

            portfolioDataAccess.save(portfolio);

            outputBoundary.prepareSuccessView(new UpdatePortfolioCashOutputData(
                    portfolio.getPortfolioName(),
                    amount,
                    portfolio.getCashBalance(),
                    portfolio.getPortfolioValue(),
                    operation
            ));
        } catch (IllegalArgumentException | NullPointerException e) {
            outputBoundary.prepareFailView(e.getMessage());
        }
    }
}
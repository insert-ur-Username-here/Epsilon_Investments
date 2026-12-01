package ApplicationBusinessRules.DeletePortfolio;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import Entities.Portfolio;

import java.util.Objects;
import java.util.Optional;

public class DeletePortfolioInteractor implements DeletePortfolioInputBoundary {

    private final PortfolioDataAccessInterface portfolioDataAccessInterface;
    private final DeletePortfolioOutputBoundary outputBoundary;

    // Constructor
    public DeletePortfolioInteractor(
            PortfolioDataAccessInterface portfolioDataAccessInterface,
            DeletePortfolioOutputBoundary outputBoundary) {
        this.portfolioDataAccessInterface = Objects.requireNonNull(portfolioDataAccessInterface,
                "Portfolio repository cannot be null.");

        this.outputBoundary = Objects.requireNonNull(outputBoundary,
                "Output boundary cannot be null.");
    }

    // Execute use case
    @Override
    public void execute(DeletePortfolioInputData inputData) {
        if (inputData == null || inputData.getPortfolioId() == null) {
            outputBoundary.prepareFailView(
                    "Invalid portfolio ID."
            );
            return;
        }
        Optional<Portfolio> portfolio = portfolioDataAccessInterface.findById(inputData.getPortfolioId());

        // Existence check
        if (portfolio.isEmpty()) {
            outputBoundary.prepareFailView(
                    "Portfolio does not exist."
            );
            return;
        }

        // Get data before deletion
        Portfolio portfolioToDelete = portfolio.get();
        portfolioDataAccessInterface.delete(portfolioToDelete.getPortfolioId());

        // Output
        DeletePortfolioOutputData outputData =
                new DeletePortfolioOutputData(
                        portfolioToDelete.getPortfolioId(),
                        portfolioToDelete.getPortfolioName()
                );

        outputBoundary.prepareSuccessView(outputData);
    }
}
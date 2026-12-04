package ApplicationBusinessRules.DeletePortfolio;

public interface DeletePortfolioOutputBoundary {
    void prepareSuccessView(DeletePortfolioOutputData outputData);

    void prepareFailView(String errorMessage);
}

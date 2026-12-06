package ApplicationBusinessRules.CheckPortfolioStatsByTime;

public interface CheckPortfolioStatsByTimeOutputBoundary {
    void prepareSuccessView(CheckPortfolioStatsByTimeOutputData outputData);

    void prepareFailView(String errorMessage);
}
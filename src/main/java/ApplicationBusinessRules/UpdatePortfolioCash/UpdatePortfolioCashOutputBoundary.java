package ApplicationBusinessRules.UpdatePortfolioCash;

public interface UpdatePortfolioCashOutputBoundary {
    void prepareSuccessView(UpdatePortfolioCashOutputData outputData);

    void prepareFailView(String errorMessage);
}
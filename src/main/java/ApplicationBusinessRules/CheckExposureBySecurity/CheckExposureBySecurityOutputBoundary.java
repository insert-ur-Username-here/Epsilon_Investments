package ApplicationBusinessRules.CheckExposureBySecurity;

public interface CheckExposureBySecurityOutputBoundary {
    void prepareSuccessView(CheckExposureBySecurityOutputData outputData);

    void prepareFailView(String errorMessage);
}
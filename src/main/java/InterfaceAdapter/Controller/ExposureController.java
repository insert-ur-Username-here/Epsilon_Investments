package InterfaceAdapter.Controller;

import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityInputBoundary;
import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityInputData;

import java.util.UUID;

public class ExposureController {

    private final CheckExposureBySecurityInputBoundary interactor;

    public ExposureController(CheckExposureBySecurityInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * searchQuery may be null or blank to show every security.
     */
    public void checkExposure(UUID portfolioId, String searchQuery) {
        interactor.execute(new CheckExposureBySecurityInputData(portfolioId, searchQuery));
    }
}
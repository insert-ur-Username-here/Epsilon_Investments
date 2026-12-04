package ApplicationBusinessRules.CheckExposureBySecurity;

import java.util.UUID;

public class CheckExposureBySecurityInputData {

    private final UUID portfolioId;
    private final String searchQuery; // null or blank = show everything

    public CheckExposureBySecurityInputData(UUID portfolioId, String searchQuery) {
        this.portfolioId = portfolioId;
        this.searchQuery = searchQuery;
    }

    public UUID getPortfolioId() {
        return portfolioId;
    }

    public String getSearchQuery() {
        return searchQuery;
    }
}
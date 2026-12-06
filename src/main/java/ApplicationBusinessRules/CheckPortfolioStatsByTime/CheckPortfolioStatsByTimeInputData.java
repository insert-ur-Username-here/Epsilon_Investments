package ApplicationBusinessRules.CheckPortfolioStatsByTime;

import java.util.UUID;

public class CheckPortfolioStatsByTimeInputData {

    private final UUID portfolioId;
    private final StatsTimeRange range;

    public CheckPortfolioStatsByTimeInputData(UUID portfolioId, StatsTimeRange range) {
        this.portfolioId = portfolioId;
        this.range = range;
    }

    public UUID getPortfolioId() {
        return portfolioId;
    }

    public StatsTimeRange getRange() {
        return range;
    }
}
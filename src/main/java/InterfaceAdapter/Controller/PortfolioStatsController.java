package InterfaceAdapter.Controller;

import ApplicationBusinessRules.CheckPortfolioStatsByTime.CheckPortfolioStatsByTimeInputBoundary;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.CheckPortfolioStatsByTimeInputData;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.StatsTimeRange;

import java.util.UUID;

public class PortfolioStatsController {

    private final CheckPortfolioStatsByTimeInputBoundary interactor;

    public PortfolioStatsController(
            CheckPortfolioStatsByTimeInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Called by the 1D / 1W / 1M / 6M / YTD / 1Y / 5Y buttons.
     */
    public void checkStats(UUID portfolioId, StatsTimeRange range) {
        interactor.execute(
                new CheckPortfolioStatsByTimeInputData(portfolioId, range)
        );
    }
}
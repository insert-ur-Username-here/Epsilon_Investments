package ApplicationBusinessRules.CheckPortfolioStatsByTime;

import java.time.LocalDate;

public enum StatsTimeRange {
    DAY, WEEK, MONTH, SIX_MONTHS, YTD, YEAR, FIVE_YEARS;

    /**
     * The date the range reaches back to, counted from endDate.
     */
    public LocalDate startFor(LocalDate endDate) {
        switch (this) {
            case DAY:
                return endDate.minusDays(1);
            case WEEK:
                return endDate.minusWeeks(1);
            case MONTH:
                return endDate.minusMonths(1);
            case SIX_MONTHS:
                return endDate.minusMonths(6);
            case YTD:
                return LocalDate.of(endDate.getYear(), 1, 1);
            case YEAR:
                return endDate.minusYears(1);
            case FIVE_YEARS:
                return endDate.minusYears(5);
            default:
                throw new IllegalStateException("Unknown range: " + this);
        }
    }
}
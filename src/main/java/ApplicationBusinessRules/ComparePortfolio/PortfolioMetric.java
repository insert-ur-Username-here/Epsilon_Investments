package ApplicationBusinessRules.ComparePortfolio;

// Enum for the constants
public enum PortfolioMetric {
    //            percent, higherIsBetter, benchmark, riskFree
    TOTAL_RETURN      (true,  true,  false, false),
    VOLATILITY        (true,  false, false, false),
    MAX_DRAWDOWN      (true,  false, false, false),
    SHARPE_RATIO      (false, true,  false, true),
    SORTINO_RATIO     (false, true,  false, true),
    BETA              (false, false, true,  false), // ranked lowest market risk first
    JENSENS_ALPHA     (true,  true,  true,  true),
    TREYNOR_RATIO     (true,  true,  true,  true),
    INFORMATION_RATIO (false, true,  true,  false);

    private final boolean percentage;
    private final boolean higherIsBetter;
    private final boolean needsBenchmark;
    private final boolean needsRiskFree;

    PortfolioMetric(boolean percentage, boolean higherIsBetter,
                    boolean needsBenchmark, boolean needsRiskFree) {
        this.percentage = percentage;
        this.higherIsBetter = higherIsBetter;
        this.needsBenchmark = needsBenchmark;
        this.needsRiskFree = needsRiskFree;
    }

    public boolean isPercentage() { return percentage; }
    public boolean isHigherBetter() { return higherIsBetter; }
    public boolean needsBenchmark() { return needsBenchmark; }
    public boolean needsRiskFree() { return needsRiskFree; }
}
package ApplicationBusinessRules.ComparePortfolio;

import Entities.Portfolio;
import Entities.PortfolioSnapshot;
import ApplicationBusinessRules.PortfolioDataAccessInterface;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.*;

public class ComparePortfolioInteractor implements ComparePortfolioInputBoundary {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final int TRADING_DAYS_PER_YEAR = 252; // Approximately 252 trading days in a year
    private final PortfolioDataAccessInterface PortfolioDataAccessInterface;
    private final PerformanceDataGateway performanceDataGateway;
    private final ComparePortfolioOutputBoundary outputBoundary;

    // Constructor
    public ComparePortfolioInteractor(
            PortfolioDataAccessInterface PortfolioDataAccessInterface,
            PerformanceDataGateway performanceDataGateway,
            ComparePortfolioOutputBoundary outputBoundary
    ) {
        this.PortfolioDataAccessInterface = Objects.requireNonNull(
                PortfolioDataAccessInterface
        );

        this.performanceDataGateway = Objects.requireNonNull(
                performanceDataGateway
        );

        this.outputBoundary = Objects.requireNonNull(
                outputBoundary
        );
    }


    // Execute
    @Override
    public void execute(ComparePortfolioInputData inputData) {
        try {
            // Validate inputs
            if (inputData == null) {
                throw new IllegalArgumentException(
                        "Comparison input cannot be null."
                );
            }
            List<UUID> portfolioIds = getUuids(inputData);
            PortfolioMetric metric = inputData.getMetric();
            if (metric == null) {
                throw new IllegalArgumentException(
                        "A comparison metric must be selected."
                );
            }
            LocalDate startDate = inputData.getStartDate();
            LocalDate endDate = inputData.getEndDate();
            Objects.requireNonNull(startDate, "Start date cannot be null.");
            Objects.requireNonNull(endDate, "End date cannot be null.");
            if (!startDate.isBefore(endDate)) {
                throw new IllegalArgumentException(
                        "Start date must be before end date."
                );
            }

            // Retrieve portfolios
            Map<UUID, Portfolio> portfolios = new LinkedHashMap<>();

            for (UUID portfolioId : portfolioIds) {
                if (portfolioId == null) {
                    throw new IllegalArgumentException(
                            "Portfolio ID cannot be null."
                    );
                }
                Portfolio portfolio = PortfolioDataAccessInterface
                        .findById(portfolioId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Portfolio not found: " + portfolioId
                        ));

                portfolios.put(portfolioId, portfolio);
            }

            // Generate daily return series for each portfolio
            Map<UUID, Map<LocalDate, BigDecimal>> portfolioReturns =
                    new LinkedHashMap<>();

            for (Map.Entry<UUID, Portfolio> entry : portfolios.entrySet()) {
                Map<LocalDate, BigDecimal> returns =
                        calculateDailyReturns(
                                entry.getValue(),
                                startDate,
                                endDate
                        );
                portfolioReturns.put(entry.getKey(), returns);
            }

            // Portfolios must have same obs date
            Set<LocalDate> commonDates = validateAlignedReturns(
                    portfolioReturns
            );

            int observations = commonDates.size();
            if (metric != PortfolioMetric.TOTAL_RETURN
                    && metric != PortfolioMetric.MAX_DRAWDOWN
                    && observations < 2) {
                throw new IllegalArgumentException(
                        "At least two return observations are required for " + metric + "."
                );
            }

            // Benchmark and risk-free data, only if the metric needs them
            Map<LocalDate, BigDecimal> benchmarkReturns = null;
            Map<LocalDate, BigDecimal> riskFreeReturns = null;
            String benchmarkSymbol = null;

            if (metric.needsBenchmark()) {
                benchmarkSymbol = inputData.getBenchmarkSymbol();
                if (benchmarkSymbol == null || benchmarkSymbol.isBlank()) {
                    throw new IllegalArgumentException(
                            "A benchmark symbol is required for " + metric + "."
                    );
                }
                benchmarkReturns = performanceDataGateway.getBenchmarkDailyReturns(
                        benchmarkSymbol, startDate, endDate);
                validateExternalReturns(benchmarkReturns, commonDates, "benchmark");
            }
            if (metric.needsRiskFree()) {
                riskFreeReturns = performanceDataGateway.getRiskFreeDailyReturns(
                        startDate, endDate);
                validateExternalReturns(riskFreeReturns, commonDates, "risk-free");
            }

            // Calculate selected metric for each portfolio
            List<PortfolioMetricResult> results = new ArrayList<>();

            for (Map.Entry<UUID, Portfolio> entry : portfolios.entrySet()) {

                UUID portfolioId = entry.getKey();
                Portfolio portfolio = entry.getValue();
                BigDecimal metricValue;

                double[] rp = toArray(portfolioReturns.get(portfolioId), commonDates);
                double[] rm = metric.needsBenchmark()
                        ? toArray(benchmarkReturns, commonDates) : null;
                double[] rf = metric.needsRiskFree()
                        ? toArray(riskFreeReturns, commonDates) : null;

                double value = switch (metric) {
                    case TOTAL_RETURN -> totalReturn(rp);
                    case VOLATILITY -> standardDeviation(rp) * Math.sqrt(TRADING_DAYS_PER_YEAR);
                    case MAX_DRAWDOWN -> maxDrawdown(rp);
                    case SHARPE_RATIO -> sharpe(rp, rf);
                    case SORTINO_RATIO -> sortino(rp, rf);
                    case BETA -> beta(rp, rm);
                    case JENSENS_ALPHA -> jensensAlpha(rp, rm, rf);
                    case TREYNOR_RATIO -> treynor(rp, rm, rf);
                    case INFORMATION_RATIO -> informationRatio(rp, rm);
                };
                metricValue = BigDecimal.valueOf(value);

                results.add(
                        new PortfolioMetricResult(
                                portfolioId,
                                portfolio.getPortfolioName(),
                                metricValue
                        )
                );
            }

            // Best first
            Comparator<PortfolioMetricResult> order =
                    Comparator.comparing(PortfolioMetricResult::getMetricValue);
            results.sort(metric.isHigherBetter() ? order.reversed() : order);

            ComparePortfolioOutputData outputData =
                    new ComparePortfolioOutputData(
                            metric,
                            startDate,
                            endDate,
                            benchmarkSymbol,
                            observations,
                            results
                    );

            outputBoundary.prepareSuccessView(outputData);
        } catch (IllegalArgumentException | NullPointerException exception) {
            outputBoundary.prepareFailView(
                    exception.getMessage()
            );
        }
    }

    private static List<UUID> getUuids(ComparePortfolioInputData inputData) {
        List<UUID> portfolioIds = inputData.getPortfolioIds();

        // Checks
        if (portfolioIds == null || portfolioIds.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two portfolios are required."
            );
        }
        if (new HashSet<>(portfolioIds).size() != portfolioIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate portfolio IDs are not allowed."
            );
        }

        return portfolioIds;
    }


    // Portfolio return calculations
    private Map<LocalDate, BigDecimal> calculateDailyReturns(
            Portfolio portfolio,
            LocalDate startDate,
            LocalDate endDate
    ) {

        NavigableMap<LocalDate, PortfolioSnapshot> snapshots = portfolio.getDailySnapshots();

        if (!snapshots.containsKey(startDate) || !snapshots.containsKey(endDate)) {
            throw new IllegalArgumentException(
                    "Portfolio " + portfolio.getPortfolioName()
                            + " is missing a snapshot at the requested start or end date."
            );
        }

        BigDecimal previousValue = snapshots.get(startDate).getPortfolioValue();

        if (previousValue.compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException("Portfolio starting value must be positive.");
        }

        Map<LocalDate, BigDecimal> dailyReturns = new TreeMap<>();

        for (Map.Entry<LocalDate, PortfolioSnapshot> entry :
                snapshots.subMap(
                        startDate, false,
                        endDate, true
                ).entrySet()) {

            PortfolioSnapshot currentSnapshot = entry.getValue();
            BigDecimal endingValue = currentSnapshot.getPortfolioValue();
            BigDecimal externalCashFlow = currentSnapshot.getNetExternalCashFlow();

            // Remove external contributions from ending
            BigDecimal adjustedEndingValue = endingValue.subtract(externalCashFlow);

            // Return = (Adjusted ending value / Beginning value) - 1.
            BigDecimal dailyReturn = adjustedEndingValue.divide(
                    previousValue,
                    MathContext.DECIMAL128
            ).subtract(ONE);

            dailyReturns.put(entry.getKey(), dailyReturn);
            previousValue = endingValue;
        }

        return dailyReturns;
    }


    // Ensure return dates are aligned
    private Set<LocalDate> validateAlignedReturns(
            Map<UUID, Map<LocalDate, BigDecimal>> portfolioReturns
    ) {
        Set<LocalDate> commonDates = null;
        for (Map<LocalDate, BigDecimal> returns : portfolioReturns.values()) {
            if (commonDates == null) {
                commonDates = new TreeSet<>(returns.keySet());
            } else if (!commonDates.equals(returns.keySet())) {
                throw new IllegalArgumentException("Portfolios must have matching snapshot dates "
                        + "for a fair comparison."
                );
            }
        }
        if (commonDates == null || commonDates.isEmpty()) {
            throw new IllegalArgumentException("No historical return data is available.");
        }
        return commonDates;
    }


    // Validate benchmark or risk-free returns
    private void validateExternalReturns(
            Map<LocalDate, BigDecimal> returns,
            Set<LocalDate> dates,
            String label
    ) {
        Objects.requireNonNull(returns, "The " + label + " returns are unavailable.");
        for (LocalDate date : dates) {
            if (returns.get(date) == null) {
                throw new IllegalArgumentException("Missing " + label + " return for " + date);
            }
        }
    }


    // Metrics (inputs are daily returns)
    private double totalReturn(double[] r) {
        double growth = 1.0;
        for (double x : r) {
            growth *= 1.0 + x;
        }
        return growth - 1.0;
    }

    // Largest peak-to-trough fall, as a positive fraction
    private double maxDrawdown(double[] r) {
        double value = 1.0;
        double peak = 1.0;
        double worst = 0.0;
        for (double x : r) {
            value *= 1.0 + x;
            peak = Math.max(peak, value);
            worst = Math.max(worst, (peak - value) / peak);
        }
        return worst;
    }

    private double sharpe(double[] rp, double[] rf) {
        double[] excess = subtract(rp, rf);
        return ratio(mean(excess), standardDeviation(excess))
                * Math.sqrt(TRADING_DAYS_PER_YEAR);
    }

    // Like Sharpe, but only penalizes returns below the risk-free rate
    private double sortino(double[] rp, double[] rf) {
        double[] excess = subtract(rp, rf);
        double sum = 0.0;
        for (double x : excess) {
            double shortfall = Math.min(x, 0.0);
            sum += shortfall * shortfall;
        }
        return ratio(mean(excess), Math.sqrt(sum / excess.length))
                * Math.sqrt(TRADING_DAYS_PER_YEAR);
    }

    private double beta(double[] rp, double[] rm) {
        return ratio(covariance(rp, rm), covariance(rm, rm));
    }

    private double jensensAlpha(double[] rp, double[] rm, double[] rf) {
        double dailyAlpha = mean(rp)
                - (mean(rf) + beta(rp, rm) * (mean(rm) - mean(rf)));
        return dailyAlpha * TRADING_DAYS_PER_YEAR;
    }

    private double treynor(double[] rp, double[] rm, double[] rf) {
        return ratio(mean(subtract(rp, rf)), beta(rp, rm)) * TRADING_DAYS_PER_YEAR;
    }

    private double informationRatio(double[] rp, double[] rm) {
        double[] active = subtract(rp, rm);
        return ratio(mean(active), standardDeviation(active))
                * Math.sqrt(TRADING_DAYS_PER_YEAR);
    }


    // Helpers
    private double[] toArray(Map<LocalDate, BigDecimal> series, Set<LocalDate> dates) {
        return dates.stream().mapToDouble(d -> series.get(d).doubleValue()).toArray();
    }

    private double[] subtract(double[] a, double[] b) {
        double[] result = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] - b[i];
        }
        return result;
    }

    private double mean(double[] values) {
        return Arrays.stream(values).average().orElse(0.0);
    }

    // Sample covariance
    private double covariance(double[] a, double[] b) {
        double meanA = mean(a);
        double meanB = mean(b);
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            sum += (a[i] - meanA) * (b[i] - meanB);
        }
        return sum / (a.length - 1);
    }

    private double standardDeviation(double[] values) {
        return Math.sqrt(covariance(values, values));
    }

    // Tolerance catches floating-point noise in a "zero" denominator
    private double ratio(double numerator, double denominator) {
        if (Math.abs(denominator) < 1e-12) {
            throw new IllegalArgumentException(
                    "Metric is undefined for this data (zero denominator)."
            );
        }
        return numerator / denominator;
    }
}
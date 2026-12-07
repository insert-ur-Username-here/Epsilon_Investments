package ApplicationBusinessRules.CheckPortfolioStatsByTime;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import Entities.CashTransaction;
import Entities.Portfolio;
import Entities.PortfolioSnapshot;
import Entities.Transaction;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class CheckPortfolioStatsByTimeInteractor implements CheckPortfolioStatsByTimeInputBoundary {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private final PortfolioDataAccessInterface portfolioDataAccess;
    private final CheckPortfolioStatsByTimeOutputBoundary outputBoundary;

    public CheckPortfolioStatsByTimeInteractor(
            PortfolioDataAccessInterface portfolioDataAccess,
            CheckPortfolioStatsByTimeOutputBoundary outputBoundary
    ) {
        this.portfolioDataAccess = Objects.requireNonNull(portfolioDataAccess);
        this.outputBoundary = Objects.requireNonNull(outputBoundary);
    }

    @Override
    public void execute(CheckPortfolioStatsByTimeInputData inputData) {
        try {
            if (inputData == null) {
                throw new IllegalArgumentException("Stats input cannot be null.");
            }
            UUID portfolioId = Objects.requireNonNull(
                    inputData.getPortfolioId(), "Portfolio ID cannot be null.");
            StatsTimeRange range = Objects.requireNonNull(
                    inputData.getRange(), "A time range must be selected.");

            Portfolio portfolio = portfolioDataAccess.findById(portfolioId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Portfolio not found: " + portfolioId));

            NavigableMap<LocalDate, PortfolioSnapshot> all =
                    portfolio.getDailySnapshots();

            List<LocalDate> dates = new ArrayList<>();
            List<BigDecimal> values = new ArrayList<>();

            BigDecimal profitLoss = BigDecimal.ZERO;
            BigDecimal startValue = BigDecimal.ZERO;
            BigDecimal endValue = BigDecimal.ZERO;
            BigDecimal percentReturn = BigDecimal.ZERO;

            LocalDate startDate = null;
            LocalDate endDate = null;

            if (!all.isEmpty()) {

                endDate = all.lastKey();
                LocalDate target = range.startFor(endDate);

                startDate = all.floorKey(target);

                if (startDate == null) {
                    startDate = all.firstKey();
                }

                PortfolioSnapshot previous = null;

                for (Map.Entry<LocalDate, PortfolioSnapshot> entry
                        : all.subMap(startDate, true, endDate, true).entrySet()) {

                    PortfolioSnapshot snapshot = entry.getValue();

                    dates.add(entry.getKey());
                    values.add(snapshot.getPortfolioValue());

                    if (previous != null) {
                        profitLoss = profitLoss.add(
                                snapshot.getDailyProfitLoss(previous)
                        );
                    }

                    previous = snapshot;
                }

                startValue = values.get(0);
                endValue = values.get(values.size() - 1);

                percentReturn = startValue.signum() > 0
                        ? profitLoss.divide(startValue, MathContext.DECIMAL128)
                          .multiply(HUNDRED)
                        : BigDecimal.ZERO;
            }

            outputBoundary.prepareSuccessView(
                    new CheckPortfolioStatsByTimeOutputData(
                            portfolio.getPortfolioName(),
                            range,
                            startDate,
                            endDate,
                            startValue,
                            endValue,
                            profitLoss,
                            percentReturn,
                            dates,
                            values,
                            portfolio.getCashBalance(),
                            buildHistory(portfolio)
                    )
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            outputBoundary.prepareFailView(e.getMessage());
        }
    }
    private List<HistoryEntry> buildHistory(Portfolio portfolio) {
        List<HistoryEntry> entries = new ArrayList<>();

        for (Transaction transaction : portfolio.getTransactions()) {
            entries.add(new HistoryEntry(
                    transaction.getExecutedAt().toString(),
                    transaction.getBuyOrSell() + " "
                            + transaction.getFilledQuantity() + " "
                            + transaction.getCompany(),
                    transaction.getCashFlow().toString()
            ));
        }

        for (CashTransaction transaction : portfolio.getCashTransactions()) {
            entries.add(new HistoryEntry(
                    transaction.getExecutedAt().toString(),
                    transaction.getType().toString(),
                    transaction.getAmount().toString()
            ));
        }

        entries.sort(Comparator.comparing(
                entry -> LocalDateTime.parse(entry.getDate())
        ));

        return entries;
    }
}
package ApplicationBusinessRules.CheckPortfolioStatsByTime;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CheckPortfolioStatsByTimeOutputData {

    private final String portfolioName;
    private final StatsTimeRange range;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal startValue;
    private final BigDecimal endValue;
    private final BigDecimal profitLoss;
    private final BigDecimal percentReturn;
    private final List<LocalDate> dates;
    private final List<BigDecimal> values;
    private final BigDecimal cashBalance;
    private final List<HistoryEntry> transactions;

    public CheckPortfolioStatsByTimeOutputData(
            String portfolioName,
            StatsTimeRange range,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal startValue,
            BigDecimal endValue,
            BigDecimal profitLoss,
            BigDecimal percentReturn,
            List<LocalDate> dates,
            List<BigDecimal> values,
            BigDecimal cashBalance,
            List<HistoryEntry> transactions
    ) {
        this.portfolioName = portfolioName;
        this.range = range;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startValue = startValue;
        this.endValue = endValue;
        this.profitLoss = profitLoss;
        this.percentReturn = percentReturn;
        this.dates = List.copyOf(dates);
        this.values = List.copyOf(values);
        this.cashBalance = cashBalance;
        this.transactions = List.copyOf(transactions);
    }

    public String getPortfolioName() {
        return portfolioName;
    }

    public StatsTimeRange getRange() {
        return range;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getStartValue() {
        return startValue;
    }

    public BigDecimal getEndValue() {
        return endValue;
    }

    public BigDecimal getProfitLoss() {
        return profitLoss;
    }

    public BigDecimal getPercentReturn() {
        return percentReturn;
    }

    public List<LocalDate> getDates() {
        return dates;
    }

    public List<BigDecimal> getValues() {
        return values;
    }

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public List<HistoryEntry> getTransactions() {
        return transactions;
    }
}
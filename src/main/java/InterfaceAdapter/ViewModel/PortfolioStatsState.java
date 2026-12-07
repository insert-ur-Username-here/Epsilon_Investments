package InterfaceAdapter.ViewModel;

import ApplicationBusinessRules.CheckPortfolioStatsByTime.HistoryEntry;
import Entities.CashTransaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PortfolioStatsState {

    private String portfolioName = "";
    private String rangeLabel = "";        // "1D", "1W", ...
    private String dateRangeText = "";     // "2026-01-01 to 2026-12-04"
    private String startValueText = "";
    private String endValueText = "";
    private String profitLossText = "";
    private String percentReturnText = "";
    private int changeSign = 0;            // +1 / 0 / -1, for coloring
    private List<LocalDate> dates = new ArrayList<>();
    private List<Double> values = new ArrayList<>();   // same length as dates
    private String errorMessage = "";
    private String cashBalanceText = "$0.00";
    private List<HistoryEntry> transactions = new ArrayList<>();
    private List<CashTransaction> cashTransactions = new ArrayList<>();

    public String getPortfolioName() {
        return portfolioName;
    }

    public void setPortfolioName(String v) {
        this.portfolioName = v;
    }

    public String getRangeLabel() {
        return rangeLabel;
    }

    public void setRangeLabel(String v) {
        this.rangeLabel = v;
    }

    public String getDateRangeText() {
        return dateRangeText;
    }

    public void setDateRangeText(String v) {
        this.dateRangeText = v;
    }

    public String getStartValueText() {
        return startValueText;
    }

    public void setStartValueText(String v) {
        this.startValueText = v;
    }

    public String getEndValueText() {
        return endValueText;
    }

    public void setEndValueText(String v) {
        this.endValueText = v;
    }

    public String getProfitLossText() {
        return profitLossText;
    }

    public void setProfitLossText(String v) {
        this.profitLossText = v;
    }

    public String getPercentReturnText() {
        return percentReturnText;
    }

    public void setPercentReturnText(String v) {
        this.percentReturnText = v;
    }

    public int getChangeSign() {
        return changeSign;
    }

    public void setChangeSign(int v) {
        this.changeSign = v;
    }

    public List<LocalDate> getDates() {
        return dates;
    }

    public void setDates(List<LocalDate> v) {
        this.dates = v;
    }

    public List<Double> getValues() {
        return values;
    }

    public void setValues(List<Double> v) {
        this.values = v;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String v) {
        this.errorMessage = v;
    }

    public String getCashBalanceText() {
        return cashBalanceText;
    }

    public void setCashBalanceText(String cashBalanceText) {
        this.cashBalanceText = cashBalanceText;
    }

    public List<HistoryEntry> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<HistoryEntry> transactions) {
        this.transactions = new ArrayList<>(transactions);
    }

    public List<CashTransaction> getCashTransactions() {
        return cashTransactions;
    }

    public void setCashTransactions(List<CashTransaction> cashTransactions) {
        this.cashTransactions = new ArrayList<>(cashTransactions);
    }
}
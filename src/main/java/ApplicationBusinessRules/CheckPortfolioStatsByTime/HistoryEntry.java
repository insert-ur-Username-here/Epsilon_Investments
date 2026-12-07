package ApplicationBusinessRules.CheckPortfolioStatsByTime;

public class HistoryEntry {

    private final String date;
    private final String description;
    private final String amount;

    public HistoryEntry(String date, String description, String amount) {
        this.date = date;
        this.description = description;
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public String getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return date + " | " + description + " | " + amount;
    }
}
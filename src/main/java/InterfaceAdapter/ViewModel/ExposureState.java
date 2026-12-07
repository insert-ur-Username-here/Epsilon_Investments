package InterfaceAdapter.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class ExposureState {

    private String portfolioName = "";
    private String totalValueText = "";
    private String cashText = "";
    private String cashPercentText = "";
    private List<ExposureRowView> rows = new ArrayList<>(); // alphabetical
    private String errorMessage = "";

    public String getPortfolioName() {
        return portfolioName;
    }

    public void setPortfolioName(String v) {
        this.portfolioName = v;
    }

    public String getTotalValueText() {
        return totalValueText;
    }

    public void setTotalValueText(String v) {
        this.totalValueText = v;
    }

    public String getCashText() {
        return cashText;
    }

    public void setCashText(String v) {
        this.cashText = v;
    }

    public String getCashPercentText() {
        return cashPercentText;
    }

    public void setCashPercentText(String v) {
        this.cashPercentText = v;
    }

    public List<ExposureRowView> getRows() {
        return rows;
    }

    public void setRows(List<ExposureRowView> v) {
        this.rows = v;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String v) {
        this.errorMessage = v;
    }

    /**
     * One table row, already formatted for display.
     */
    public static class ExposureRowView {
        private final String symbol;
        private final String side;
        private final String quantity;
        private final String price;
        private final String marketValue;
        private final String percent;

        public ExposureRowView(String symbol, String side, String quantity,
                               String price, String marketValue, String percent) {
            this.symbol = symbol;
            this.side = side;
            this.quantity = quantity;
            this.price = price;
            this.marketValue = marketValue;
            this.percent = percent;
        }

        public String getSymbol() {
            return symbol;
        }

        public String getSide() {
            return side;
        }

        public String getQuantity() {
            return quantity;
        }

        public String getPrice() {
            return price;
        }

        public String getMarketValue() {
            return marketValue;
        }

        public String getPercent() {
            return percent;
        }
    }
}
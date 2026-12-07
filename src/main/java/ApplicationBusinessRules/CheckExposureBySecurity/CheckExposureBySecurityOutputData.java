package ApplicationBusinessRules.CheckExposureBySecurity;

import Entities.PositionSide;

import java.math.BigDecimal;
import java.util.List;

public class CheckExposureBySecurityOutputData {

    private final String portfolioName;
    private final BigDecimal totalValue;
    private final BigDecimal cashBalance;
    private final BigDecimal cashPercent;
    private final List<ExposureRow> rows;

    public CheckExposureBySecurityOutputData(
            String portfolioName,
            BigDecimal totalValue,
            BigDecimal cashBalance,
            BigDecimal cashPercent,
            List<ExposureRow> rows
    ) {
        this.portfolioName = portfolioName;
        this.totalValue = totalValue;
        this.cashBalance = cashBalance;
        this.cashPercent = cashPercent;
        this.rows = List.copyOf(rows);
    }

    public String getPortfolioName() {
        return portfolioName;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public BigDecimal getCashPercent() {
        return cashPercent;
    }

    public List<ExposureRow> getRows() {
        return rows;
    }

    /**
     * One security's share of the portfolio. Market value is negative for shorts.
     */
    public static final class ExposureRow {
        private final String symbol;
        private final PositionSide side;
        private final int quantity;
        private final BigDecimal price;
        private final BigDecimal marketValue;
        private final BigDecimal percentOfPortfolio;

        public ExposureRow(String symbol, PositionSide side, int quantity,
                           BigDecimal price, BigDecimal marketValue,
                           BigDecimal percentOfPortfolio) {
            this.symbol = symbol;
            this.side = side;
            this.quantity = quantity;
            this.price = price;
            this.marketValue = marketValue;
            this.percentOfPortfolio = percentOfPortfolio;
        }

        public String getSymbol() {
            return symbol;
        }

        public PositionSide getSide() {
            return side;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public BigDecimal getMarketValue() {
            return marketValue;
        }

        public BigDecimal getPercentOfPortfolio() {
            return percentOfPortfolio;
        }
    }
}
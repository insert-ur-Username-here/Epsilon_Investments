package ApplicationBusinessRules.InputData;

import java.math.BigDecimal;

public class MarketOrderInputData {

    private final BigDecimal price;
    private final String company;
    private final String buyOrSell;
    private final int quantity;

    public MarketOrderInputData(String company, String buyOrSell, int quantity, BigDecimal price) {
        this.company = company;
        this.buyOrSell = buyOrSell;
        this.quantity = quantity;
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCompany() {
        return this.company;
    }

    public String getBuyOrSell() {
        return this.buyOrSell;
    }

    public int getQuantity() {
        return this.quantity;
    }
}

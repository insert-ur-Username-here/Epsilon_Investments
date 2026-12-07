package InterfaceAdapter.Controller;

import ApplicationBusinessRules.InputBoundary.MarketOrderInputBoundary;
import ApplicationBusinessRules.InputData.MarketOrderInputData;

import java.math.BigDecimal;

public class MarketOrderController {

    private final MarketOrderInputBoundary useCase;

    public MarketOrderController(MarketOrderInputBoundary useCase) {
        this.useCase = useCase;
    }

    public void onMarketOrderClick(String company, String buyOrSell, int quantity) {
        onMarketOrderClick(company, buyOrSell, quantity, null);
    }

    public void onMarketOrderClick(String company, String buyOrSell, int quantity, BigDecimal price) {
        MarketOrderInputData inputData = new MarketOrderInputData(company, buyOrSell.toUpperCase(), quantity, price);
        useCase.execute(inputData);
    }
}

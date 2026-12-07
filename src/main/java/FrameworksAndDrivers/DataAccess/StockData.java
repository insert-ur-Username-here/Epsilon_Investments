package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.DataAccessInterface.StockDataAccessInterface;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;

import java.math.BigDecimal;

public class StockData implements StockDataAccessInterface {
    private final MarketDataGateway marketData;

    public StockData(MarketDataGateway marketData) {
        this.marketData = marketData;
    }

    @Override
    public BigDecimal getStockPrice(String company) {
        if (marketData instanceof FakeMarketDataGateway) {
            throw new MarketDataException("Set FINNHUB_API_KEY and restart Epsilon Investments to price orders.");
        }
        return BigDecimal.valueOf(marketData.getQuote(company).getPrice());
    }
}

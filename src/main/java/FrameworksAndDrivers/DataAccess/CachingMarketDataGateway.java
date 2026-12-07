package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import Entities.CandleSeries;
import Entities.Quote;
import Entities.TimeFrame;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/* Class Overview:
Wraps another MarketDataGateway and remembers each symbol's quote for a short time, so the chart,
the exposure view and the order timer don't each spend the shared request budget on the same price.
Candles pass straight through, since every request asks for a different time range. Thread-safe.
 */

public class CachingMarketDataGateway implements MarketDataGateway {

    private static final class Cached {
        final Quote quote;
        final long fetchedAtMillis;

        Cached(Quote quote, long fetchedAtMillis) {
            this.quote = quote;
            this.fetchedAtMillis = fetchedAtMillis;
        }
    }

    private final MarketDataGateway delegate;
    private final long ttlMillis;
    private final Map<String, Cached> quotes = new HashMap<>();

    public CachingMarketDataGateway(MarketDataGateway delegate, long ttlMillis) {
        this.delegate = Objects.requireNonNull(delegate);
        if (ttlMillis < 0) {
            throw new IllegalArgumentException("ttlMillis cannot be negative");
        }
        this.ttlMillis = ttlMillis;
    }

    @Override
    public CandleSeries getCandles(String symbol, TimeFrame timeFrame, long from, long to) {
        return delegate.getCandles(symbol, timeFrame, from, to);
    }

    @Override
    public Quote getQuote(String symbol) {
        String key = symbol == null ? "" : symbol.trim().toUpperCase();
        synchronized (this) {
            Cached cached = quotes.get(key);
            if (cached != null && System.currentTimeMillis() - cached.fetchedAtMillis <= ttlMillis) {
                return cached.quote;
            }
        }
        Quote fresh = delegate.getQuote(symbol);
        synchronized (this) {
            quotes.put(key, new Cached(fresh, System.currentTimeMillis()));
        }
        return fresh;
    }
}
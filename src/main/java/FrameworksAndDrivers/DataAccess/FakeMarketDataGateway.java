package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;
import Entities.Candle;
import Entities.CandleSeries;
import Entities.Quote;
import Entities.TimeFrame;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern; // I was told by AI to use this... maybe I shouldn't

/* Class Overview:
Fake market data for development and tests (no API use). Counters and "last request" fields let tests check
how the gateway was used. Special symbols: any non-ticker (e.g. "123") is unknown, EMPTY has no candles.
 */

public class FakeMarketDataGateway implements MarketDataGateway {

    public static final String NO_DATA_SYMBOL = "EMPTY";

    private static final Pattern VALID_SYMBOL = Pattern.compile("[A-Z]{1,5}([.-][A-Z])?");
    private static final int MAX_CANDLES = 20_000;
    private static final long DAY = 86_400L;

    // Counters are atomic because loads run on a worker thread while tests read them elsewhere
    private final AtomicInteger getCandlesCalls = new AtomicInteger();
    private final AtomicInteger getQuoteCalls = new AtomicInteger();
    private volatile String lastSymbol;
    private volatile long lastFrom;
    private volatile long lastTo;
    private volatile MarketDataException failure;

    /**
     * The symbol's typical price level. Public so fake positions can sit near it.
     */
    public static double basePrice(String symbol) {
        return 20 + Math.floorMod(symbol.trim().toUpperCase().hashCode(), 480);
    }

    private static String normalize(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            throw new MarketDataException("Symbol is required.");
        }
        String s = symbol.trim().toUpperCase();
        if (!VALID_SYMBOL.matcher(s).matches()) {
            throw new MarketDataException("Unknown symbol: " + s + ".");
        }
        return s;
    }

    // ---------- hooks for tests ----------

    /**
     * One candle. Its close is the price at the next candle's open, so the chart is continuous.
     */
    private static Candle candleAt(String symbol, long start, long step, long to) {
        double wick = basePrice(symbol) * 0.003;
        double open = round2(priceAt(symbol, start));
        double close = round2(priceAt(symbol, Math.min(start + step, to)));   // the forming candle ends "now"
        double high = round2(Math.max(open, close) + wick * noise(symbol, start, 1));
        double low = round2(Math.min(open, close) - wick * noise(symbol, start, 2));
        long volume = (long) ((20_000 + 80_000 * noise(symbol, start, 3)) * Math.sqrt(step / 60.0));
        return new Candle(start, open, high, low, close, volume);
    }

    /**
     * A slow wave, a faster wave and a little jitter around the symbol's base price. Always positive.
     */
    private static double priceAt(String symbol, long t) {
        double phase = Math.floorMod(symbol.hashCode() >> 3, 100) / 100.0 * 2 * Math.PI;
        double slow = 0.08 * Math.sin(2 * Math.PI * t / (30 * DAY));
        double fast = 0.03 * Math.sin(2 * Math.PI * t / (3 * DAY) + phase);
        double jitter = 0.004 * (noise(symbol, t, 0) - 0.5);
        return basePrice(symbol) * (1 + slow + fast + jitter);
    }

    /**
     * Deterministic pseudo-random number in [0, 1) from (symbol, time, salt).
     */
    private static double noise(String symbol, long t, int salt) {
        long h = symbol.hashCode() * 0x9E3779B97F4A7C15L + t * 0xBF58476D1CE4E5B9L + salt * 0x94D049BB133111EBL;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return (h >>> 11) * (1.0 / (1L << 53));
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public CandleSeries getCandles(String symbol, TimeFrame timeFrame, long from, long to) {
        getCandlesCalls.incrementAndGet();
        String s = normalize(symbol);
        lastSymbol = s;
        lastFrom = from;
        lastTo = to;
        failIfRequested();

        if (timeFrame == null) {
            throw new MarketDataException("Timeframe is required.");
        }
        if (from > to) {
            throw new MarketDataException("Invalid time range.");
        }
        if (NO_DATA_SYMBOL.equals(s)) {
            return new CandleSeries(s, timeFrame, List.of());
        }

        long step = timeFrame.getSeconds();
        long last = Math.floorDiv(to, step) * step;              // start of the candle containing `to`
        long first = Math.floorDiv(from + step - 1, step) * step; // first candle start at or after `from`
        if (last < first) {
            return new CandleSeries(s, timeFrame, List.of());
        }
        if ((last - first) / step + 1 > MAX_CANDLES) {
            first = last - (MAX_CANDLES - 1) * step;             // keep the most recent ones
        }

        List<Candle> candles = new ArrayList<>();
        for (long t = first; t <= last; t += step) {
            candles.add(candleAt(s, t, step, to));
        }
        return new CandleSeries(s, timeFrame, candles);
    }

    @Override
    public Quote getQuote(String symbol) {
        getQuoteCalls.incrementAndGet();
        String s = normalize(symbol);
        lastSymbol = s;
        failIfRequested();

        long now = System.currentTimeMillis() / 1000;
        long midnight = Math.floorDiv(now, DAY) * DAY;

        double price = round2(priceAt(s, now));
        double previousClose = round2(priceAt(s, now - DAY));
        double open = round2(priceAt(s, midnight));
        double high = Math.max(price, open);
        double low = Math.min(price, open);
        for (long t = midnight; t < now; t += 1800) {            // today's range, sampled every 30 minutes
            double p = round2(priceAt(s, t));
            high = Math.max(high, p);
            low = Math.min(low, p);
        }
        return new Quote(s, price, previousClose, open, high, low, now);
    }

    public int getCandlesCalls() {
        return getCandlesCalls.get();
    }

    public int getQuoteCalls() {
        return getQuoteCalls.get();
    }

    public String getLastSymbol() {
        return lastSymbol;
    }

    // ---------- price model ----------

    public long getLastFrom() {
        return lastFrom;
    }

    public long getLastTo() {
        return lastTo;
    }

    /**
     * Every later call throws this, until clearFailure(). Simulates an outage or a rate limit.
     */
    public void failWith(MarketDataException exception) {
        this.failure = exception;
    }

    public void clearFailure() {
        this.failure = null;
    }

    public void resetCounters() {
        getCandlesCalls.set(0);
        getQuoteCalls.set(0);
    }

    private void failIfRequested() {
        MarketDataException f = failure;
        if (f != null) {
            throw f;
        }
    }
}


package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;
import Entities.Candle;
import Entities.CandleSeries;
import Entities.Quote;
import Entities.TimeFrame;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LocalMarketDataGateway implements MarketDataGateway {

    private final MarketDataGateway quoteProvider;
    private final LocalMarketHistory history;
    private final MarketDataCollector collector;

    public LocalMarketDataGateway(
            MarketDataGateway quoteProvider,
            LocalMarketHistory history,
            MarketDataCollector collector
    ) {
        this.quoteProvider = quoteProvider;
        this.history = history;
        this.collector = collector;
    }

    @Override
    public Quote getQuote(String symbol) {
        Quote quote = quoteProvider.getQuote(symbol);
        collector.register(quote);
        return quote;
    }

    @Override
    public CandleSeries getCandles(
            String symbol,
            TimeFrame timeFrame,
            long from,
            long to
    ) {
        if (symbol == null || symbol.isBlank()) {
            throw new MarketDataException("Symbol is required.");
        }

        if (timeFrame == null) {
            throw new MarketDataException("Timeframe is required.");
        }

        if (from >= to) {
            throw new MarketDataException("Invalid time range.");
        }

        String normalized = symbol.trim().toUpperCase();

        // Register the symbol even if the chart requests candles first.
        collector.register(normalized);

        List<LocalMarketHistory.PriceObservation> observations =
                history.getObservations(normalized, from, to);
        if (observations.isEmpty()) {
            observations = history.getLatest(normalized).map(List::of).orElse(List.of());
        }

        return aggregate(
                normalized,
                timeFrame,
                observations
        );
    }

    private CandleSeries aggregate(
            String symbol,
            TimeFrame timeFrame,
            List<LocalMarketHistory.PriceObservation> observations
    ) {
        TreeMap<Long, CandleBuilder> grouped = new TreeMap<>();

        for (LocalMarketHistory.PriceObservation observation : observations) {

            long bucket = getBucketTimestamp(
                    observation.getTimestamp(),
                    timeFrame
            );

            grouped.computeIfAbsent(
                    bucket,
                    CandleBuilder::new
            ).add(observation.getPrice());
        }

        List<Candle> candles = new ArrayList<>();

        for (CandleBuilder builder : grouped.values()) {
            candles.add(builder.build());
        }

        return new CandleSeries(symbol, timeFrame, candles);
    }

    private long getBucketTimestamp(
            long timestamp,
            TimeFrame timeFrame
    ) {
        Instant instant = Instant.ofEpochSecond(timestamp);

        switch (timeFrame) {

            case ONE_MINUTE:
            case FIVE_MINUTES:
            case FIFTEEN_MINUTES:
            case ONE_HOUR: {
                long interval = timeFrame.getSeconds();

                return Math.floorDiv(timestamp, interval) * interval;
            }

            case ONE_DAY: {
                LocalDate date = instant
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate();

                return date.atStartOfDay(ZoneOffset.UTC)
                        .toEpochSecond();
            }

            case ONE_WEEK: {
                LocalDate date = instant
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate();

                LocalDate monday = date.with(
                        TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
                );

                return monday.atStartOfDay(ZoneOffset.UTC)
                        .toEpochSecond();
            }

            case ONE_MONTH: {
                YearMonth month = YearMonth.from(
                        instant.atZone(ZoneOffset.UTC)
                );

                return month.atDay(1)
                        .atStartOfDay(ZoneOffset.UTC)
                        .toEpochSecond();
            }

            default:
                throw new MarketDataException(
                        "Unsupported timeframe: " + timeFrame
                );
        }
    }

    private static class CandleBuilder {

        private final long timestamp;

        private double open;
        private double high;
        private double low;
        private double close;

        private boolean initialized;

        CandleBuilder(long timestamp) {
            this.timestamp = timestamp;
        }

        void add(double price) {
            if (!initialized) {
                open = price;
                high = price;
                low = price;
                close = price;
                initialized = true;
                return;
            }

            high = Math.max(high, price);
            low = Math.min(low, price);
            close = price;
        }

        Candle build() {
            return new Candle(
                    timestamp,
                    open,
                    high,
                    low,
                    close,
                    0L
            );
        }
    }
}

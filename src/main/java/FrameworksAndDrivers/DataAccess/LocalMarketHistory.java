
package FrameworksAndDrivers.DataAccess;

import Entities.Quote;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LocalMarketHistory {

    private final Map<String, TreeMap<Long, Double>> history =
            new java.util.HashMap<>();

    public synchronized void record(Quote quote) {
        if (quote == null) {
            return;
        }

        String symbol = normalize(quote.getSymbol());

        history.computeIfAbsent(
                symbol,
                key -> new TreeMap<>()
        ).put(
                quote.getTimestamp(),
                quote.getPrice()
        );
    }

    public synchronized List<PriceObservation> getObservations(
            String symbol,
            long from,
            long to
    ) {
        String s = normalize(symbol);

        TreeMap<Long, Double> prices = history.get(s);

        if (prices == null) {
            return List.of();
        }

        List<PriceObservation> result = new ArrayList<>();

        for (Map.Entry<Long, Double> entry :
                prices.subMap(from, true, to, true).entrySet()) {

            result.add(new PriceObservation(
                    entry.getKey(),
                    entry.getValue()
            ));
        }

        return result;
    }

    public synchronized int getObservationCount(String symbol) {
        TreeMap<Long, Double> prices =
                history.get(normalize(symbol));

        return prices == null ? 0 : prices.size();
    }

    public synchronized java.util.Optional<PriceObservation> getLatest(String symbol) {
        TreeMap<Long, Double> prices = history.get(normalize(symbol));
        if (prices == null || prices.isEmpty()) return java.util.Optional.empty();
        Map.Entry<Long, Double> e = prices.lastEntry();
        return java.util.Optional.of(new PriceObservation(e.getKey(), e.getValue()));
    }

    public synchronized List<String> getTrackedSymbols() {
        return new ArrayList<>(history.keySet());
    }

    private static String normalize(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required.");
        }

        return symbol.trim().toUpperCase();
    }

    public static final class PriceObservation {

        private final long timestamp;
        private final double price;

        public PriceObservation(long timestamp, double price) {
            this.timestamp = timestamp;
            this.price = price;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public double getPrice() {
            return price;
        }
    }
}

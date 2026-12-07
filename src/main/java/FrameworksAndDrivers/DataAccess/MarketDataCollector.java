
package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;
import Entities.Quote;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MarketDataCollector implements AutoCloseable {

    private final MarketDataGateway quoteProvider;
    private final LocalMarketHistory history;

    private final Set<String> trackedSymbols =
            ConcurrentHashMap.newKeySet();

    private final ScheduledExecutorService executor;

    private final long pollingIntervalSeconds;

    public MarketDataCollector(
            MarketDataGateway quoteProvider,
            LocalMarketHistory history,
            long pollingIntervalSeconds
    ) {
        if (pollingIntervalSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Polling interval must be positive."
            );
        }

        this.quoteProvider = quoteProvider;
        this.history = history;
        this.pollingIntervalSeconds = pollingIntervalSeconds;

        this.executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "MarketDataCollector");
            thread.setDaemon(true);
            return thread;
        });

        executor.scheduleAtFixedRate(
                this::pollAllSymbols,
                pollingIntervalSeconds,
                pollingIntervalSeconds,
                TimeUnit.SECONDS
        );
    }

    public void register(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return;
        }

        String normalized = symbol.trim().toUpperCase();

        if (trackedSymbols.add(normalized)) {
            // Get the first observation immediately.
            executor.execute(() -> pollSymbol(normalized));
        }
    }

    public void register(Quote initialQuote) {
        if (initialQuote == null) {
            return;
        }

        String symbol = initialQuote.getSymbol()
                .trim()
                .toUpperCase();

        history.record(initialQuote);

        // Register without making another immediate API request.
        trackedSymbols.add(symbol);
    }

    private void pollAllSymbols() {
        for (String symbol : trackedSymbols) {
            pollSymbol(symbol);
        }
    }

    private void pollSymbol(String symbol) {
        try {
            Quote quote = quoteProvider.getQuote(symbol);

            history.record(quote);

        } catch (MarketDataException e) {
            // A failed poll should not terminate future scheduled polling.
            System.err.println(
                    "Could not collect market data for "
                            + symbol + ": " + e.getMessage()
            );
        } catch (RuntimeException e) {
            System.err.println(
                    "Unexpected market-data collection error for "
                            + symbol
            );
        }
    }

    public long getPollingIntervalSeconds() {
        return pollingIntervalSeconds;
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}

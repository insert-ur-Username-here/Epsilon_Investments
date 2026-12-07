package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.PositionGateway;
import Entities.Position;
import Entities.PositionSide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/* Class Overview:
Fake positions for development and tests. Holds whatever you add; returns an empty list when
a symbol has none. The call counter and failWith(...) let tests check how it was used.
 */

public class FakePositionGateway implements PositionGateway {

    private final Map<String, List<Position>> bySymbol = new HashMap<>();
    private final AtomicInteger getPositionsCalls = new AtomicInteger();
    private volatile RuntimeException failure;

    public FakePositionGateway() {
    }

    public FakePositionGateway(Position... positions) {
        for (Position p : positions) {
            add(p);
        }
    }

    /**
     * A long in AAPL and a short in TSLA, priced near FakeMarketDataGateway's price levels.
     */
    public static FakePositionGateway sample() {
        return new FakePositionGateway(
                new Position("AAPL", PositionSide.LONG, 10,
                        round2(FakeMarketDataGateway.basePrice("AAPL") * 0.97)),
                new Position("TSLA", PositionSide.SHORT, 5,
                        round2(FakeMarketDataGateway.basePrice("TSLA") * 1.03)));
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public synchronized void add(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Position is required");
        }
        bySymbol.computeIfAbsent(position.getSymbol(), k -> new ArrayList<>()).add(position);
    }

    // ---------- hooks for tests ----------

    @Override
    public synchronized List<Position> getPositions(String symbol) {
        getPositionsCalls.incrementAndGet();
        RuntimeException f = failure;
        if (f != null) {
            throw f;
        }
        if (symbol == null || symbol.isBlank()) {
            return List.of();
        }
        List<Position> found = bySymbol.get(symbol.trim().toUpperCase());
        return found == null ? List.of() : List.copyOf(found);
    }

    public int getGetPositionsCalls() {
        return getPositionsCalls.get();
    }

    /**
     * Every later call throws this, until clearFailure().
     */
    public void failWith(RuntimeException exception) {
        this.failure = exception;
    }

    public void clearFailure() {
        this.failure = null;
    }
}

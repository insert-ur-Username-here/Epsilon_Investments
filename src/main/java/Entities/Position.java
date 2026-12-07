package Entities;

import java.util.Optional;

/* Class Overview:
One current holding in a stock: long or short, how many shares, at what average entry price. Immutable.
 */
public final class Position {
    private final String symbol;
    private final PositionSide side;
    private final int quantity;
    private final double averagePrice; // average entry price

    public Position(String symbol, PositionSide side, int quantity, double averagePrice) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required");
        }
        if (side == null) {
            throw new IllegalArgumentException("Side is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (!(averagePrice > 0) || Double.isInfinite(averagePrice)) {
            throw new IllegalArgumentException("Average price must be positive and finite");
        }
        this.symbol = symbol.trim().toUpperCase();
        this.side = side;
        this.quantity = quantity;
        this.averagePrice = averagePrice;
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

    public double getAveragePrice() {
        return averagePrice;
    }

    /**
     * Profit or loss at the given price. A short gains when the price falls.
     */
    public double unrealizedPnl(double currentPrice) {
        double perShare = currentPrice - averagePrice;
        return (side == PositionSide.LONG ? perShare : -perShare) * quantity;
    }

    /**
     * This position after adding more shares on the same side; the average price is weighted.
     */
    public Position adding(int extraQuantity, double price) {
        if (extraQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        int total = quantity + extraQuantity;
        double average = (averagePrice * quantity + price * extraQuantity) / total;
        return new Position(symbol, side, total, average);
    }

    /**
     * This position after closing some shares; empty when fully closed. The average price doesn't change.
     */
    public Optional<Position> reducing(int closedQuantity) {
        if (closedQuantity <= 0 || closedQuantity > quantity) {
            throw new IllegalArgumentException("Invalid quantity to close: " + closedQuantity);
        }
        if (closedQuantity == quantity) {
            return Optional.empty();
        }
        return Optional.of(new Position(symbol, side, quantity - closedQuantity, averagePrice));
    }
}

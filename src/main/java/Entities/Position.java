package Entities;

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

    public String getSymbol() { return symbol; }
    public PositionSide getSide() { return side; }
    public int getQuantity() { return quantity; }
    public double getAveragePrice() { return averagePrice; }

    /** Profit or loss at the given price. A short gains when the price falls. */
    public double unrealizedPnl(double currentPrice) {
        double perShare = currentPrice - averagePrice;
        return (side == PositionSide.LONG ? perShare : -perShare) * quantity;
    }
}

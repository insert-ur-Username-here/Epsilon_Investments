package InterfaceAdapter.ViewModel;

/* A horizontal line at a position's entry price, with its text (e.g. "LONG 10 @ 185.20 (+42.00)"). */

public final class PositionMarker {
    private final double price;
    private final String label;
    private final boolean profitable;

    public PositionMarker(double price, String label, boolean profitable) {
        this.price = price;
        this.label = label;
        this.profitable = profitable;
    }

    public double getPrice() {
        return price;
    }

    public String getLabel() {
        return label;
    }

    public boolean isProfitable() {
        return profitable;
    }

}

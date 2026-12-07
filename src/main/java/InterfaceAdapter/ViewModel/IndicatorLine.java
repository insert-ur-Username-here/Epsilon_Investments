package InterfaceAdapter.ViewModel;

import java.util.List;

/* One line to draw on the chart. values has exactly one entry per CandleRow;
NaN means warm-up period, so the view skips those points.
panel says where it is drawn: over the price, or in its own panel below. */

public final class IndicatorLine {
    public static final String PRICE_PANEL = "price";
    public static final String RSI_PANEL = "RSI";
    public static final String MACD_PANEL = "MACD";

    private final String label;
    private final List<Double> values;
    private final String panel;

    public IndicatorLine(String label, List<Double> values) {
        this(label, values, PRICE_PANEL);
    }

    public IndicatorLine(String label, List<Double> values, String panel) {
        this.label = label;
        this.values = List.copyOf(values);
        this.panel = panel == null ? PRICE_PANEL : panel;
    }

    public String getLabel() {
        return label;
    }

    public List<Double> getValues() {
        return values;
    }

    public String getPanel() {
        return panel;
    }

    public boolean isOverlay() {
        return PRICE_PANEL.equals(panel);
    }
}
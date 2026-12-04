package InterfaceAdapter.ViewModel;

import java.util.List;

/* One line to draw over the chart. values has exactly one entry per CandleRow;
NaN means warm-up period, so the view skips those points. */

public final class IndicatorLine {
    private final String label;
    private final List<Double> values;

    public IndicatorLine(String label, List<Double> values) {
        this.label = label;
        this.values = List.copyOf(values);
    }

    public String getLabel() { return label; }
    public List<Double> getValues() { return values; }
}

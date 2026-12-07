package InterfaceAdapter.Presenter;

import Entities.*;
import InterfaceAdapter.ViewModel.CandleRow;
import InterfaceAdapter.ViewModel.ChartState;
import InterfaceAdapter.ViewModel.IndicatorLine;
import InterfaceAdapter.ViewModel.PositionMarker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ChartStateMapper {

    private ChartStateMapper() {
    }

    public static ChartState toState(TimeFrame timeFrame, CandleSeries candles, Quote quote,
                                     List<IndicatorSeries> indicators, List<Position> positions) {
        ChartState state = new ChartState();
        state.setSymbol(candles.getSymbol());
        state.setTimeFrameName(timeFrame.getDisplayName());

        state.setPriceText(String.format(Locale.US, "$%.2f", quote.getPrice()));
        state.setChangeText(String.format(Locale.US, "%+.2f (%+.2f%%)",
                quote.getChange(), quote.getPercentChange()));
        state.setChangeSign(Double.compare(quote.getChange(), 0.0));

        int owned = 0;
        for (Position p : positions) {
            owned += p.getSide() == PositionSide.LONG ? p.getQuantity() : -p.getQuantity();
        }
        state.setOwnedText(owned < 0 ? (-owned) + " (short)" : String.valueOf(owned));

        List<CandleRow> rows = new ArrayList<>();
        for (Candle c : candles.getCandles()) {
            rows.add(new CandleRow(c.getTimestamp(), c.getOpen(), c.getHigh(),
                    c.getLow(), c.getClose(), c.getVolume()));
        }
        state.setCandles(rows);

        List<IndicatorLine> lines = new ArrayList<>();
        for (IndicatorSeries series : indicators) {
            boolean single = series.getLineNames().size() == 1;
            String panel = panelFor(series.getName());
            for (String lineName : series.getLineNames()) {
                String label = single ? series.getName() : series.getName() + " " + lineName;
                lines.add(new IndicatorLine(label, series.getLine(lineName), panel));
            }
        }
        state.setIndicatorLines(lines);

        List<PositionMarker> markers = new ArrayList<>();
        for (Position p : positions) {
            double pnl = p.unrealizedPnl(quote.getPrice());
            String label = String.format(Locale.US, "%s %d @ %.2f (%+.2f)",
                    p.getSide(), p.getQuantity(), p.getAveragePrice(), pnl);
            markers.add(new PositionMarker(p.getAveragePrice(), label, pnl >= 0));
        }
        state.setPositionMarkers(markers);

        state.setErrorMessage("");
        return state;
    }

    /**
     * Oscillators can't share the price axis, so each gets its own panel.
     */
    private static String panelFor(String indicatorName) {
        if (indicatorName.startsWith("RSI")) return IndicatorLine.RSI_PANEL;
        if (indicatorName.startsWith("MACD")) return IndicatorLine.MACD_PANEL;
        return IndicatorLine.PRICE_PANEL;
    }
}

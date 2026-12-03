package ApplicationBusinessRules.OutputBoundary;

import Entities.CandleSeries;
import Entities.IndicatorSeries;
import Entities.Quote;
import Entities.TimeFrame;
import Entities.Position;

import java.util.List;


public class LoadChartOutputData {
    private final TimeFrame timeFrame;
    private final CandleSeries candles;
    private final Quote quote;
    private final List<IndicatorSeries> indicators;
    private final List<Position> positions;

    public LoadChartOutputData(TimeFrame timeFrame, CandleSeries candles,
                               Quote quote, List<IndicatorSeries> indicators,
                               List<Position> positions) {
        if (timeFrame == null || candles == null || quote == null || indicators == null
                || positions == null) {
            throw new IllegalArgumentException("All output data fields are required");
        }
        this.timeFrame = timeFrame;
        this.candles = candles;
        this.quote = quote;
        this.indicators = List.copyOf(indicators);
        this.positions = List.copyOf(positions);
    }

    public TimeFrame getTimeFrame() { return timeFrame; }
    public CandleSeries getCandles() { return candles; }
    public Quote getQuote() { return quote; }
    public List<IndicatorSeries> getIndicators() { return indicators; }
    public List<Position> getPositions() { return positions; }
}
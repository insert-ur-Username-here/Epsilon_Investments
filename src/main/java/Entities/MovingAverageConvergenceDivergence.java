package Entities;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/* Class Overview:
MACD: three lines, "macd" (fast EMA - slow EMA), "signal" (EMA of macd) and "histogram" (macd - signal).
Uses closing prices only (no volume). Standard parameters are 12, 26, 9.
NaN during warm-up: macd starts at candle `slow`, signal and histogram at candle slow + signal - 1.
 */
public final class MovingAverageConvergenceDivergence implements Indicator {

    public static final String MACD = "macd";
    public static final String SIGNAL = "signal";
    public static final String HISTOGRAM = "histogram";

    private final int fast, slow, signal;

    public MovingAverageConvergenceDivergence(int fast, int slow, int signal) {
        if (fast < 1 || signal < 1) {
            throw new IllegalArgumentException("MACD periods must be at least 1");
        }
        if (slow <= fast) {
            throw new IllegalArgumentException("MACD slow period must be greater than the fast period");
        }
        this.fast = fast;
        this.slow = slow;
        this.signal = signal;
    }

    @Override
    public String name() {
        return "MACD(" + fast + "," + slow + "," + signal + ")";
    }

    @Override
    public IndicatorSeries calculate(CandleSeries candles) {
        if (candles == null) {
            throw new IllegalArgumentException("Candles are required");
        }
        List<Double> closes = candles.closes();
        int n = closes.size();

        List<Double> fastEma = ExponentialMovingAverage.compute(closes, fast);
        List<Double> slowEma = ExponentialMovingAverage.compute(closes, slow);

        List<Double> macd = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            double f = fastEma.get(i), s = slowEma.get(i);
            macd.add(Double.isNaN(f) || Double.isNaN(s) ? Double.NaN : f - s);
        }

        List<Double> signalLine = ExponentialMovingAverage.compute(macd, signal);

        List<Double> histogram = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            double m = macd.get(i), sg = signalLine.get(i);
            histogram.add(Double.isNaN(m) || Double.isNaN(sg) ? Double.NaN : m - sg);
        }

        Map<String, List<Double>> lines = new LinkedHashMap<>();
        lines.put(MACD, macd);
        lines.put(SIGNAL, signalLine);
        lines.put(HISTOGRAM, histogram);
        return new IndicatorSeries(name(), candles.timestamps(), lines);
    }
}
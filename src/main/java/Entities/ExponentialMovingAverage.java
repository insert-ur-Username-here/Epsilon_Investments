package Entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Class Overview:
Exponential Moving Average, seeded with the SMA of the first `period` values.
Follows the Indicator contract: one value per candle, NaN during warm-up (first period - 1).
 */
public final class ExponentialMovingAverage implements Indicator {

    private final int period;

    public ExponentialMovingAverage(int period) {
        if (period < 1) {
            throw new IllegalArgumentException("Period must be at least 1");
        }
        this.period = period;
    }

    /**
     * EMA over any list. Leading NaNs are skipped; the EMA starts once `period` real values exist.
     */
    static List<Double> compute(List<Double> values, int period) {
        int n = values.size();
        List<Double> out = new ArrayList<>(Collections.nCopies(n, Double.NaN));

        int start = 0;
        while (start < n && Double.isNaN(values.get(start))) {
            start++;
        }
        int seedEnd = start + period - 1;
        if (seedEnd >= n) {
            return out;
        }

        double sum = 0;
        for (int i = start; i <= seedEnd; i++) {
            sum += values.get(i);
        }
        double ema = sum / period;
        out.set(seedEnd, ema);

        double k = 2.0 / (period + 1);
        for (int i = seedEnd + 1; i < n; i++) {
            ema = values.get(i) * k + ema * (1 - k);
            out.set(i, ema);
        }
        return out;
    }

    @Override
    public String name() {
        return "EMA(" + period + ")";
    }

    @Override
    public IndicatorSeries calculate(CandleSeries candles) {
        if (candles == null) {
            throw new IllegalArgumentException("Candles are required");
        }
        return IndicatorSeries.singleLine(name(), candles.timestamps(),
                compute(candles.closes(), period));
    }
}
package Entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* Class Overview:
Relative Strength Index (Wilder's smoothing). Single line (VALUE), range 0-100.
The first `period` positions are warm-up (NaN): the first value needs period + 1 closes.
 */
public final class RelativeStrengthIndex implements Indicator {

    private final int period;

    public RelativeStrengthIndex(int period) {
        if (period < 1) {
            throw new IllegalArgumentException("RSI period must be at least 1");
        }
        this.period = period;
    }

    private static double toRsi(double avgGain, double avgLoss) {
        if (avgLoss == 0) {
            return avgGain == 0 ? 50.0 : 100.0; // flat market: neutral
        }
        return 100.0 - 100.0 / (1.0 + avgGain / avgLoss);
    }

    @Override
    public String name() {
        return "RSI(" + period + ")";
    }

    @Override
    public IndicatorSeries calculate(CandleSeries candles) {
        List<Double> closes = candles.closes();
        int n = closes.size();
        List<Double> out = new ArrayList<>(Collections.nCopies(n, Double.NaN));

        if (n > period) {
            double gain = 0, loss = 0;
            for (int i = 1; i <= period; i++) {
                double change = closes.get(i) - closes.get(i - 1);
                gain += Math.max(change, 0);
                loss += Math.max(-change, 0);
            }
            double avgGain = gain / period;
            double avgLoss = loss / period;
            out.set(period, toRsi(avgGain, avgLoss));

            for (int i = period + 1; i < n; i++) {
                double change = closes.get(i) - closes.get(i - 1);
                avgGain = (avgGain * (period - 1) + Math.max(change, 0)) / period;
                avgLoss = (avgLoss * (period - 1) + Math.max(-change, 0)) / period;
                out.set(i, toRsi(avgGain, avgLoss));
            }
        }
        return IndicatorSeries.singleLine(name(), candles.timestamps(), out);
    }
}
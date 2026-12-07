package InterfaceAdapter.ViewModel;

import java.util.List;

/* Everything the chart page displays. */
public class ChartState {
    private String symbol = "";
    private String timeFrameName = "";
    private String priceText = "";
    private String changeText = "";
    private int changeSign = 0; // -1 down, 0 flat, +1 up
    private List<CandleRow> candles = List.of();
    private List<IndicatorLine> indicatorLines = List.of();
    private List<PositionMarker> positionMarkers = List.of();
    private String errorMessage = ""; // in case of error: empty = no error
    private String ownedText = "";

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getTimeFrameName() {
        return timeFrameName;
    }

    public void setTimeFrameName(String name) {
        this.timeFrameName = name;
    }

    public String getPriceText() {
        return priceText;
    }

    public void setPriceText(String text) {
        this.priceText = text;
    }

    public String getChangeText() {
        return changeText;
    }

    public void setChangeText(String text) {
        this.changeText = text;
    }

    public int getChangeSign() {
        return changeSign;
    }

    public void setChangeSign(int sign) {
        this.changeSign = sign;
    }

    public List<CandleRow> getCandles() {
        return candles;
    }

    public void setCandles(List<CandleRow> candles) {
        this.candles = List.copyOf(candles);
    }

    public List<IndicatorLine> getIndicatorLines() {
        return indicatorLines;
    }

    public void setIndicatorLines(List<IndicatorLine> lines) {
        this.indicatorLines = List.copyOf(lines);
    }

    public List<PositionMarker> getPositionMarkers() {
        return positionMarkers;
    }

    public void setPositionMarkers(List<PositionMarker> markers) {
        this.positionMarkers = List.copyOf(markers);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String message) {
        this.errorMessage = message == null ? "" : message;
    }

    public String getOwnedText() {
        return ownedText;
    }

    public void setOwnedText(String text) {
        this.ownedText = text;
    }

}

package FrameworksAndDrivers.View;

import ApplicationBusinessRules.InputData.IndicatorSpec;
import Entities.TimeFrame;
import InterfaceAdapter.Controller.ChartController;
import InterfaceAdapter.ViewModel.CandleRow;
import InterfaceAdapter.ViewModel.ChartState;
import InterfaceAdapter.ViewModel.ChartViewModel;
import InterfaceAdapter.ViewModel.IndicatorLine;
import InterfaceAdapter.ViewModel.PositionMarker;
import FrameworksAndDrivers.View.Components.AppScreen;
import FrameworksAndDrivers.View.Components.SidebarPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.CandlestickRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.ui.RectangleAnchor;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.time.Second;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.DefaultHighLowDataset;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.renderer.xy.StandardXYBarPainter;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.data.xy.XYBarDataset;
import java.util.ArrayList;

import javax.swing.*;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

/* Class Overview:
The chart page.
Layout: sidebar (left), then a scrolling area (header, graph, company summary),
then a fixed bottom bar (transactions, news).
It talks only to the controller (to ask for things), the view model (to read what to show) and
the Navigator (to go elsewhere). Network work runs in a SwingWorker; the view model fires from
that worker thread, so the listener hops back to the Swing thread before touching components.
**Remember to call open(...) on the Swing thread whenever the user arrives at this page.**
 */

public class ChartView extends JPanel {

    private static final int CANDLE_COUNT = 200;
    private static final String CANDLESTICK = "Candlestick";
    private static final String LINE = "Line";
    private static final Color UP = new Color(0, 140, 70);
    private static final Color DOWN = new Color(200, 40, 40);

    private final ChartController controller;
    private final ChartViewModel viewModel;
    private final Navigator navigator;

    // header
    private final JLabel nameLabel = new JLabel("Select a stock");
    private final JLabel symbolLabel = new JLabel(" ");
    private final JLabel priceLabel = new JLabel("Price: --");
    private final JLabel changeLabel = new JLabel(" ");
    private final JLabel ownedLabel = new JLabel("Owned: --");

    // graph section
    private final JComboBox<TimeFrame> timeFrameBox = new JComboBox<>(TimeFrame.values());
    private final JComboBox<String> chartTypeBox = new JComboBox<>(new String[]{CANDLESTICK, LINE});
    private final JCheckBox smaBox = new JCheckBox("SMA", true);
    private final JSpinner smaPeriod = new JSpinner(new SpinnerNumberModel(20, 1, 500, 1));
    private final JCheckBox rsiBox = new JCheckBox("RSI", true);
    private final JSpinner rsiPeriod = new JSpinner(new SpinnerNumberModel(14, 2, 100, 1));
    private final JCheckBox macdBox = new JCheckBox("MACD", true);
    private final JSpinner macdFast = new JSpinner(new SpinnerNumberModel(12, 1, 200, 1));
    private final JSpinner macdSlow = new JSpinner(new SpinnerNumberModel(26, 2, 400, 1));
    private final JSpinner macdSignal = new JSpinner(new SpinnerNumberModel(9, 1, 100, 1));
    private final JCheckBox emaBox = new JCheckBox("EMA", false);
    private final JSpinner emaPeriod = new JSpinner(new SpinnerNumberModel(12, 1, 500, 1));
    private final JButton refreshButton = new JButton("Refresh");
    private final ChartPanel chartPanel = new ChartPanel(null);
    private final JLabel errorLabel = new JLabel(" ");

    // summary and bottom bar
    private final JTextArea summaryArea = new JTextArea(5, 40);
    private final JButton transactionsButton = new JButton("Transactions");
    private final JButton newsButton = new JButton("News");

    private String currentSymbol; // null until open() is called
    private ChartState lastState = new ChartState();
    private boolean suppressEvents; // true while the program (not the user) changes controls

    private final Timer autoRefresh = new Timer(30_000, e -> {
        if (isShowing() && refreshButton.isEnabled()) load(true);
    });

    private final boolean windowed;
    private final JButton popOutButton = new JButton("Open in new window");
    private PopOutAction popOutAction;
    private String currentName;

    public ChartView(ChartController controller, ChartViewModel viewModel, Navigator navigator) {
        this(controller, viewModel, navigator, false);
    }


    private ChartView(ChartController controller, ChartViewModel viewModel,
                      Navigator navigator, boolean windowed) {
        this.windowed = windowed;
        this.controller = controller;
        this.viewModel = viewModel;
        this.navigator = navigator;

        timeFrameBox.setSelectedItem(TimeFrame.ONE_DAY);
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 26f));
        symbolLabel.setForeground(Color.GRAY);
        priceLabel.setFont(priceLabel.getFont().deriveFont(Font.BOLD, 20f));
        changeLabel.setFont(changeLabel.getFont().deriveFont(Font.PLAIN, 14f));
        ownedLabel.setFont(ownedLabel.getFont().deriveFont(Font.PLAIN, 14f));
        errorLabel.setForeground(DOWN);
        errorLabel.setVisible(false);
        chartPanel.setPreferredSize(new Dimension(800, 600));

        setLayout(new BorderLayout());

        JScrollPane scroll = new JScrollPane(buildContent(),
                ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel main = new JPanel(new BorderLayout());
        main.add(scroll, BorderLayout.CENTER);
        if (!windowed) {
            main.add(buildBottomBar(), BorderLayout.SOUTH);
        }
        add(main, BorderLayout.CENTER);

        // The presenter fires this from the worker thread, so hop to the Swing thread first
        viewModel.addPropertyChangeListener(evt -> SwingUtilities.invokeLater(() -> {
            lastState = this.viewModel.getState();
            render();
        }));

        timeFrameBox.addActionListener(e -> { if (!suppressEvents) load(); });
        refreshButton.addActionListener(e -> load());
        chartTypeBox.addActionListener(e -> render()); // view-only: redraw the data we already have
        smaBox.addActionListener(e -> render()); // view-only: show or hide the line
        rsiBox.addActionListener(e -> render());
        macdBox.addActionListener(e -> render());
        emaBox.addActionListener(e -> render());
        transactionsButton.addActionListener(e -> leave(Page.TRANSACTIONS, currentSymbol));
        newsButton.addActionListener(e -> leave(Page.NEWS, currentSymbol));

        popOutButton.setVisible(false);
        popOutButton.addActionListener(e -> popOut());
    }

    /** Show a stock's chart. companyName may be null. */
    public void open(String symbol, String companyName) {
        open(symbol, companyName, TimeFrame.ONE_DAY);
    }

    public void open(String symbol, String companyName, TimeFrame timeFrame) {
        if (symbol == null || symbol.isBlank()) {
            return;
        }
        currentSymbol = symbol.trim().toUpperCase();
        boolean hasName = companyName != null && !companyName.isBlank();
        currentName = hasName ? companyName.trim() : null;
        nameLabel.setText(hasName ? currentName : currentSymbol);
        symbolLabel.setText(currentSymbol);
        setCompanySummary("");

        suppressEvents = true;
        timeFrameBox.setSelectedItem(timeFrame == null ? TimeFrame.ONE_DAY : timeFrame);
        suppressEvents = false;

        viewModel.setState(new ChartState()); // drop the previous stock's data first
        lastState = viewModel.getState();
        render();
        load();
        autoRefresh.restart();
    }

    // if only given symbol
    public void open(String symbol) {
        open(symbol, null);
    }

    /** The company summary is left blank for now, will add later? depends */
    public void setCompanySummary(String text) {
        summaryArea.setText(text == null ? "" : text);
    }

    // ---------- layout ----------

    private JPanel buildContent() {
        JPanel content = new ScrollablePanel(new BorderLayout(0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        content.add(buildHeader(), BorderLayout.NORTH);
        content.add(buildGraphSection(), BorderLayout.CENTER);
        content.add(buildSummarySection(), BorderLayout.SOUTH);
        return content;
    }

    private JPanel buildHeader() {
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        symbolLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(nameLabel);
        left.add(symbolLabel);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        priceLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        changeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        ownedLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(priceLabel);
        right.add(changeLabel);
        right.add(ownedLabel);

        JPanel header = new JPanel(new BorderLayout());
        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildGraphSection() {
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("Timeframe"));
        row1.add(timeFrameBox);
        row1.add(chartTypeBox);
        row1.add(refreshButton);
        if (!windowed) {
            row1.add(popOutButton);
        }

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(smaBox);
        row2.add(smaPeriod);
        row2.add(emaBox);
        row2.add(emaPeriod);
        row2.add(rsiBox);
        row2.add(rsiPeriod);
        row2.add(macdBox);
        row2.add(macdFast);
        row2.add(macdSlow);
        row2.add(macdSignal);

        JPanel toolbar = new JPanel(new GridLayout(2, 1));
        toolbar.add(row1);
        toolbar.add(row2);

        macdFast.setToolTipText("MACD fast period");
        macdSlow.setToolTipText("MACD slow period");
        macdSignal.setToolTipText("MACD signal period");

        JPanel section = new JPanel(new BorderLayout());
        section.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));   // the wireframe's graph box
        section.add(toolbar, BorderLayout.NORTH);
        section.add(chartPanel, BorderLayout.CENTER);
        section.add(errorLabel, BorderLayout.SOUTH);
        return section;
    }

    private JPanel buildSummarySection() {
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(UIManager.getColor("Panel.background"));

        JPanel section = new JPanel(new BorderLayout());
        section.setBorder(BorderFactory.createTitledBorder("Company Summary"));
        section.add(summaryArea, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new GridLayout(1, 2));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
        bar.setPreferredSize(new Dimension(0, 40));
        bar.add(transactionsButton);
        bar.add(newsButton);
        return bar;
    }

    public void setPopOutAction(PopOutAction action) {
        this.popOutAction = action;
        popOutButton.setVisible(!windowed && action != null);
    }

    private void popOut() {
        if (popOutAction != null && currentSymbol != null) {
            popOutAction.open(currentSymbol, currentName,
                    (TimeFrame) timeFrameBox.getSelectedItem());
        }
    }

    /** Forget the chart, stop the autorefreshes. Called when a pop-out window is closed. */
    public void close() {
        autoRefresh.stop();
        controller.exit();
    }

    /* A panel that is as wide as the scroll pane (so there is never a horizontal scrollbar),
       and stretches to the window's height when there is spare room, scrolling only when there isn't. */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        ScrollablePanel(LayoutManager layout) {
            super(layout);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
        }

        @Override public boolean getScrollableTracksViewportWidth() { return true; }

        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    // ---------- actions ----------

    /** Hand over to the navigator. The chart stays open: News opens its own window. */
    private void leave(Page page, String symbol) {
        if (page != null) {
            navigator.navigateTo(page, symbol);
        }
    }
    private void load() {
        load(false);
    }

    private void load(boolean silent) {
        if (currentSymbol == null) {
            return;
        }
        String symbol = currentSymbol;
        TimeFrame timeFrame = (TimeFrame) timeFrameBox.getSelectedItem();
        int fast = (Integer) macdFast.getValue();
        int slow = (Integer) macdSlow.getValue();
        if (slow <= fast) {
            errorLabel.setText("MACD slow period must be greater than the fast period.");
            errorLabel.setVisible(true);
            return;
        }

        List<IndicatorSpec> specs = List.of(
                IndicatorSpec.sma((Integer) smaPeriod.getValue()),
                IndicatorSpec.ema((Integer) emaPeriod.getValue()),
                IndicatorSpec.rsi((Integer) rsiPeriod.getValue()),
                IndicatorSpec.macd(fast, slow, (Integer) macdSignal.getValue()));

        if (!silent) {
            setBusy(true);
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.load(symbol, timeFrame, CANDLE_COUNT, specs);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof Error) {
                        throw (Error) cause;
                    }
                    cause.printStackTrace();
                    if (!silent) {
                        errorLabel.setText("Something went wrong while loading the chart. Please try again.");
                        errorLabel.setVisible(true);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    if (!silent) {
                        setBusy(false);
                    }
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        refreshButton.setEnabled(!busy);
        timeFrameBox.setEnabled(!busy);
        smaPeriod.setEnabled(!busy);
        emaPeriod.setEnabled(!busy);
        macdFast.setEnabled(!busy);
        macdSlow.setEnabled(!busy);
        macdSignal.setEnabled(!busy);
        // spinning wheel of death if busy
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    // ---------- drawing ----------

    private static String orDash(String text) {
        return text == null || text.isEmpty() ? "--" : text;
    }

    private void render() {
        ChartState s = lastState;

        priceLabel.setText("Price: " + orDash(s.getPriceText()));
        ownedLabel.setText("Owned: " + orDash(s.getOwnedText()));
        changeLabel.setText(s.getChangeText().isEmpty() ? " " : s.getChangeText());
        changeLabel.setForeground(s.getChangeSign() > 0 ? UP : s.getChangeSign() < 0 ? DOWN : Color.GRAY);

        errorLabel.setText(s.getErrorMessage().isEmpty() ? " " : s.getErrorMessage());
        errorLabel.setVisible(!s.getErrorMessage().isEmpty());

        chartPanel.setChart(s.getCandles().isEmpty() ? null : buildChart(s));
    }

    private JFreeChart buildChart(ChartState s) {
        List<CandleRow> rows = s.getCandles();
        boolean candlestick = CANDLESTICK.equals(chartTypeBox.getSelectedItem());

        JFreeChart chart = candlestick
                ? ChartFactory.createCandlestickChart(null, "Time", "Price", toOhlc(s), true)
                : ChartFactory.createTimeSeriesChart(null, "Time", "Price", toCloses(s), true, false, false);
        XYPlot plot = chart.getXYPlot();

        if (candlestick) {
            CandlestickRenderer renderer = (CandlestickRenderer) plot.getRenderer();
            renderer.setDrawVolume(false);
            renderer.setUpPaint(UP);
            renderer.setDownPaint(DOWN);
            renderer.setMaxCandleWidthInMilliseconds(smallestGapMillis(rows));
        }

        // Indicator lines, drawn as a second dataset on the same axes
        TimeSeriesCollection overlay = new TimeSeriesCollection();
        for (IndicatorLine line : s.getIndicatorLines()) {
            if (!line.isOverlay()) continue;
            String label = line.getLabel();
            boolean show = label.startsWith("SMA") ? smaBox.isSelected()
                    : label.startsWith("EMA") ? emaBox.isSelected()
                    : true;
            if (!show) continue;
            TimeSeries ts = toTimeSeries(line, rows);
            if (ts.getItemCount() > 0) overlay.addSeries(ts);
        }
        if (overlay.getSeriesCount() > 0) {
            plot.setDataset(1, overlay);
            plot.setRenderer(1, new XYLineAndShapeRenderer(true, false));
        }

        // Price range: fit the candles AND any position lines, so a position never falls off the chart
        double lo = Double.MAX_VALUE;
        double hi = -Double.MAX_VALUE;
        for (CandleRow r : rows) {
            lo = Math.min(lo, r.getLow());
            hi = Math.max(hi, r.getHigh());
        }
        for (PositionMarker m : s.getPositionMarkers()) {
            lo = Math.min(lo, m.getPrice());
            hi = Math.max(hi, m.getPrice());

            ValueMarker marker = new ValueMarker(m.getPrice());
            Color color = m.isProfitable() ? UP : DOWN;
            marker.setPaint(color);
            marker.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{6f, 4f}, 0f));   // dashed
            marker.setLabel(m.getLabel());
            marker.setLabelPaint(color);
            marker.setLabelAnchor(RectangleAnchor.TOP_LEFT);
            marker.setLabelTextAnchor(TextAnchor.BOTTOM_LEFT);
            plot.addRangeMarker(marker);
        }
        double pad = (hi - lo) * 0.05;
        if (pad <= 0) {
            pad = Math.max(hi * 0.01, 0.01); // flat data: avoid a zero-height range
        }
        plot.getRangeAxis().setRange(lo - pad, hi + pad);

        return withIndicatorPanels(chart, s);
    }

    private DefaultHighLowDataset toOhlc(ChartState s) {
        List<CandleRow> rows = s.getCandles();
        int n = rows.size();
        Date[] dates = new Date[n];
        double[] high = new double[n];
        double[] low = new double[n];
        double[] open = new double[n];
        double[] close = new double[n];
        double[] volume = new double[n];
        for (int i = 0; i < n; i++) {
            CandleRow r = rows.get(i);
            dates[i] = new Date(r.getTimestamp() * 1000L);   // our timestamps are seconds
            high[i] = r.getHigh();
            low[i] = r.getLow();
            open[i] = r.getOpen();
            close[i] = r.getClose();
            volume[i] = r.getVolume();
        }
        return new DefaultHighLowDataset(s.getSymbol(), dates, high, low, open, close, volume);
    }

    private TimeSeriesCollection toCloses(ChartState s) {
        TimeSeries closes = new TimeSeries("Close");
        for (CandleRow r : s.getCandles()) {
            closes.addOrUpdate(new Second(new Date(r.getTimestamp() * 1000L)), r.getClose());
        }
        return new TimeSeriesCollection(closes);
    }

    // Helpers
    public static Page toPage(AppScreen screen) {
        switch (screen) {
            case PORTFOLIO: return Page.PORTFOLIO;
            case STOCKS:    return Page.STOCKS;
            case NEWS:      return Page.NEWS;
            case SEARCH:    return Page.SEARCH;
            case MANAGE:    return Page.MANAGE;
            default:        return null;
        }
    }

    private static double smallestGapMillis(List<CandleRow> rows) {
        long smallest = Long.MAX_VALUE;
        for (int i = 1; i < rows.size(); i++) {
            long gap = rows.get(i).getTimestamp() - rows.get(i - 1).getTimestamp();
            if (gap > 0 && gap < smallest) {
                smallest = gap;
            }
        }
        return smallest == Long.MAX_VALUE ? 60_000.0 : smallest * 1000.0; // timestamps are seconds
    }

    public interface PopOutAction {
        void open(String symbol, String companyName, TimeFrame timeFrame);
    }

    public static ChartView windowed(ChartController controller, ChartViewModel viewModel) {
        return new ChartView(controller, viewModel, (page, symbol) -> { }, true);
    }
    private JFreeChart withIndicatorPanels(JFreeChart priceChart, ChartState s) {
        List<XYPlot> panels = new ArrayList<>();
        if (rsiBox.isSelected()) {
            XYPlot rsi = buildRsiPlot(s);
            if (rsi != null) panels.add(rsi);
        }
        if (macdBox.isSelected()) {
            XYPlot macd = buildMacdPlot(s);
            if (macd != null) panels.add(macd);
        }
        if (panels.isEmpty()) {
            return priceChart;   // nothing to add, or still warming up
        }

        XYPlot pricePlot = priceChart.getXYPlot();
        CombinedDomainXYPlot combined = new CombinedDomainXYPlot((DateAxis) pricePlot.getDomainAxis());
        combined.add(pricePlot, 3);
        for (XYPlot panel : panels) {
            combined.add(panel, 1);
        }
        return new JFreeChart(null, JFreeChart.DEFAULT_TITLE_FONT, combined, true);
    }

    private XYPlot buildRsiPlot(ChartState s) {
        TimeSeriesCollection data = new TimeSeriesCollection();
        for (IndicatorLine line : s.getIndicatorLines()) {
            if (!IndicatorLine.RSI_PANEL.equals(line.getPanel())) continue;
            TimeSeries ts = toTimeSeries(line, s.getCandles());
            if (ts.getItemCount() > 0) data.addSeries(ts);
        }
        if (data.getSeriesCount() == 0) return null;

        XYPlot plot = new XYPlot(data, null, new NumberAxis("RSI"),
                new XYLineAndShapeRenderer(true, false));
        plot.getRangeAxis().setRange(0, 100);
        for (double level : new double[]{30, 70}) {
            ValueMarker m = new ValueMarker(level);
            m.setPaint(Color.GRAY);
            m.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{4f, 4f}, 0f));
            plot.addRangeMarker(m);
        }
        return plot;
    }

    private XYPlot buildMacdPlot(ChartState s) {
        TimeSeriesCollection lines = new TimeSeriesCollection();
        TimeSeriesCollection bars = new TimeSeriesCollection();
        for (IndicatorLine line : s.getIndicatorLines()) {
            if (!IndicatorLine.MACD_PANEL.equals(line.getPanel())) continue;
            TimeSeries ts = toTimeSeries(line, s.getCandles());
            if (ts.getItemCount() == 0) continue;
            if (line.getLabel().endsWith("histogram")) {
                bars.addSeries(ts);
            } else {
                lines.addSeries(ts);
            }
        }
        if (lines.getSeriesCount() == 0 && bars.getSeriesCount() == 0) return null;

        XYPlot plot = new XYPlot(lines, null, new NumberAxis("MACD"),
                new XYLineAndShapeRenderer(true, false));

        if (bars.getSeriesCount() > 0) {
            // bar width must be given in milliseconds, or the bars are 1 second wide and invisible
            double width = smallestGapMillis(s.getCandles()) * 0.8;
            XYBarRenderer barRenderer = new XYBarRenderer(0.0);
            barRenderer.setShadowVisible(false);
            barRenderer.setBarPainter(new StandardXYBarPainter());
            plot.setDataset(1, new XYBarDataset(bars, width));
            plot.setRenderer(1, barRenderer);
        }

        ValueMarker zero = new ValueMarker(0);
        zero.setPaint(Color.GRAY);
        plot.addRangeMarker(zero);
        return plot;
    }

    private static TimeSeries toTimeSeries(IndicatorLine line, List<CandleRow> rows) {
        TimeSeries series = new TimeSeries(line.getLabel());
        int n = Math.min(rows.size(), line.getValues().size());
        for (int i = 0; i < n; i++) {
            double v = line.getValues().get(i);
            if (!Double.isNaN(v)) {   // NaN = warm-up: leave a gap
                series.addOrUpdate(new Second(new Date(rows.get(i).getTimestamp() * 1000L)), v);
            }
        }
        return series;
    }
}
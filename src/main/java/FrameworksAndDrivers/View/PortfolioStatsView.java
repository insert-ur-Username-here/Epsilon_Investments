package FrameworksAndDrivers.View;

import ApplicationBusinessRules.CheckPortfolioStatsByTime.StatsTimeRange;
import FrameworksAndDrivers.View.Components.AppScreen;
import FrameworksAndDrivers.View.Components.SidebarPanel;
import InterfaceAdapter.Controller.PortfolioStatsController;
import InterfaceAdapter.ViewModel.PortfolioStatsState;
import InterfaceAdapter.ViewModel.PortfolioStatsViewModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;

import java.awt.*;
import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/* Class Overview:
Portfolio performance over time, like a stock page: a graph plus buttons that
shrink or expand the window (1D, 1W, 1M, 6M, YTD, 1Y, 5Y).
The stats come from stored snapshots (no network), so the controller is called directly.
*/
public class PortfolioStatsView implements ViewInterface {

    private static final Color UP = new Color(0, 140, 70);
    private static final Color DOWN = new Color(200, 40, 40);

    private static final StatsTimeRange[] RANGES = StatsTimeRange.values();
    private static final String[] LABELS = {"1D", "1W", "1M", "6M", "YTD", "1Y", "5Y"}; // same order as the enum

    private final SidebarPanel sidebar;
    private final PortfolioStatsController controller;
    private final PortfolioStatsViewModel viewModel;
    private final Supplier<UUID> portfolioIdSupplier;

    private final JLabel nameLabel = new JLabel("Performance");
    private final JLabel dateRangeLabel = new JLabel(" ");
    private final JLabel startLabel = new JLabel("--");
    private final JLabel endLabel = new JLabel("--");
    private final JLabel changeLabel = new JLabel("--");
    private final JLabel returnLabel = new JLabel("--");
    private final JLabel statusLabel = new JLabel(" ");
    private final ChartPanel chartPanel = new ChartPanel(null);
    private final JToggleButton[] rangeButtons = new JToggleButton[RANGES.length];

    private StatsTimeRange currentRange = StatsTimeRange.MONTH; // default window

    public PortfolioStatsView(Consumer<AppScreen> navigator,
                              PortfolioStatsController controller,
                              PortfolioStatsViewModel viewModel,
                              Supplier<UUID> portfolioIdSupplier) {
        this.sidebar = new SidebarPanel(AppScreen.PORTFOLIO, navigator);
        this.controller = controller;
        this.viewModel = viewModel;
        this.portfolioIdSupplier = portfolioIdSupplier;

        nameLabel.setFont(new Font("Arial", Font.BOLD, 25));
        dateRangeLabel.setForeground(Color.GRAY);
        returnLabel.setFont(new Font("Arial", Font.BOLD, 22));
        changeLabel.setFont(new Font("Arial", Font.BOLD, 22));
        statusLabel.setForeground(DOWN);
        chartPanel.setPreferredSize(new Dimension(700, 350));

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < RANGES.length; i++) {
            StatsTimeRange range = RANGES[i];
            JToggleButton button = new JToggleButton(LABELS[i]);
            button.setFocusPainted(false);
            button.addActionListener(e -> {
                currentRange = range;
                load();
            });
            group.add(button);
            rangeButtons[i] = button;
        }

        viewModel.addPropertyChangeListener(evt -> SwingUtilities.invokeLater(this::render));
    }

    @Override
    public void draw(JFrame myFrame) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Header
        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.add(nameLabel);
        titleBox.add(dateRangeLabel);

        JPanel headline = new JPanel(new GridLayout(2, 1));
        headline.add(changeLabel);
        headline.add(returnLabel);

        JPanel header = new JPanel(new BorderLayout());
        header.add(titleBox, BorderLayout.WEST);
        header.add(headline, BorderLayout.EAST);

        // Range buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (JToggleButton b : rangeButtons) {
            buttons.add(b);
        }

        // Graph with the buttons on top
        JPanel graph = new JPanel(new BorderLayout());
        graph.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        graph.add(buttons, BorderLayout.NORTH);
        graph.add(chartPanel, BorderLayout.CENTER);
        graph.add(statusLabel, BorderLayout.SOUTH);

        // Start and end values
        JPanel values = new JPanel(new GridLayout(1, 2, 15, 0));
        values.add(card("Start Value", startLabel));
        values.add(card("End Value", endLabel));

        content.add(header, BorderLayout.NORTH);
        content.add(graph, BorderLayout.CENTER);
        content.add(values, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);

        myFrame.setContentPane(root);
        myFrame.revalidate();
        myFrame.repaint();

        currentRange = StatsTimeRange.MONTH; // every visit starts on the default
        rangeButtons[currentRange.ordinal()].setSelected(true);
        load();
    }

    private JPanel card(String title, JLabel value) {
        JPanel card = new JPanel(new GridLayout(1, 1));
        card.setBorder(BorderFactory.createTitledBorder(title));
        value.setFont(new Font("Arial", Font.BOLD, 18));
        card.add(value);
        return card;
    }

    // ---------- actions ----------

    private void load() {
        UUID portfolioId = portfolioIdSupplier.get();
        if (portfolioId == null) {
            statusLabel.setText("No portfolio selected.");
            return;
        }
        controller.checkStats(portfolioId, currentRange); // snapshot maths only, fast enough for the Swing thread
    }

    // ---------- drawing ----------

    private void render() {
        PortfolioStatsState s = viewModel.getState();

        if (!s.getErrorMessage().isEmpty()) {
            statusLabel.setText(s.getErrorMessage());
            chartPanel.setChart(null);
            startLabel.setText("--");
            endLabel.setText("--");
            changeLabel.setText("--");
            returnLabel.setText("--");
            dateRangeLabel.setText(" ");
            changeLabel.setForeground(Color.GRAY);
            returnLabel.setForeground(Color.GRAY);
            return;
        }

        statusLabel.setText(" ");
        nameLabel.setText(s.getPortfolioName());
        dateRangeLabel.setText(s.getDateRangeText());
        startLabel.setText(s.getStartValueText());
        endLabel.setText(s.getEndValueText());
        changeLabel.setText(s.getProfitLossText());
        returnLabel.setText(s.getPercentReturnText());

        Color color = s.getChangeSign() > 0 ? UP : s.getChangeSign() < 0 ? DOWN : Color.GRAY;
        changeLabel.setForeground(color);
        returnLabel.setForeground(color);

        chartPanel.setChart(buildChart(s, color));
    }

    private JFreeChart buildChart(PortfolioStatsState s, Color color) {
        TimeSeries series = new TimeSeries("Portfolio value");
        for (int i = 0; i < s.getDates().size(); i++) {
            LocalDate d = s.getDates().get(i);
            series.addOrUpdate(new Day(d.getDayOfMonth(), d.getMonthValue(), d.getYear()),
                    s.getValues().get(i));
        }

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                null, "Date", "Value", new TimeSeriesCollection(series), false, false, false);
        XYPlot plot = chart.getXYPlot();
        plot.getRenderer().setSeriesPaint(0, color);
        plot.getRenderer().setSeriesStroke(0, new BasicStroke(2f));
        ((NumberAxis) plot.getRangeAxis()).setAutoRangeIncludesZero(false); // don't squash the line against $0
        return chart;
    }
}
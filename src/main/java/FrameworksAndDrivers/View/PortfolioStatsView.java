
package FrameworksAndDrivers.View;

import ApplicationBusinessRules.CheckPortfolioStatsByTime.StatsTimeRange;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.HistoryEntry;
import ApplicationBusinessRules.UpdatePortfolioCash.CashOperation;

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
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/*
 * Class Overview:
 * Displays portfolio performance over time, including a graph,
 * selectable date ranges, cash balance, and transaction history.
 *
 * Statistics are calculated from stored portfolio snapshots.
 * Transaction history is provided through HistoryEntry objects.
 */
public class PortfolioStatsView implements ViewInterface {

    private static final Color UP = new Color(0, 140, 70);
    private static final Color DOWN = new Color(200, 40, 40);

    private static final StatsTimeRange[] RANGES = StatsTimeRange.values();
    private static final String[] LABELS = {
            "1D", "1W", "1M", "6M", "YTD", "1Y", "5Y"
    };

    private final SidebarPanel sidebar;
    private final PortfolioStatsController controller;
    private final PortfolioStatsViewModel viewModel;
    private final Supplier<UUID> portfolioIdSupplier;
    private final UpdateCashView cashView;

    private JFrame parentFrame;

    private final JLabel nameLabel = new JLabel("Performance");
    private final JLabel dateRangeLabel = new JLabel(" ");
    private final JLabel startLabel = new JLabel("--");
    private final JLabel endLabel = new JLabel("--");
    private final JLabel changeLabel = new JLabel("--");
    private final JLabel returnLabel = new JLabel("--");
    private final JLabel statusLabel = new JLabel(" ");

    private final JLabel cashBalanceLabel = new JLabel("$0.00");

    private final JButton depositButton = new JButton("Deposit");
    private final JButton withdrawButton = new JButton("Withdraw");

    private final ChartPanel chartPanel = new ChartPanel(null);

    private final JToggleButton[] rangeButtons =
            new JToggleButton[RANGES.length];

    private final JList<String> historyList =
            new JList<>(new DefaultListModel<>());

    private StatsTimeRange currentRange = StatsTimeRange.MONTH;

    public PortfolioStatsView(
            Consumer<AppScreen> navigator,
            PortfolioStatsController controller,
            PortfolioStatsViewModel viewModel,
            Supplier<UUID> portfolioIdSupplier,
            UpdateCashView cashView
    ) {
        this.sidebar = new SidebarPanel(AppScreen.PORTFOLIO, navigator);
        this.controller = controller;
        this.viewModel = viewModel;
        this.portfolioIdSupplier = portfolioIdSupplier;
        this.cashView = cashView;

        nameLabel.setFont(new Font("Arial", Font.BOLD, 25));
        dateRangeLabel.setForeground(Color.GRAY);

        returnLabel.setFont(new Font("Arial", Font.BOLD, 22));
        changeLabel.setFont(new Font("Arial", Font.BOLD, 22));

        statusLabel.setForeground(DOWN);

        chartPanel.setPreferredSize(new Dimension(700, 350));

        // Date range buttons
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

        // Cash management buttons
        depositButton.addActionListener(
                e -> openCashDialog(CashOperation.DEPOSIT)
        );

        withdrawButton.addActionListener(
                e -> openCashDialog(CashOperation.WITHDRAWAL)
        );

        // Listen for presenter updates
        viewModel.addPropertyChangeListener(
                evt -> SwingUtilities.invokeLater(this::render)
        );
    }

    @Override
    public void draw(JFrame myFrame) {

        this.parentFrame = myFrame;

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // --------------------------------------------------
        // Header
        // --------------------------------------------------

        JPanel titleBox = new JPanel(new GridLayout(3, 1));

        titleBox.add(nameLabel);
        titleBox.add(dateRangeLabel);

        JPanel cashPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        cashBalanceLabel.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        cashPanel.add(new JLabel("Cash Balance:"));
        cashPanel.add(cashBalanceLabel);
        cashPanel.add(depositButton);
        cashPanel.add(withdrawButton);

        titleBox.add(cashPanel);

        JPanel headline = new JPanel(new GridLayout(2, 1));
        headline.add(changeLabel);
        headline.add(returnLabel);

        JPanel header = new JPanel(new BorderLayout());
        header.add(titleBox, BorderLayout.WEST);
        header.add(headline, BorderLayout.EAST);

        // --------------------------------------------------
        // Range Buttons
        // --------------------------------------------------

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 4)
        );

        for (JToggleButton button : rangeButtons) {
            buttons.add(button);
        }

        // --------------------------------------------------
        // Graph
        // --------------------------------------------------

        JPanel graph = new JPanel(new BorderLayout());

        graph.setBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY)
        );

        graph.add(buttons, BorderLayout.NORTH);
        graph.add(chartPanel, BorderLayout.CENTER);
        graph.add(statusLabel, BorderLayout.SOUTH);

        // --------------------------------------------------
        // Start and End Values
        // --------------------------------------------------

        JPanel values = new JPanel(
                new GridLayout(1, 2, 15, 0)
        );

        values.add(card("Start Value", startLabel));
        values.add(card("End Value", endLabel));

        // --------------------------------------------------
        // Transaction History
        // --------------------------------------------------

        JPanel historyPanel = new JPanel(new BorderLayout());

        historyPanel.setBorder(
                BorderFactory.createTitledBorder("Transaction History")
        );

        historyList.setVisibleRowCount(6);

        historyList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane historyScrollPane = new JScrollPane(historyList);

        historyScrollPane.setPreferredSize(
                new Dimension(700, 150)
        );

        historyPanel.add(historyScrollPane, BorderLayout.CENTER);

        // --------------------------------------------------
        // Bottom Section
        // --------------------------------------------------

        JPanel bottom = new JPanel(new BorderLayout(10, 10));

        bottom.add(values, BorderLayout.NORTH);
        bottom.add(historyPanel, BorderLayout.CENTER);

        // --------------------------------------------------
        // Assemble Screen
        // --------------------------------------------------

        content.add(header, BorderLayout.NORTH);
        content.add(graph, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        root.add(content, BorderLayout.CENTER);

        myFrame.setContentPane(root);
        myFrame.revalidate();
        myFrame.repaint();

        // Default date range
        currentRange = StatsTimeRange.MONTH;

        rangeButtons[currentRange.ordinal()].setSelected(true);

        load();
    }

    private JPanel card(String title, JLabel value) {

        JPanel card = new JPanel(new GridLayout(1, 1));

        card.setBorder(
                BorderFactory.createTitledBorder(title)
        );

        value.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        card.add(value);

        return card;
    }

    // --------------------------------------------------
    // Actions
    // --------------------------------------------------

    private void load() {

        UUID portfolioId = portfolioIdSupplier.get();

        if (portfolioId == null) {
            statusLabel.setText("No portfolio selected.");
            return;
        }

        controller.checkStats(portfolioId, currentRange);
    }

    private void openCashDialog(CashOperation operation) {

        UUID portfolioId = portfolioIdSupplier.get();

        if (portfolioId == null) {

            JOptionPane.showMessageDialog(
                    parentFrame,
                    "No portfolio selected.",
                    "Cash Management",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        cashView.show(
                parentFrame,
                portfolioId,
                this::load,
                operation
        );
    }

    // --------------------------------------------------
    // Rendering
    // --------------------------------------------------

    private void render() {

        PortfolioStatsState state = viewModel.getState();

        if (!state.getErrorMessage().isEmpty()) {

            statusLabel.setText(state.getErrorMessage());

            chartPanel.setChart(null);

            startLabel.setText("--");
            endLabel.setText("--");
            changeLabel.setText("--");
            returnLabel.setText("--");

            dateRangeLabel.setText(" ");

            cashBalanceLabel.setText("$0.00");

            historyList.setListData(new String[0]);

            changeLabel.setForeground(Color.GRAY);
            returnLabel.setForeground(Color.GRAY);

            return;
        }

        statusLabel.setText(" ");

        nameLabel.setText(state.getPortfolioName());
        cashBalanceLabel.setText(state.getCashBalanceText());

        renderHistory(state);

        dateRangeLabel.setText(state.getDateRangeText());

        startLabel.setText(state.getStartValueText());
        endLabel.setText(state.getEndValueText());

        changeLabel.setText(state.getProfitLossText());
        returnLabel.setText(state.getPercentReturnText());

        Color color = state.getChangeSign() > 0
                ? UP
                : state.getChangeSign() < 0
                  ? DOWN
                  : Color.GRAY;

        changeLabel.setForeground(color);
        returnLabel.setForeground(color);

        chartPanel.setChart(buildChart(state, color));
    }

    private JFreeChart buildChart(
            PortfolioStatsState state,
            Color color
    ) {

        TimeSeries series = new TimeSeries("Portfolio value");

        for (int i = 0; i < state.getDates().size(); i++) {

            LocalDate date = state.getDates().get(i);

            series.addOrUpdate(
                    new Day(
                            date.getDayOfMonth(),
                            date.getMonthValue(),
                            date.getYear()
                    ),
                    state.getValues().get(i)
            );
        }

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                null,
                "Date",
                "Value",
                new TimeSeriesCollection(series),
                false,
                false,
                false
        );

        XYPlot plot = chart.getXYPlot();

        plot.getRenderer().setSeriesPaint(0, color);
        plot.getRenderer().setSeriesStroke(
                0,
                new BasicStroke(2f)
        );

        ((NumberAxis) plot.getRangeAxis())
                .setAutoRangeIncludesZero(false);

        return chart;
    }

    // --------------------------------------------------
    // Transaction History
    // --------------------------------------------------

    private void renderHistory(PortfolioStatsState state) {

        DefaultListModel<String> model = new DefaultListModel<>();

        List<HistoryEntry> entries = state.getTransactions();

        for (HistoryEntry entry : entries) {

            String row = String.format(
                    "%s  |  %-35s  |  %s",
                    entry.getDate(),
                    entry.getDescription(),
                    entry.getAmount()
            );

            model.addElement(row);
        }

        if (entries.isEmpty()) {
            model.addElement("No transactions yet.");
        }

        historyList.setModel(model);
    }
}

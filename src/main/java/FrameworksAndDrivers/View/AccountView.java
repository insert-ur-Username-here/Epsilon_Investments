package FrameworksAndDrivers.View;

import FrameworksAndDrivers.View.Components.SidebarPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class AccountView implements ViewInterface {

    private final SidebarPanel sidebar;
    private final JLabel portfolioNameLabel;
    private final JLabel equityLabel;
    private final JLabel changeLabel;
    private final JButton addCashButton;
    private final JButton breakdownButton;
    private final JButton statsButton;
    private final EquityChartPanel equityChart;
    private final DefaultTableModel transactionModel;


    // Constructor

    public AccountView(SidebarPanel sidebar) {

        this.sidebar = Objects.requireNonNull(sidebar);

        portfolioNameLabel = new JLabel("My Portfolio");
        equityLabel = new JLabel("$0.00");
        changeLabel = new JLabel("$0.00");
        this.addCashButton = new JButton("Add Cash");
        this.breakdownButton = new JButton("Exposure");
        this.statsButton = new JButton("Performance");

        equityChart = new EquityChartPanel();

        transactionModel = new DefaultTableModel(
                new String[]{
                        "Date", "Security", "Type",
                        "Quantity", "Price", "Cash Flow"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void setActions(Runnable onAddCash, Runnable onBreakdown, Runnable onStats) {
        addCashButton.addActionListener(e -> onAddCash.run());
        breakdownButton.addActionListener(e -> onBreakdown.run());
        statsButton.addActionListener(e -> onStats.run());
    }

    public JComponent getRootForDialogs() {          // parent for the cash dialog
        return sidebar;
    }

    // --------------------------------------------------
    // Draw
    // --------------------------------------------------

    @Override
    public void draw(JFrame myFrame) {

        // Root panel
        JPanel root = new JPanel(new BorderLayout());

        // Sidebar
        root.add(sidebar, BorderLayout.WEST);


        // Main content
        JPanel content = new JPanel(
                new BorderLayout(15, 15)
        );

        content.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );


        // Header
        portfolioNameLabel.setFont(new Font("Arial", Font.BOLD, 25));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(addCashButton);
        actions.add(breakdownButton);
        actions.add(statsButton);

        JPanel header = new JPanel(new BorderLayout());
        header.add(portfolioNameLabel, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);


        // Summary cards
        JPanel metrics = new JPanel(
                new GridLayout(1, 2, 15, 0)
        );

        metrics.add(
                createMetricCard("Total Equity", equityLabel)
        );

        metrics.add(
                createMetricCard("Total Change", changeLabel)
        );


        // Equity graph
        JPanel graphPanel = new JPanel(
                new BorderLayout()
        );

        JLabel graphTitle = new JLabel(
                "Portfolio Equity History"
        );

        graphPanel.add(
                graphTitle,
                BorderLayout.NORTH
        );

        graphPanel.add(
                equityChart,
                BorderLayout.CENTER
        );


        // Transactions
        JTable transactionTable = new JTable(transactionModel);

        JScrollPane transactionScroll =
                new JScrollPane(transactionTable);

        JPanel transactionPanel = new JPanel(
                new BorderLayout()
        );

        transactionPanel.add(
                new JLabel("Recent Transactions"),
                BorderLayout.NORTH
        );

        transactionPanel.add(
                transactionScroll,
                BorderLayout.CENTER
        );

        transactionPanel.setPreferredSize(
                new Dimension(0, 200)
        );


        // Center layout
        JPanel center = new JPanel(
                new BorderLayout(15, 15)
        );

        center.add(metrics, BorderLayout.NORTH);
        center.add(graphPanel, BorderLayout.CENTER);
        center.add(transactionPanel, BorderLayout.SOUTH);

        content.add(
                center,
                BorderLayout.CENTER
        );


        // Assemble root
        root.add(
                content,
                BorderLayout.CENTER
        );


        // Display
        myFrame.setContentPane(root);

        myFrame.revalidate();
        myFrame.repaint();
    }

    // Metric Cards
    private JPanel createMetricCard(String title, JLabel value) {

        JPanel card = new JPanel(new BorderLayout());

        card.setBorder(
                BorderFactory.createTitledBorder(title)
        );

        value.setFont(new Font("Arial", Font.BOLD, 22));
        value.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(value, BorderLayout.CENTER);

        return card;
    }


    // Methods for updating displayed information

    public void setPortfolioName(String name) {
        portfolioNameLabel.setText(
                Objects.requireNonNullElse(name, "My Portfolio")
        );
    }

    public void setPortfolioValue(BigDecimal value) {
        equityLabel.setText(
                "$" + Objects.requireNonNullElse(value, BigDecimal.ZERO)
                        .toPlainString()
        );
    }

    public void setTotalChange(BigDecimal change) {
        changeLabel.setText(
                "$" + Objects.requireNonNullElse(change, BigDecimal.ZERO)
                        .toPlainString()
        );
    }

    public void setEquityHistory(List<BigDecimal> values) {
        equityChart.setValues(values);
    }

    public void setTransactions(List<Object[]> transactions) {

        transactionModel.setRowCount(0);

        for (Object[] transaction : transactions) {
            transactionModel.addRow(transaction);
        }
    }


    // Equity Graph

    private static class EquityChartPanel extends JPanel {

        private List<BigDecimal> values = new ArrayList<>();

        public EquityChartPanel() {

            setPreferredSize(
                    new Dimension(600, 250)
            );

            setBackground(Color.WHITE);
        }

        public void setValues(List<BigDecimal> values) {

            this.values = new ArrayList<>(
                    Objects.requireNonNull(values)
            );

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (values.size() < 2) {

                g.setColor(Color.GRAY);

                g.drawString(
                        "Insufficient historical data",
                        20,
                        30
                );

                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            try {

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int width = getWidth();
                int height = getHeight();

                int padding = 35;

                BigDecimal min = Collections.min(values);
                BigDecimal max = Collections.max(values);

                double range = max.subtract(min).doubleValue();

                if (range == 0) {
                    range = 1;
                }

                int previousX = 0;
                int previousY = 0;

                for (int i = 0; i < values.size(); i++) {

                    int x = padding +
                            i * (width - 2 * padding)
                                    / (values.size() - 1);

                    double normalized = values.get(i)
                            .subtract(min)
                            .doubleValue() / range;

                    int y = height - padding -
                            (int) (normalized *
                                    (height - 2 * padding));

                    if (i > 0) {

                        g2.setColor(
                                new Color(40, 130, 220)
                        );

                        g2.setStroke(
                                new BasicStroke(2)
                        );

                        g2.drawLine(
                                previousX,
                                previousY,
                                x,
                                y
                        );
                    }

                    previousX = x;
                    previousY = y;
                }

            } finally {
                g2.dispose();
            }
        }
    }
}
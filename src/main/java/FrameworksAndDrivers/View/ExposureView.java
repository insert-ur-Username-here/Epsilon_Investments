package FrameworksAndDrivers.View;

import FrameworksAndDrivers.View.Components.AppScreen;
import FrameworksAndDrivers.View.Components.SidebarPanel;
import InterfaceAdapter.Controller.ExposureController;
import InterfaceAdapter.ViewModel.ExposureState;
import InterfaceAdapter.ViewModel.ExposureViewModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/* Class Overview:
Exposure screen: every holding's share of the portfolio, alphabetical, with a search box.
Prices come from the network, so the controller call runs in a SwingWorker.
*/
public class ExposureView implements ViewInterface {

    private static final Color ERROR = new Color(200, 40, 40);

    private final SidebarPanel sidebar;
    private final ExposureController controller;
    private final ExposureViewModel viewModel;
    private final Supplier<UUID> portfolioIdSupplier;

    private final JTextField searchField = new JTextField(18);
    private final JButton searchButton = new JButton("Search");
    private final JButton showAllButton = new JButton("Show All");

    private final JLabel nameLabel = new JLabel("Exposure");
    private final JLabel totalLabel = new JLabel("Total: --");
    private final JLabel cashLabel = new JLabel("Cash: --");
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Symbol", "Side", "Quantity", "Price", "Market Value", "% of Portfolio"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private Consumer<String> securityListener;

    /**
     * portfolioIdSupplier: returns the portfolio currently open (e.g. StartView::getSelectedPortfolioId).
     */
    public ExposureView(Consumer<AppScreen> navigator,
                        ExposureController controller,
                        ExposureViewModel viewModel,
                        Supplier<UUID> portfolioIdSupplier) {
        this.sidebar = new SidebarPanel(AppScreen.PORTFOLIO, navigator);
        this.controller = controller;
        this.viewModel = viewModel;
        this.portfolioIdSupplier = portfolioIdSupplier;

        nameLabel.setFont(new Font("Arial", Font.BOLD, 25));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cashLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // The presenter may fire from the worker thread, so hop to the Swing thread
        viewModel.addPropertyChangeListener(evt -> SwingUtilities.invokeLater(this::render));

        searchButton.addActionListener(e -> load(searchField.getText()));
        searchField.addActionListener(e -> load(searchField.getText()));
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            load("");
        });
    }

    @Override
    public void draw(JFrame myFrame) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Header: title and totals
        JPanel totals = new JPanel(new GridLayout(2, 1));
        totals.add(totalLabel);
        totals.add(cashLabel);
        JPanel header = new JPanel(new BorderLayout());
        header.add(nameLabel, BorderLayout.WEST);
        header.add(totals, BorderLayout.EAST);

        // Search row
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.add(new JLabel("Search symbol:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(showAllButton);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(header, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(false); // keep the alphabetical order from the use case

        table.setToolTipText("Double-click a holding to open its chart");
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() != 2 || securityListener == null) {
                    return;
                }
                int viewRow = table.rowAtPoint(e.getPoint());
                if (viewRow < 0) {
                    return;
                }
                int modelRow = table.convertRowIndexToModel(viewRow);
                securityListener.accept(String.valueOf(tableModel.getValueAt(modelRow, 0)));
            }
        });

        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(statusLabel, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);

        myFrame.setContentPane(root);
        myFrame.revalidate();
        myFrame.repaint();

        searchField.setText("");
        load(""); // every visit starts with everything
    }

    // Actions

    private void load(String query) {
        UUID portfolioId = portfolioIdSupplier.get();
        if (portfolioId == null) {
            showStatus("No portfolio selected.", true);
            return;
        }

        showStatus("Loading prices...", false);
        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.checkExposure(portfolioId, query); // network calls off the Swing thread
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
                    showStatus("Something went wrong while loading exposure. Please try again.", true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        searchButton.setEnabled(!busy);
        showAllButton.setEnabled(!busy);
        searchField.setEnabled(!busy);
        sidebar.setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    // Drawing

    private void render() {
        ExposureState s = viewModel.getState();
        tableModel.setRowCount(0);

        if (!s.getErrorMessage().isEmpty()) {
            totalLabel.setText("Total: --");
            cashLabel.setText("Cash: --");
            showStatus(s.getErrorMessage(), true);
            return;
        }

        nameLabel.setText(s.getPortfolioName() + " Exposure");
        totalLabel.setText("Total: " + s.getTotalValueText());
        cashLabel.setText("Cash: " + s.getCashText() + " (" + s.getCashPercentText() + ")");

        for (ExposureState.ExposureRowView row : s.getRows()) {
            tableModel.addRow(new Object[]{
                    row.getSymbol(), row.getSide(), row.getQuantity(),
                    row.getPrice(), row.getMarketValue(), row.getPercent()
            });
        }
        showStatus(s.getRows().isEmpty() ? "No matching securities." : " ", false);
    }

    private void showStatus(String text, boolean error) {
        statusLabel.setText(text);
        statusLabel.setForeground(error ? ERROR : Color.DARK_GRAY);
    }

    public void setSecurityListener(Consumer<String> listener) {
        this.securityListener = listener;
    }
}
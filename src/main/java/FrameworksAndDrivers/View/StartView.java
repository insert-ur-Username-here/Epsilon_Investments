package FrameworksAndDrivers.View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import FrameworksAndDrivers.View.ViewInterface;
import InterfaceAdapter.Controller.CreatePortfolioController;
import InterfaceAdapter.Controller.DeletePortfolioController;

import InterfaceAdapter.ViewModel.CreatePortfolioViewModel;
import InterfaceAdapter.ViewModel.DeletePortfolioViewModel;

public class StartView implements ViewInterface {

    // Views:
    // US1: StartView, AccountView, SettingsView, SearchView
    // US2: BreakdownView, SecurityView,
    // US3: NewsView
    // US4: TransactionsView

    // US1
    // Controllers
    private final CreatePortfolioController createController;
    private final DeletePortfolioController deleteController;

    // ViewModels
    private final CreatePortfolioViewModel createViewModel;
    private final DeletePortfolioViewModel deleteViewModel;

    // UI components
    private DefaultListModel<PortfolioItem> portfolioModel;
    private JList<PortfolioItem> portfolioList;

    private JButton createButton;

    private JLabel statusLabel;

    // Currently selected portfolio
    private UUID selectedPortfolioId;
    private UUID pendingDeleteId;

    // Listener for opening a portfolio
    private ActionListener openPortfolioListener;

    // Constructor
    public StartView(
            CreatePortfolioController createController,
            DeletePortfolioController deleteController,
            CreatePortfolioViewModel createViewModel,
            DeletePortfolioViewModel deleteViewModel
    ) {

        this.createController = Objects.requireNonNull(createController);
        this.deleteController = Objects.requireNonNull(deleteController);

        this.createViewModel = Objects.requireNonNull(createViewModel);
        this.deleteViewModel = Objects.requireNonNull(deleteViewModel);

        this.portfolioModel = new DefaultListModel<>();

        // Listen for updates from CreatePortfolioPresenter.
        this.createViewModel.addPropertyChangeListener(
                new PropertyChangeListener() {
                    @Override
                    public void propertyChange(PropertyChangeEvent event) {
                        if ("success".equals(event.getPropertyName())
                                && createViewModel.isSuccess()) {
                            runOnEDT(() -> addCreatedPortfolio());
                        }
                        if ("message".equals(event.getPropertyName())) {
                            runOnEDT(() ->
                                    statusLabel.setText(createViewModel.getMessage())
                            );
                        }
                    }
                }
        );

        // Listen for updates from DeletePortfolioPresenter.
        this.deleteViewModel.addPropertyChangeListener(
                new PropertyChangeListener() {
                    @Override
                    public void propertyChange(PropertyChangeEvent event) {
                        if ("success".equals(event.getPropertyName())
                                && deleteViewModel.isSuccess()) {
                            runOnEDT(() -> removeDeletedPortfolio());
                        }
                        if ("message".equals(event.getPropertyName())) {
                            runOnEDT(() ->
                                    statusLabel.setText(deleteViewModel.getMessage())
                            );
                        }
                    }
                }
        );
    }

    @Override
    public void draw(JFrame myFrame) {

        Container contentContainer = myFrame.getContentPane();

        // Remove previously displayed components.
        contentContainer.removeAll();
        contentContainer.setLayout(null);

        // Background image.
        Image bgImage = new ImageIcon("src/main/java/Images/startBackground.png").getImage();
        JComponent background = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        };
        background.setBounds(0, 0, myFrame.getContentPane().getWidth(), myFrame.getContentPane().getHeight()
        );
        myFrame.add(background);

        // Portfolio list.
        portfolioList = new JList<>(portfolioModel);

        portfolioList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        portfolioList.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        JScrollPane accountScrollPane = new JScrollPane(portfolioList);

        accountScrollPane.setBounds(
                contentContainer.getWidth() / 16,
                contentContainer.getHeight() / 4,
                contentContainer.getWidth() * 14 / 16,
                contentContainer.getHeight() * 9 / 16
        );


        // Button panel.
        JPanel buttonPanel = new JPanel();

        buttonPanel.setLayout(null);

        buttonPanel.setOpaque(false);

        buttonPanel.setBounds(
                0,
                0,
                contentContainer.getWidth(),
                contentContainer.getHeight()
        );


        // Create account button.
        JButton addAccountButton = new JButton("");
        addAccountButton.setOpaque(false);
        addAccountButton.setContentAreaFilled(false);
        addAccountButton.setBorderPainted(false);
        addAccountButton.setFocusPainted(false);

        addAccountButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        createPortfolio();
                    }
                }
        );


        // Delete account button.
        JButton deleteAccountButton = new JButton("");
        deleteAccountButton.setOpaque(false);
        deleteAccountButton.setContentAreaFilled(false);
        deleteAccountButton.setBorderPainted(false);
        deleteAccountButton.setFocusPainted(false);

        deleteAccountButton.setEnabled(false);

        deleteAccountButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        deletePortfolio();
                    }
                }
        );


        // Open account button.
        JButton openAccountButton = new JButton("");
        openAccountButton.setOpaque(false);
        openAccountButton.setContentAreaFilled(false);
        openAccountButton.setBorderPainted(false);
        openAccountButton.setFocusPainted(false);
        openAccountButton.setEnabled(false);

        openAccountButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        openPortfolio();
                    }
                }
        );


        addAccountButton.setBounds(76, 626, 271, 118);
        deleteAccountButton.setBounds(469, 636, 265, 93);
        openAccountButton.setBounds(839, 635, 267, 99);

        buttonPanel.add(addAccountButton);
        buttonPanel.add(deleteAccountButton);
        buttonPanel.add(openAccountButton);


        // Enable buttons when a portfolio is selected.
        portfolioList.addListSelectionListener(e -> {

            boolean selected =
                    portfolioList.getSelectedValue() != null;

            deleteAccountButton.setEnabled(selected);
            openAccountButton.setEnabled(selected);
        });


        // Double-click to open portfolio.
        portfolioList.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseClicked(MouseEvent e) {

                        if (e.getClickCount() == 2) {
                            openPortfolio();
                        }
                    }
                }
        );


        // Status label.
        statusLabel = new JLabel(
                "Select a portfolio or create a new one."
        );

        statusLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        statusLabel.setBounds(
                buttonPanel.getX(),
                buttonPanel.getY() + buttonPanel.getHeight(),
                buttonPanel.getWidth(),
                30
        );


        // Order to paint components.
        contentContainer.add(accountScrollPane, 0);
        contentContainer.add(buttonPanel, 1);
        contentContainer.add(statusLabel, 2);
        contentContainer.add(background, 3);



        myFrame.validate();
        myFrame.repaint();
    }


    // Create Portfolio

    private void createPortfolio() {

        JTextField nameField = new JTextField(15);
        JTextField cashField = new JTextField("0.00", 15);

        JPanel inputPanel = new JPanel(
                new GridLayout(2, 2, 10, 10)
        );

        inputPanel.add(new JLabel("Account Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Initial Cash:"));
        inputPanel.add(cashField);

        int result = JOptionPane.showConfirmDialog(
                null,
                inputPanel,
                "Create Account",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String name = nameField.getText().trim();

            BigDecimal initialCash =
                    new BigDecimal(cashField.getText().trim());

            if (name.isBlank()) {
                throw new IllegalArgumentException(
                        "Account name cannot be empty."
                );
            }

            if (initialCash.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Initial cash cannot be negative."
                );
            }

            createViewModel.setSuccess(false);

            createController.createPortfolio(name, initialCash);

        } catch (IllegalArgumentException exception) {

            JOptionPane.showMessageDialog(
                    null,
                    exception.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // Delete Portfolio
    private void deletePortfolio() {

        PortfolioItem selected =
                portfolioList.getSelectedValue();

        if (selected == null) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                null,
                "Are you sure you want to delete "
                        + selected.getName() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        pendingDeleteId = selected.getId();

        deleteViewModel.setSuccess(false);

        deleteController.deletePortfolio(selected.getId());
    }


    // --------------------------------------------------
    // Open Portfolio
    // --------------------------------------------------

    private void openPortfolio() {

        PortfolioItem selected =
                portfolioList.getSelectedValue();

        if (selected == null) {
            return;
        }

        selectedPortfolioId = selected.getId();

        if (openPortfolioListener != null) {

            openPortfolioListener.actionPerformed(
                    new ActionEvent(
                            this,
                            ActionEvent.ACTION_PERFORMED,
                            "openPortfolio"
                    )
            );
        }
    }


    // --------------------------------------------------
    // Portfolio List Management
    // --------------------------------------------------

    private void addCreatedPortfolio() {

        UUID id = createViewModel.getPortfolioId();

        if (id == null) {
            return;
        }

        PortfolioItem item = new PortfolioItem(
                id,
                createViewModel.getPortfolioName(),
                createViewModel.getPortfolioValue()
        );

        // Prevent duplicate entries.
        for (int i = 0; i < portfolioModel.size(); i++) {

            if (portfolioModel.get(i).getId().equals(id)) {
                return;
            }
        }

        portfolioModel.addElement(item);

        statusLabel.setText(
                "Account successfully created: " + item.getName()
        );
    }


    private void removeDeletedPortfolio() {

        if (pendingDeleteId == null) {
            return;
        }

        for (int i = 0; i < portfolioModel.size(); i++) {

            if (portfolioModel.get(i).getId().equals(pendingDeleteId)) {

                portfolioModel.remove(i);
                break;
            }
        }

        pendingDeleteId = null;
        selectedPortfolioId = null;

        statusLabel.setText("Account successfully deleted.");

    }


    // Populate list from database retrieval.
    public void setPortfolios(List<PortfolioItem> portfolios) {

        portfolioModel.clear();

        for (PortfolioItem portfolio : portfolios) {
            portfolioModel.addElement(portfolio);
        }
    }

    // Navigation
    public void setOpenPortfolioListener(ActionListener listener) {
        this.openPortfolioListener = listener;
    }

    public UUID getSelectedPortfolioId() {
        return selectedPortfolioId;
    }


    // Swing Thread Handling
    private void runOnEDT(Runnable action) {

        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }


    // Portfolio Display Object
    public static class PortfolioItem {

        private final UUID id;
        private final String name;
        private final BigDecimal value;

        public PortfolioItem(
                UUID id,
                String name,
                BigDecimal value
        ) {
            this.id = id;
            this.name = name;
            this.value = value;
        }

        public UUID getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public BigDecimal getValue() {
            return value;
        }

        @Override
        public String toString() {
            return name + "    |    $" + value;
        }
    }
}

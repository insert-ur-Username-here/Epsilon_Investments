package FrameworksAndDrivers.View;

import ApplicationBusinessRules.DataAccessInterface.StockDataAccessInterface;
import InterfaceAdapter.Controller.LimitOrderController;
import InterfaceAdapter.Controller.MarketOrderController;
import InterfaceAdapter.ViewModel.OrderViewModel;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.function.BooleanSupplier;

public class OrderView implements ViewInterface
{
    private final MarketOrderController marketOrderController;
    private final LimitOrderController limitOrderController;
    private final OrderViewModel viewModel;
    private final String company;
    private final BigDecimal cashBalance;
    private final StockDataAccessInterface stockData;
    private final BooleanSupplier isPortfolioActive;

    public OrderView(MarketOrderController marketOrderController, LimitOrderController limitOrderController,
                     OrderViewModel viewModel, String company, BigDecimal cashBalance,
                     StockDataAccessInterface stockData, BooleanSupplier isPortfolioActive)
    {
        this.marketOrderController = marketOrderController;
        this.limitOrderController = limitOrderController;
        this.viewModel = viewModel;
        this.company = company;
        this.cashBalance = cashBalance;
        this.stockData = stockData;
        this.isPortfolioActive = isPortfolioActive;
    }

    @Override
    public void draw(JFrame myFrame)
    {
        Container contentContainer = myFrame.getContentPane();
        int width = contentContainer.getWidth();
        int height = contentContainer.getHeight();

        // Aura Name on the Left
        JPanel whiteBox = new JPanel(new BorderLayout());
        whiteBox.setOpaque(false);
        whiteBox.setBounds(0, 0, width * 22 / 100, height);
        whiteBox.setOpaque(false);
        whiteBox.setLayout(null);
        whiteBox.setBorder(BorderFactory.createMatteBorder(whiteBox.getHeight(), 0, 0, 0, new Color(255, 205, 215, 155)));
        myFrame.add(whiteBox);

        JPanel companyPanel = new JPanel(new GridLayout(0, 1));
        companyPanel.setOpaque(false);

        for (char character : company.toCharArray()) {
            JLabel letter = new JLabel(String.valueOf(character), SwingConstants.CENTER);
            letter.setFont(new Font("Dialog", Font.BOLD, Math.min(whiteBox.getWidth() / 2, height / (company.length() + 1))));
            companyPanel.add(letter);
        }

        companyPanel.setBounds(0, 0, whiteBox.getWidth(), whiteBox.getHeight());
        whiteBox.add(companyPanel);

        JLabel cashLabel = new JLabel(String.format("Cash Balance: $%,.2f", cashBalance));
        cashLabel.setFont(new Font("Dialog", Font.BOLD, 24));
        cashLabel.setBounds(width * 25 / 100, height * 20 / 100, width * 40 / 100,height * 8 / 100);
        myFrame.add(cashLabel);

        String[] buyOrSell = {"Buy", "Sell"};
        JComboBox<String> buyOrSellComboBox = new JComboBox<>(buyOrSell);
        buyOrSellComboBox.setFont(new Font("Dialog", Font.PLAIN, 24));
        buyOrSellComboBox.setBounds(width * 85 / 100, height * 20 / 100,
                                 width * 10 / 100, height * 8 / 100);
        myFrame.add(buyOrSellComboBox);

        CardLayout cardLayout = new CardLayout();
        JPanel orderPanel = new JPanel(cardLayout);
        orderPanel.setBounds(width * 25 / 100, height * 30 / 100,
                          width * 70 / 100, height * 60 / 100);
        orderPanel.setBackground(Color.LIGHT_GRAY);
        orderPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 4, true));

        String[] typesOfOrders = {"Market", "Limit"};
        JComboBox<String> orderOptions = new JComboBox<>(typesOfOrders);

        OrderSuccessPanel successPanel = new OrderSuccessPanel(orderOptions, orderPanel, cardLayout);
        MarketPanel marketPanel = new MarketPanel(marketOrderController, viewModel, buyOrSellComboBox,
                successPanel, orderPanel, cardLayout, company, stockData, isPortfolioActive);
        LimitPanel limitPanel = new LimitPanel(limitOrderController, viewModel, buyOrSellComboBox, successPanel, orderPanel, cardLayout, company);

        orderPanel.add(marketPanel, "Market");
        orderPanel.add(limitPanel, "Limit");
        orderPanel.add(successPanel, "Success");
        myFrame.add(orderPanel);

        orderOptions.setFont(new Font("Dialog", Font.PLAIN, 24));
        orderOptions.setBounds(width * 68 / 100, height * 20 / 100, width * 15 / 100, height * 8 / 100);

        orderOptions.addActionListener(e ->
        {
            String selected = (String) orderOptions.getSelectedItem();
            if (selected != null)
            {
                marketPanel.clearText();
                limitPanel.clearText();
                cardLayout.show(orderPanel, selected);
            }
        });
        myFrame.add(orderOptions);

        ImageIcon rawIcon = new ImageIcon("src/main/java/Images/epsilonBackground.png");
        Image scaledImg = rawIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(scaledImg));
        background.setBounds(0, 0, width, height);
        myFrame.add(background);

        myFrame.validate();
        myFrame.repaint();
    }
}

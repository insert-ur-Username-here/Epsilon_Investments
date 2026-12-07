package FrameworksAndDrivers.View;

import ApplicationBusinessRules.DataAccessInterface.StockDataAccessInterface;
import InterfaceAdapter.Controller.MarketOrderController;
import InterfaceAdapter.ViewModel.OrderViewModel;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.concurrent.ExecutionException;
import java.util.function.BooleanSupplier;

public class MarketPanel extends JPanel
{
    private final JLabel amountText = new JLabel("Amount: ");
    private final JTextField amountTextField = new JTextField(8);
    private final String company;

    public MarketPanel(MarketOrderController marketOrderController, OrderViewModel viewModel,
                       JComboBox<String> buyOrSellBox, OrderSuccessPanel successPanel, JPanel orderPanel,
                       CardLayout cardLayout, String company, StockDataAccessInterface stockData,
                       BooleanSupplier isPortfolioActive)
    {
        setLayout(null);

        this.company = company;
        amountText.setFont(new Font("Dialog", Font.BOLD, 48));
        amountText.setBounds(130, 100, 320, 60);
        add(amountText);

        amountTextField.setFont(new Font("Dialog", Font.PLAIN, 32));
        amountTextField.setBounds(510, 100, 200, 60);
        add(amountTextField);

        JButton confirmButton = new JButton("✔");
        confirmButton.setBounds(720, 370, 90, 60);
        confirmButton.setBackground(new Color(173, 235, 179));
        confirmButton.setBorder(BorderFactory.createLineBorder(new Color(0, 187, 119), 10, true));
        confirmButton.setFont(new Font("Dialog", Font.BOLD, 45));
        add(confirmButton);

        confirmButton.addActionListener(e ->
        {
            int quantity;
            try
            {
                quantity = Integer.parseInt(amountTextField.getText().trim());
            }
            catch (NumberFormatException exception)
            {
                JOptionPane.showMessageDialog(this, "Enter a valid whole share quantity.");
                return;
            }

            if (quantity <= 0)
            {
                JOptionPane.showMessageDialog(this, "Enter at least one share.");
                return;
            }

            String buyOrSell = (String) buyOrSellBox.getSelectedItem();
            confirmButton.setEnabled(false);
            new SwingWorker<BigDecimal, Void>() {
                @Override
                protected BigDecimal doInBackground() {
                    return stockData.getStockPrice(company);
                }

                @Override
                protected void done() {
                    confirmButton.setEnabled(true);
                    if (!isDisplayable()) {
                        return;
                    }
                    if (!isPortfolioActive.getAsBoolean()) {
                        showOrderError("The active portfolio changed. Open a new order window.");
                        return;
                    }
                    try {
                        BigDecimal price = get();
                        if (price == null || price.signum() <= 0) {
                            showOrderError("No quote is available for " + company + ".");
                            return;
                        }
                        marketOrderController.onMarketOrderClick(company, buyOrSell, quantity, price);
                        if (viewModel.getSuccess()) {
                            successPanel.setDetailsText(viewModel.getDetailsText());
                            cardLayout.show(orderPanel, "Success");
                        } else {
                            showOrderError(viewModel.getDetailsText());
                        }
                    } catch (ExecutionException exception) {
                        showOrderError(exception.getCause().getMessage());
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                    }
                }
            }.execute();
        });

        JButton leaveButton = new JButton("✖");
        leaveButton.setBounds(30, 370, 90, 60);
        leaveButton.setBackground(new Color(246, 166, 166));
        leaveButton.setBorder(BorderFactory.createLineBorder(new Color(228, 61, 61), 10, true));
        leaveButton.setFont(new Font("Dialog", Font.BOLD, 45));

        leaveButton.addActionListener(e ->
        {
            Window orderWindow = SwingUtilities.getWindowAncestor(this);
            if (orderWindow != null) {
                orderWindow.dispose();
            }
        });

        add(leaveButton);

    }

    public void clearText()
    {
        amountTextField.setText("");
    }

    private void showOrderError(String message) {
        JOptionPane.showMessageDialog(this, message, "Order rejected", JOptionPane.ERROR_MESSAGE);
    }
}

package FrameworksAndDrivers.View;

import ApplicationBusinessRules.UpdatePortfolioCash.CashOperation;
import InterfaceAdapter.Controller.UpdateCashController;
import InterfaceAdapter.ViewModel.UpdateCashState;
import InterfaceAdapter.ViewModel.UpdateCashViewModel;

import javax.swing.*;

import java.awt.*;
import java.math.BigDecimal;
import java.util.UUID;

/* Class Overview:
"Add Cash" DIALOG. Asks for an amount, calls the controller, then reports the result.
The use case is a quick local save, so it runs on the Swing thread and the result is
read from the view model straight after the call (same approach as the order panels).
*/
public class UpdateCashView {

    private final UpdateCashController controller;
    private final UpdateCashViewModel viewModel;

    public UpdateCashView(UpdateCashController controller, UpdateCashViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
    }

    /**
     * onSuccess runs after a successful deposit, so the caller can refresh its numbers.
     */
    public void show(Component parent, UUID portfolioId, Runnable onSuccess, CashOperation operation) {
        String action = operation == CashOperation.DEPOSIT
                ? "Deposit"
                : "Withdraw";
        if (portfolioId == null) {
            JOptionPane.showMessageDialog(parent, "No portfolio selected.",
                    "Add Cash", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField amountField = new JTextField("0.00", 12);
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.add(new JLabel("Amount to " + action.toLowerCase() + " ($):"));
        panel.add(amountField);

        int result = JOptionPane.showConfirmDialog(parent, panel, action + " Cash",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Enter a valid number.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (operation == CashOperation.DEPOSIT) {
            controller.addCash(portfolioId, amount);
        } else {
            controller.withdrawCash(portfolioId, amount);
        }

        UpdateCashState state = viewModel.getState();
        if (state.isSuccess()) {
            JOptionPane.showMessageDialog(parent,
                    state.getMessage() + "\nCash balance: " + state.getNewCashBalanceText()
                            + "\nPortfolio value: " + state.getNewPortfolioValueText(),
                    "Cash Added", JOptionPane.INFORMATION_MESSAGE);
            if (onSuccess != null) {
                onSuccess.run();
            }
        } else {
            JOptionPane.showMessageDialog(parent, state.getErrorMessage(),
                    "Could Not Add Cash", JOptionPane.ERROR_MESSAGE);
        }
    }
}
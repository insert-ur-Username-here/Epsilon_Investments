package InterfaceAdapter.Controller;

import ApplicationBusinessRules.UpdatePortfolioCash.UpdatePortfolioCashInputBoundary;
import ApplicationBusinessRules.UpdatePortfolioCash.UpdatePortfolioCashInputData;
import ApplicationBusinessRules.UpdatePortfolioCash.CashOperation;

import java.math.BigDecimal;
import java.util.UUID;

public class UpdateCashController {

    private final UpdatePortfolioCashInputBoundary interactor;

    public UpdateCashController(UpdatePortfolioCashInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void addCash(UUID portfolioId, BigDecimal amount) {
        interactor.execute(new UpdatePortfolioCashInputData(
                portfolioId, amount, CashOperation.DEPOSIT
        ));
    }

    public void withdrawCash(UUID portfolioId, BigDecimal amount) {
        interactor.execute(new UpdatePortfolioCashInputData(
                portfolioId, amount, CashOperation.WITHDRAWAL
        ));
    }
}
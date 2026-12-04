package InterfaceAdapter.Presenter;

import ApplicationBusinessRules.UpdatePortfolioCash.UpdatePortfolioCashOutputBoundary;
import ApplicationBusinessRules.UpdatePortfolioCash.UpdatePortfolioCashOutputData;
import InterfaceAdapter.ViewModel.UpdateCashState;
import InterfaceAdapter.ViewModel.UpdateCashViewModel;

public class UpdateCashPresenter implements UpdatePortfolioCashOutputBoundary {

    private final UpdateCashViewModel viewModel;

    public UpdateCashPresenter(UpdateCashViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(UpdatePortfolioCashOutputData data) {
        UpdateCashState state = new UpdateCashState();
        state.setSuccess(true);
        state.setMessage(String.format("Added $%,.2f to %s",
                data.getAmountAdded(), data.getPortfolioName()));
        state.setNewCashBalanceText(String.format("$%,.2f", data.getNewCashBalance()));
        state.setNewPortfolioValueText(String.format("$%,.2f", data.getNewPortfolioValue()));
        viewModel.setState(state);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        UpdateCashState state = new UpdateCashState();
        state.setSuccess(false);
        state.setErrorMessage(errorMessage == null ? "Something went wrong." : errorMessage);
        viewModel.setState(state);
    }
}
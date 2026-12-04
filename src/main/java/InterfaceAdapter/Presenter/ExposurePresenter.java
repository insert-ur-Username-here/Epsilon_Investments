package InterfaceAdapter.Presenter;

import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityOutputBoundary;
import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityOutputData;
import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityOutputData.ExposureRow;
import InterfaceAdapter.ViewModel.ExposureState;
import InterfaceAdapter.ViewModel.ExposureState.ExposureRowView;
import InterfaceAdapter.ViewModel.ExposureViewModel;

import java.util.ArrayList;
import java.util.List;

public class ExposurePresenter implements CheckExposureBySecurityOutputBoundary {

    private final ExposureViewModel viewModel;

    public ExposurePresenter(ExposureViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CheckExposureBySecurityOutputData data) {
        ExposureState state = new ExposureState();
        state.setPortfolioName(data.getPortfolioName());
        state.setTotalValueText(String.format("$%,.2f", data.getTotalValue()));
        state.setCashText(String.format("$%,.2f", data.getCashBalance()));
        state.setCashPercentText(String.format("%.2f%%", data.getCashPercent()));

        List<ExposureRowView> rows = new ArrayList<>();
        for (ExposureRow row : data.getRows()) {
            rows.add(new ExposureRowView(
                    row.getSymbol(),
                    row.getSide().name(),
                    String.valueOf(row.getQuantity()),
                    String.format("$%,.2f", row.getPrice()),
                    String.format("$%,.2f", row.getMarketValue()),
                    String.format("%.2f%%", row.getPercentOfPortfolio())
            ));
        }
        state.setRows(rows);
        viewModel.setState(state);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        ExposureState state = new ExposureState();
        state.setErrorMessage(errorMessage == null ? "Something went wrong." : errorMessage);
        viewModel.setState(state);
    }
}
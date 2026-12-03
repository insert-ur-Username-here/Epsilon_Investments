package InterfaceAdapter.Presenter;

import ApplicationBusinessRules.OutputBoundary.LoadChartOutputBoundary;
import ApplicationBusinessRules.OutputBoundary.LoadChartOutputData;
import InterfaceAdapter.ViewModel.ChartState;
import InterfaceAdapter.ViewModel.ChartViewModel;

public class LoadChartPresenter implements LoadChartOutputBoundary {
    private final ChartViewModel viewModel;

    public LoadChartPresenter(ChartViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(LoadChartOutputData data) {
        viewModel.setState(ChartStateMapper.toState(
                data.getTimeFrame(), data.getCandles(), data.getQuote(),
                data.getIndicators(), data.getPositions()));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String message) {
        // Keep whatever chart is already showing, add the message
        viewModel.getState().setErrorMessage(message);
        viewModel.firePropertyChanged();
    }

}

package InterfaceAdapter.Presenter;

import ApplicationBusinessRules.OutputBoundary.ExitChartOutputBoundary;
import InterfaceAdapter.ViewModel.ChartState;
import InterfaceAdapter.ViewModel.ChartViewModel;

public class ExitChartPresenter implements ExitChartOutputBoundary {
    private final ChartViewModel chartViewModel;

    public ExitChartPresenter(ChartViewModel chartViewModel) {
        this.chartViewModel = chartViewModel;
    }

    @Override
    public void prepareSuccessView() {
        chartViewModel.setState(new ChartState());
        chartViewModel.firePropertyChanged();
    }
}

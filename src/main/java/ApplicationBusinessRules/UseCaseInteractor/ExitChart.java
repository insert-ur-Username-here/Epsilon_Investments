package ApplicationBusinessRules.UseCaseInteractor;

import ApplicationBusinessRules.DataAccessInterface.ChartSessionRepository;
import ApplicationBusinessRules.InputBoundary.ExitChartInputBoundary;
import ApplicationBusinessRules.OutputBoundary.ExitChartOutputBoundary;

/* Class Overview:
When leaving the active chart, it forgets the active chart. Safe to call with nothing loaded or twice.
 */
public class ExitChart implements ExitChartInputBoundary {
    private final ChartSessionRepository sessions;
    private final ExitChartOutputBoundary presenter;

    public ExitChart(ChartSessionRepository sessions, ExitChartOutputBoundary presenter) {
        this.sessions = sessions;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        sessions.clear();
        presenter.prepareSuccessView();
    }
}
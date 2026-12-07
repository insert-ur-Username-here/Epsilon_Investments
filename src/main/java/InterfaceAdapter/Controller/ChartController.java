package InterfaceAdapter.Controller;

import ApplicationBusinessRules.InputBoundary.ExitChartInputBoundary;
import ApplicationBusinessRules.InputBoundary.LoadChartInputBoundary;
import ApplicationBusinessRules.InputData.IndicatorSpec;
import ApplicationBusinessRules.InputData.LoadChartInputData;
import Entities.TimeFrame;

import java.util.List;

public class ChartController {
    private final LoadChartInputBoundary loadChart;
    private final ExitChartInputBoundary exitChart;

    public ChartController(LoadChartInputBoundary loadChart, ExitChartInputBoundary exitChart) {
        this.loadChart = loadChart;
        this.exitChart = exitChart;
    }

    /**
     * Blocking (network calls): the view should run this off the UI thread.
     */
    public void load(String symbol, TimeFrame timeFrame, int candleCount, List<IndicatorSpec> indicators) {
        loadChart.execute(new LoadChartInputData(symbol, timeFrame, candleCount, indicators));
    }

    public void exit() {
        exitChart.execute();
    }
}

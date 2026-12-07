package ApplicationBusinessRules.OutputBoundary;

import ApplicationBusinessRules.OutputData.LoadChartOutputData;

public interface LoadChartOutputBoundary {
    void prepareSuccessView(LoadChartOutputData data);

    void prepareFailView(String message);
}
package ApplicationBusinessRules.OutputBoundary;

import ApplicationBusinessRules.OutputData.RefreshLiveChartOutputData;

public interface RefreshLiveChartOutputBoundary {
    void prepareSuccessView(RefreshLiveChartOutputData data);

    void prepareFailView(String message);
}

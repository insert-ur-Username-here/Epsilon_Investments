package ApplicationBusinessRules.OutputBoundary;

import ApplicationBusinessRules.OutputData.ChangeTimeFrameOutputData;

public interface ChangeTimeFrameOutputBoundary {
    void prepareSuccessView(ChangeTimeFrameOutputData data);

    void prepareFailView(String message);

}


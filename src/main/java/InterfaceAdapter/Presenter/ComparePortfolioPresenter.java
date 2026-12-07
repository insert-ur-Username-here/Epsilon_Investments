package InterfaceAdapter.Presenter;

import ApplicationBusinessRules.ComparePortfolio.ComparePortfolioOutputBoundary;
import ApplicationBusinessRules.ComparePortfolio.ComparePortfolioOutputData;
import ApplicationBusinessRules.ComparePortfolio.PortfolioMetricResult;
import InterfaceAdapter.ViewModel.ComparePortfolioViewModel;
import InterfaceAdapter.ViewModel.ComparisonRowViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ComparePortfolioPresenter
        implements ComparePortfolioOutputBoundary {

    private final ComparePortfolioViewModel viewModel;

    public ComparePortfolioPresenter(ComparePortfolioViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ComparePortfolioOutputData outputData) {

        viewModel.setSuccess(true);
        viewModel.setMessage("Comparison completed successfully.");
        viewModel.setMetric(outputData.getMetric().name());
        viewModel.setStartDate(outputData.getStartDate());
        viewModel.setEndDate(outputData.getEndDate());
        List<ComparisonRowViewModel> rows = new ArrayList<>();

        for (PortfolioMetricResult result : outputData.getResults()) {

            // Convert decimal return/alpha into percentage
            BigDecimal value = result.getMetricValue();
            String formattedValue = outputData.getMetric().isPercentage()
                    ? value.movePointRight(2).setScale(2, RoundingMode.HALF_UP) + "%"
                    : value.setScale(2, RoundingMode.HALF_UP).toString();

            rows.add(
                    new ComparisonRowViewModel(
                            result.getPortfolioId(),
                            result.getPortfolioName(),
                            formattedValue
                    )
            );
        }
        viewModel.setResults(rows);
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setSuccess(false);
        viewModel.setMessage(errorMessage);
        viewModel.setResults(Collections.emptyList());
    }
}
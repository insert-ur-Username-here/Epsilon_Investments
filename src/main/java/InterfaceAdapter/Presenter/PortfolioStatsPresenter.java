
package InterfaceAdapter.Presenter;

import ApplicationBusinessRules.CheckPortfolioStatsByTime.CheckPortfolioStatsByTimeOutputBoundary;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.CheckPortfolioStatsByTimeOutputData;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.StatsTimeRange;
import InterfaceAdapter.ViewModel.PortfolioStatsState;
import InterfaceAdapter.ViewModel.PortfolioStatsViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PortfolioStatsPresenter implements CheckPortfolioStatsByTimeOutputBoundary {

    private final PortfolioStatsViewModel viewModel;

    public PortfolioStatsPresenter(PortfolioStatsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CheckPortfolioStatsByTimeOutputData data) {
        PortfolioStatsState state = new PortfolioStatsState();

        state.setPortfolioName(data.getPortfolioName());
        state.setRangeLabel(label(data.getRange()));

        state.setDateRangeText(
                data.getStartDate() == null
                        ? "No performance history yet"
                        : data.getStartDate() + " to " + data.getEndDate()
        );

        state.setStartValueText(
                data.getStartDate() == null
                        ? "--"
                        : String.format("$%,.2f", data.getStartValue())
        );

        state.setEndValueText(
                data.getEndDate() == null
                        ? "--"
                        : String.format("$%,.2f", data.getEndValue())
        );

        state.setProfitLossText(String.format(
                "%s$%,.2f",
                data.getProfitLoss().signum() < 0 ? "-" : "+",
                data.getProfitLoss().abs()
        ));

        state.setPercentReturnText(
                String.format("%+.2f%%", data.getPercentReturn())
        );

        state.setChangeSign(data.getProfitLoss().signum());

        state.setCashBalanceText(
                String.format("$%,.2f", data.getCashBalance())
        );

        // Forward the presentation-ready transaction history.
        state.setTransactions(data.getTransactions());

        List<Double> values = new ArrayList<>();
        for (BigDecimal value : data.getValues()) {
            values.add(value.doubleValue());
        }

        state.setDates(new ArrayList<>(data.getDates()));
        state.setValues(values);

        viewModel.setState(state);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        PortfolioStatsState state = new PortfolioStatsState();
        state.setErrorMessage(
                errorMessage == null ? "Something went wrong." : errorMessage
        );
        viewModel.setState(state);
    }

    private static String label(StatsTimeRange range) {
        switch (range) {
            case DAY:
                return "1D";
            case WEEK:
                return "1W";
            case MONTH:
                return "1M";
            case SIX_MONTHS:
                return "6M";
            case YTD:
                return "YTD";
            case YEAR:
                return "1Y";
            case FIVE_YEARS:
                return "5Y";
            default:
                return range.name();
        }
    }
}

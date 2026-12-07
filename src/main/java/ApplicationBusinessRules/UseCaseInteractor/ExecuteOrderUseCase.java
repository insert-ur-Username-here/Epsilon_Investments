
package ApplicationBusinessRules.UseCaseInteractor;

import ApplicationBusinessRules.InputBoundary.ExecuteOrderInputBoundary;
import ApplicationBusinessRules.InputData.ExecuteOrderInputData;
import ApplicationBusinessRules.OutputBoundary.ExecuteOrderOutputBoundary;
import ApplicationBusinessRules.OutputData.ExecuteOrderOutputData;

import ApplicationBusinessRules.DataAccessInterface.PortfolioGetSetDataAccessInterface;
import ApplicationBusinessRules.DataAccessInterface.StockDataAccessInterface;

import Entities.Order;
import Entities.Portfolio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExecuteOrderUseCase implements ExecuteOrderInputBoundary {

    private final ExecuteOrderOutputBoundary presenter;

    // In-memory active portfolio
    private final PortfolioGetSetDataAccessInterface portfolioDataAccessInterface;

    // Persistent portfolio storage
    private final ApplicationBusinessRules.PortfolioDataAccessInterface portfolioStorage;

    private final StockDataAccessInterface stockDataAccessInterface;

    public ExecuteOrderUseCase(
            ExecuteOrderOutputBoundary presenter,
            PortfolioGetSetDataAccessInterface portfolioDataAccessInterface,
            ApplicationBusinessRules.PortfolioDataAccessInterface portfolioStorage,
            StockDataAccessInterface stockDataAccessInterface
    ) {
        this.presenter = presenter;
        this.portfolioDataAccessInterface = portfolioDataAccessInterface;
        this.portfolioStorage = portfolioStorage;
        this.stockDataAccessInterface = stockDataAccessInterface;
    }

    @Override
    public void execute(ExecuteOrderInputData inputData) {

        Portfolio activePortfolio =
                portfolioDataAccessInterface.getPortfolio();

        if (activePortfolio == null) {
            return;
        }

        Portfolio portfolio = activePortfolio.copy();

        List<ExecuteOrderOutputData.Fill> fills = new ArrayList<>();

        for (Order order : portfolio.getOrders()) {

            if (order.isFilled()) {
                continue;
            }

            BigDecimal marketPrice =
                    stockDataAccessInterface.getStockPrice(order.getCompany());

            portfolio.tryFillOrder(order, marketPrice).ifPresent(transaction -> {

                fills.add(
                        new ExecuteOrderOutputData.Fill(
                                transaction.getCompany(),
                                transaction.getBuyOrSell(),
                                transaction.getFilledQuantity(),
                                transaction.getExecutionPrice()
                        )
                );
            });
        }

        if (!fills.isEmpty()) {

            // Update active in-memory portfolio
            portfolioDataAccessInterface.setPortfolio(portfolio);

            // Persist updated portfolio
            portfolioStorage.save(portfolio);
        }

        ExecuteOrderOutputData outputData =
                new ExecuteOrderOutputData(
                        fills,
                        portfolio.getCashBalance()
                );

        presenter.present(outputData);
    }
}

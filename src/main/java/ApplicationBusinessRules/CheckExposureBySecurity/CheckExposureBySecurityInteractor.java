package ApplicationBusinessRules.CheckExposureBySecurity;

import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityOutputData.ExposureRow;
import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.PortfolioDataAccessInterface;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;
import Entities.Portfolio;
import Entities.Position;
import Entities.PositionSide;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public class CheckExposureBySecurityInteractor implements CheckExposureBySecurityInputBoundary {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final PortfolioDataAccessInterface portfolioDataAccess;
    private final MarketDataGateway marketData;
    private final CheckExposureBySecurityOutputBoundary outputBoundary;

    public CheckExposureBySecurityInteractor(
            PortfolioDataAccessInterface portfolioDataAccess,
            MarketDataGateway marketData,
            CheckExposureBySecurityOutputBoundary outputBoundary
    ) {
        this.portfolioDataAccess = Objects.requireNonNull(portfolioDataAccess);
        this.marketData = Objects.requireNonNull(marketData);
        this.outputBoundary = Objects.requireNonNull(outputBoundary);
    }

    @Override
    public void execute(CheckExposureBySecurityInputData inputData) {
        try {
            if (inputData == null) {
                throw new IllegalArgumentException("Exposure input cannot be null.");
            }
            UUID portfolioId = Objects.requireNonNull(
                    inputData.getPortfolioId(), "Portfolio ID cannot be null.");
            Portfolio portfolio = portfolioDataAccess.findById(portfolioId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Portfolio not found: " + portfolioId));

            // Price every position (even filtered-out ones, since the total needs them)
            Map<String, BigDecimal> prices = new HashMap<>();
            Map<String, BigDecimal> values = new HashMap<>();
            BigDecimal positionsTotal = BigDecimal.ZERO;

            for (Position position : portfolio.getPositions().values()) {
                BigDecimal price = BigDecimal.valueOf(
                        marketData.getQuote(position.getSymbol()).getPrice());
                BigDecimal value = price.multiply(BigDecimal.valueOf(position.getQuantity()));
                if (position.getSide() == PositionSide.SHORT) {
                    value = value.negate();
                }
                prices.put(position.getSymbol(), price);
                values.put(position.getSymbol(), value);
                positionsTotal = positionsTotal.add(value);
            }

            BigDecimal cash = portfolio.getCashBalance();
            BigDecimal totalValue = cash.add(positionsTotal);

            // Search filter (blank = everything)
            String query = inputData.getSearchQuery() == null
                    ? "" : inputData.getSearchQuery().trim().toUpperCase();

            List<ExposureRow> rows = new ArrayList<>();
            for (Position position : portfolio.getPositions().values()) {
                if (!position.getSymbol().contains(query)) {
                    continue;
                }
                BigDecimal value = values.get(position.getSymbol());
                rows.add(new ExposureRow(
                        position.getSymbol(),
                        position.getSide(),
                        position.getQuantity(),
                        prices.get(position.getSymbol()),
                        value,
                        percentOf(value, totalValue)
                ));
            }
            rows.sort(Comparator.comparing(ExposureRow::getSymbol));

            outputBoundary.prepareSuccessView(new CheckExposureBySecurityOutputData(
                    portfolio.getPortfolioName(),
                    totalValue,
                    cash,
                    percentOf(cash, totalValue),
                    rows
            ));
        } catch (MarketDataException | IllegalArgumentException | NullPointerException e) {
            // MarketDataException messages are already written for the user
            outputBoundary.prepareFailView(e.getMessage());
        }
    }

    private BigDecimal percentOf(BigDecimal part, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return part.divide(total, MathContext.DECIMAL128).multiply(HUNDRED);
    }
}
package ApplicationBusinessRules.CheckExposureBySecurity;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityOutputData.ExposureRow;
import Entities.Portfolio;
import Entities.Position;
import Entities.PositionSide;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public class CheckExposureBySecurityInteractor implements CheckExposureBySecurityInputBoundary {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private final PortfolioDataAccessInterface portfolioDataAccess;
    private final CurrentPriceInterface priceGateway;
    private final CheckExposureBySecurityOutputBoundary outputBoundary;

    public CheckExposureBySecurityInteractor(
            PortfolioDataAccessInterface portfolioDataAccess,
            CurrentPriceInterface priceGateway,
            CheckExposureBySecurityOutputBoundary outputBoundary
    ) {
        this.portfolioDataAccess = Objects.requireNonNull(portfolioDataAccess);
        this.priceGateway = Objects.requireNonNull(priceGateway);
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

            // Price every position (including filtered out for time)
            Map<String, BigDecimal> prices = new HashMap<>();
            Map<String, BigDecimal> values = new HashMap<>();
            BigDecimal positionsTotal = BigDecimal.ZERO;

            for (Position position : portfolio.getPositions().values()) {
                double rawPrice = priceGateway.getCurrentPrice(position.getSymbol());
                if (!(rawPrice > 0) || Double.isInfinite(rawPrice)) {
                    throw new IllegalArgumentException(
                            "No valid price available for " + position.getSymbol() + ".");
                }
                BigDecimal price = BigDecimal.valueOf(rawPrice);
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
        } catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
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
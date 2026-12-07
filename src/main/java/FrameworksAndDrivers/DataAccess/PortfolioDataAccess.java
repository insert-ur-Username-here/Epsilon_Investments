package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import Entities.Portfolio;

import java.util.*;

public class PortfolioDataAccess implements PortfolioDataAccessInterface {
    private final Map<UUID, Portfolio> portfolios = new LinkedHashMap<>();

    @Override
    public void save(Portfolio portfolio) {
        portfolios.put(portfolio.getPortfolioId(), portfolio);
    }

    @Override
    public void delete(UUID portfolioUUID) {
        portfolios.remove(portfolioUUID);
    }

    @Override
    public Optional<Portfolio> findById(UUID portfolioId) {
        return Optional.ofNullable(portfolios.get(portfolioId));
    }

    @Override
    public List<Portfolio> findAll() {
        return List.copyOf(portfolios.values());
    }
}

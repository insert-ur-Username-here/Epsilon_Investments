package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.PortfolioDataAccessInterface;
import ApplicationBusinessRules.DataAccessInterface.PositionGateway;
import Entities.Portfolio;
import Entities.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/* Class Overview:
Gives the chart the user's current positions in one symbol, read from the portfolio storage.
By default it looks across ALL portfolios; pass a Supplier of the selected portfolio's id to
show only that one (the supplier returning null means "all").
Positions are matched by their own normalized symbol, not by the map key, so a position stored
under a differently-cased key is still found.
 */
public class PortfolioPositionGateway implements PositionGateway {

    private final PortfolioDataAccessInterface portfolios;
    private final Supplier<UUID> selectedPortfolio;

    public PortfolioPositionGateway(PortfolioDataAccessInterface portfolios) {
        this(portfolios, () -> null);
    }

    public PortfolioPositionGateway(PortfolioDataAccessInterface portfolios,
                                    Supplier<UUID> selectedPortfolio) {
        if (portfolios == null || selectedPortfolio == null) {
            throw new IllegalArgumentException("Portfolio storage and selection are required");
        }
        this.portfolios = portfolios;
        this.selectedPortfolio = selectedPortfolio;
    }

    @Override
    public List<Position> getPositions(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return List.of();
        }
        String s = symbol.trim().toUpperCase();

        List<Portfolio> toSearch = new ArrayList<>();
        UUID selected = selectedPortfolio.get();
        if (selected == null) {
            toSearch.addAll(portfolios.findAll());
        } else {
            Optional<Portfolio> one = portfolios.findById(selected);
            one.ifPresent(toSearch::add);
        }

        List<Position> found = new ArrayList<>();
        for (Portfolio portfolio : toSearch) {
            for (Position position : portfolio.getPositions().values()) {
                if (s.equals(position.getSymbol())) {
                    found.add(position);
                }
            }
        }
        return found;
    }
}
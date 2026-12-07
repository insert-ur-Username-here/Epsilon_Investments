package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.PortfolioGetSetDataAccessInterface;
import Entities.Portfolio;

import java.math.BigDecimal;

public class SussyPortfolio implements PortfolioGetSetDataAccessInterface {

    private Portfolio sussyPortfolio = new Portfolio("sussy portfolio", BigDecimal.valueOf(9999));

    @Override
    public Portfolio getPortfolio() {
        return sussyPortfolio;
    }

    @Override
    public void setPortfolio(Portfolio sussierPortfolio) {
        this.sussyPortfolio = sussierPortfolio;
    }
}

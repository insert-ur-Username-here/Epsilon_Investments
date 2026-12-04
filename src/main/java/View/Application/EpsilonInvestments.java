package View.Application;

import ApplicationBusinessRules.UseCaseInteractor.LimitOrderUseCase;
import ApplicationBusinessRules.UseCaseInteractor.MarketOrderUseCase;
import FrameworksAndDrivers.DataAccess.SussyPortfolio;
import FrameworksAndDrivers.DataAccess.SussyStock;
import FrameworksAndDrivers.Database.PortfolioDataStorage;
import FrameworksAndDrivers.View.*;
import InterfaceAdapter.Controller.LimitOrderController;
import InterfaceAdapter.Controller.MarketOrderController;
import InterfaceAdapter.Presenter.LimitOrderPresenter;
import InterfaceAdapter.Presenter.MarketOrderPresenter;
import InterfaceAdapter.ViewModel.OrderViewModel;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;

public class EpsilonInvestments {

    final private int width = 1200;
    final private int height = 800;

    public void start() {
        // JFrame
        JFrame myFrame = new JFrame();
        myFrame.setLayout(null);
        myFrame.getContentPane().setLayout(null);

        // Size
        myFrame.setResizable(false);
        myFrame.setPreferredSize(new Dimension(width, height));

        // Packing the Frame
        myFrame.pack();

        // Setting everything up
        OrderViewModel orderViewModel = new OrderViewModel();

        MarketOrderPresenter marketOrderPresenter = new MarketOrderPresenter(orderViewModel);
        LimitOrderPresenter limitOrderPresenter = new LimitOrderPresenter(orderViewModel);

        SussyPortfolio portfolioDataAccess = new SussyPortfolio();
        MarketOrderUseCase marketOrderUseCase = new MarketOrderUseCase(marketOrderPresenter, portfolioDataAccess, new SussyStock());
        LimitOrderUseCase limitOrderUseCase = new LimitOrderUseCase(limitOrderPresenter, portfolioDataAccess);

        MarketOrderController marketOrderController = new MarketOrderController(marketOrderUseCase);
        LimitOrderController limitOrderController = new LimitOrderController(limitOrderUseCase);

        ViewInterface orderView = new OrderView(marketOrderController, limitOrderController, orderViewModel);

        // Storage
        PortfolioDataStorage storage = new PortfolioDataStorage(Path.of("data", "portfolios.json"));

        // Set everything visible (why did you guys forget this)
        myFrame.setVisible(true);
    }

    // To be continued, more parameters to be added if needed and calls to the appropriate Navigator objects
    public void handleNavigate(Page page, String symbol) {
        if (page == null) {
            return;
        }

        if (page == Page.SEARCH || page == Page.NEWS) {
            SearcherNavigator searcherNavigator = new SearcherNavigator();
            searcherNavigator.navigateTo(page, symbol);
        } else if (page == Page.PORTFOLIO) {
            // TODO
        } else if (page == Page.STOCKS) {
            // TODO
        } else if (page == Page.MANAGE) {
            // TODO
        } else if (page == Page.TRANSACTIONS) {
            // TODO
        }
    }
}

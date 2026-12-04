package View.Application;

import ApplicationBusinessRules.CreatePortfolio.CreatePortfolioInteractor;
import ApplicationBusinessRules.DataAccessInterface.PortfolioDataAccessInterface;
import ApplicationBusinessRules.DataAccessInterface.StockDataAccessInterface;
import ApplicationBusinessRules.DeletePortfolio.DeletePortfolioInteractor;
import ApplicationBusinessRules.UseCaseInteractor.ExecuteOrderUseCase;
import Entities.Portfolio;
import FrameworksAndDrivers.DataAccess.PortfolioDataAccess;
import FrameworksAndDrivers.DataAccess.SussyPortfolio;
import FrameworksAndDrivers.DataAccess.SussyStock;
import FrameworksAndDrivers.View.ExecuteOrderView;
import FrameworksAndDrivers.View.MenuView;
import FrameworksAndDrivers.View.Page;
import FrameworksAndDrivers.View.SearcherNavigator;
import FrameworksAndDrivers.View.StartView;
import InterfaceAdapter.Controller.CreatePortfolioController;
import InterfaceAdapter.Controller.DeletePortfolioController;
import InterfaceAdapter.Controller.ExecuteOrderController;
import InterfaceAdapter.Presenter.CreatePortfolioPresenter;
import InterfaceAdapter.Presenter.DeletePortfolioPresenter;
import InterfaceAdapter.Presenter.ExecuteOrderPresenter;
import InterfaceAdapter.ViewModel.CreatePortfolioViewModel;
import InterfaceAdapter.ViewModel.DeletePortfolioViewModel;
import InterfaceAdapter.ViewModel.ExecuteOrderViewModel;
import ApplicationBusinessRules.DataAccessInterface.ChartSessionRepository;
import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.DataAccessInterface.PositionGateway;
import ApplicationBusinessRules.InputBoundary.ExitChartInputBoundary;
import ApplicationBusinessRules.InputBoundary.LoadChartInputBoundary;
import ApplicationBusinessRules.UseCaseInteractor.ExitChart;
import ApplicationBusinessRules.UseCaseInteractor.LimitOrderUseCase;
import ApplicationBusinessRules.UseCaseInteractor.LoadChart;
import ApplicationBusinessRules.UseCaseInteractor.MarketOrderUseCase;
import FrameworksAndDrivers.DataAccess.FakeMarketDataGateway;
import FrameworksAndDrivers.DataAccess.FakePositionGateway;
import FrameworksAndDrivers.DataAccess.InMemoryChartSessionRepository;
import FrameworksAndDrivers.DataAccess.SussyPortfolio;
import FrameworksAndDrivers.DataAccess.SussyStock;
import FrameworksAndDrivers.View.ChartView;
import FrameworksAndDrivers.View.OrderView;
import FrameworksAndDrivers.View.ViewInterface;
import InterfaceAdapter.Controller.ChartController;
import Entities.PortfolioSnapshot;
import FrameworksAndDrivers.DataAccess.SussyPortfolio;
import FrameworksAndDrivers.DataAccess.SussyStock;
import FrameworksAndDrivers.Database.PortfolioDataStorage;
import FrameworksAndDrivers.View.Components.AppScreen;
import FrameworksAndDrivers.View.Components.SidebarPanel;
import java.util.List;
import FrameworksAndDrivers.View.*;
import InterfaceAdapter.Controller.LimitOrderController;
import InterfaceAdapter.Controller.MarketOrderController;
import InterfaceAdapter.Presenter.ExitChartPresenter;
import InterfaceAdapter.Presenter.LimitOrderPresenter;
import InterfaceAdapter.Presenter.LoadChartPresenter;
import InterfaceAdapter.Presenter.MarketOrderPresenter;
import InterfaceAdapter.ViewModel.ChartViewModel;
import InterfaceAdapter.ViewModel.OrderViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class EpsilonInvestments {

    final private int width = 1200;
    final private int height = 800;

    public void start()
    {
        start(new SussyPortfolio(), new SussyStock());
    }

    public JFrame start(PortfolioDataAccessInterface portfolioDataAccess, StockDataAccessInterface stockDataAccess)
    {
        // JFrame
        JFrame myFrame = new JFrame();
        myFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        myFrame.setLayout(null);
        myFrame.getContentPane().setLayout(null);

        // Size
        myFrame.setResizable(false);
        myFrame.setPreferredSize(new Dimension(width, height));

        // Packing the Frame
        myFrame.pack();

        PortfolioDataAccess portfolioRepository = new PortfolioDataAccess();

        CreatePortfolioViewModel createPortfolioViewModel = new CreatePortfolioViewModel();
        DeletePortfolioViewModel deletePortfolioViewModel = new DeletePortfolioViewModel();
        CreatePortfolioInteractor createPortfolioInteractor = new CreatePortfolioInteractor(portfolioRepository, new CreatePortfolioPresenter(createPortfolioViewModel));
        DeletePortfolioInteractor deletePortfolioInteractor = new DeletePortfolioInteractor(portfolioRepository, new DeletePortfolioPresenter(deletePortfolioViewModel));
        CreatePortfolioController createPortfolioController = new CreatePortfolioController(createPortfolioInteractor);
        DeletePortfolioController deletePortfolioController = new DeletePortfolioController(deletePortfolioInteractor);
        StartView startView = new StartView(createPortfolioController, deletePortfolioController, createPortfolioViewModel, deletePortfolioViewModel);
        Portfolio initialPortfolio = portfolioDataAccess.getPortfolio();
        if (initialPortfolio != null) {
            portfolioRepository.save(initialPortfolio);
            startView.setPortfolios(List.of(new StartView.PortfolioItem(initialPortfolio.getPortfolioId(),
                    initialPortfolio.getPortfolioName(), initialPortfolio.getPortfolioValue())));
        }

        // Execute Order Use Case
        ExecuteOrderViewModel executeOrderViewModel = new ExecuteOrderViewModel();
        ExecuteOrderPresenter executeOrderPresenter = new ExecuteOrderPresenter(executeOrderViewModel);
        ExecuteOrderUseCase executeOrderUseCase = new ExecuteOrderUseCase(executeOrderPresenter, portfolioDataAccess, stockDataAccess);
        ExecuteOrderController executeOrderController = new ExecuteOrderController(executeOrderUseCase);
        ExecuteOrderView executeOrderView = new ExecuteOrderView(myFrame, executeOrderViewModel);

        Timer orderTimer = new Timer(1000, e ->
        {
            executeOrderController.execute();
            executeOrderView.showExecutedOrders();
        });
        myFrame.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent event)
            {
                orderTimer.stop();
            }
        });

        MenuView menuView = new MenuView();
        menuView.setBackListener(e ->
        {
            orderTimer.stop();
            portfolioRepository.save(portfolioDataAccess.getPortfolio());
            startView.draw(myFrame);
        });
        menuView.setPortfolioListener(e -> myFrame.getContentPane().removeAll());
        menuView.setStocksListener(e -> myFrame.getContentPane().removeAll());
        menuView.setNewsListener(e ->
        {
            SearcherNavigator searcherNavigator = new SearcherNavigator();
            searcherNavigator.navigateTo(Page.NEWS, "");
        });

        startView.setOpenPortfolioListener(e ->
        {
            Portfolio selectedPortfolio = portfolioRepository.findById(startView.getSelectedPortfolioId()).orElse(null);
            if (selectedPortfolio == null)
            {
                return;
            }

            portfolioDataAccess.setPortfolio(selectedPortfolio);
            myFrame.getContentPane().removeAll();
            menuView.draw(myFrame);
            orderTimer.start();
        });

        startView.draw(myFrame);

        // Drawing the Frame
        myFrame.setVisible(true);
        return myFrame;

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

    // Helper
    private static Page toPage(AppScreen screen) {
        switch (screen) {
            case PORTFOLIO: return Page.PORTFOLIO;
            case STOCKS:    return Page.STOCKS;
            case NEWS:      return Page.NEWS;
            case SEARCH:    return Page.SEARCH;
            case MANAGE:    return Page.MANAGE;
            default:        return null;   // handleNavigate ignores null
        }
    }
}

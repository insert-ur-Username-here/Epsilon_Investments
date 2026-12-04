package View.Application;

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
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class EpsilonInvestments {

    final private int width = 1200;
    final private int height = 800;

    private JFrame myFrame;
    private ViewInterface orderView; // TODO:

    public void start() {
        JFrame myFrame = new JFrame("Epsilon Investments");
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setPreferredSize(new Dimension(width, height));
        myFrame.setResizable(false);

        // First screen
        SidebarPanel sidebar = new SidebarPanel(
                AppScreen.PORTFOLIO,
                screen -> handleNavigate(toPage(screen), null));
        AccountView accountView = new AccountView(sidebar);
        accountView.draw(myFrame);
        accountView.draw(myFrame);

        myFrame.pack();
        myFrame.setLocationRelativeTo(null);
        myFrame.setVisible(true);

    private void buildOrders() {
        OrderViewModel orderViewModel = new OrderViewModel();

        MarketOrderPresenter marketOrderPresenter = new MarketOrderPresenter(orderViewModel);
        LimitOrderPresenter limitOrderPresenter = new LimitOrderPresenter(orderViewModel);

        SussyPortfolio portfolioDataAccess = new SussyPortfolio();
        MarketOrderUseCase marketOrderUseCase =
                new MarketOrderUseCase(marketOrderPresenter, portfolioDataAccess, new SussyStock());
        LimitOrderUseCase limitOrderUseCase =
                new LimitOrderUseCase(limitOrderPresenter, portfolioDataAccess);

        MarketOrderController marketOrderController = new MarketOrderController(marketOrderUseCase);
        LimitOrderController limitOrderController = new LimitOrderController(limitOrderUseCase);

        orderView = new OrderView(marketOrderController, limitOrderController, orderViewModel);
    }

    private void showChart() {
        ChartSessionRepository chartSessions = new InMemoryChartSessionRepository();
        MarketDataGateway market = new FakeMarketDataGateway(); // TODO: new FinnhubMarketData(Config.finnhubApiKey())
        PositionGateway positions = FakePositionGateway.sample(); // TODO: a portfolio-backed gateway
        ChartViewModel chartViewModel = new ChartViewModel();

        LoadChartInputBoundary loadChart =
                new LoadChart(market, chartSessions, new LoadChartPresenter(chartViewModel), positions);
        ExitChartInputBoundary exitChart =
                new ExitChart(chartSessions, new ExitChartPresenter(chartViewModel));
        ChartController chartController = new ChartController(loadChart, exitChart);

        ChartView chartView = new ChartView(chartController, chartViewModel,
                (page, symbol) -> JOptionPane.showMessageDialog(myFrame,
                        page + " isn't wired up yet."));

        myFrame.setContentPane(chartView);
        myFrame.revalidate();
        myFrame.repaint();

        // Storage
        PortfolioDataStorage storage =
                new PortfolioDataStorage(Path.of("data", "portfolios.json"));

        storage.findAll().stream().findFirst().ifPresent(portfolio -> {
            accountView.setPortfolioName(portfolio.getPortfolioName());
            accountView.setPortfolioValue(portfolio.getPortfolioValue());

            List<PortfolioSnapshot> history =
                    new ArrayList<>(portfolio.getDailySnapshots().values());

            accountView.setEquityHistory(history.stream()
                    .map(PortfolioSnapshot::getPortfolioValue)
                    .collect(Collectors.toList()));

            // Change since the first snapshot, excluding deposits and withdrawals
            BigDecimal change = BigDecimal.ZERO;
            for (int i = 1; i < history.size(); i++) {
                change = change.add(history.get(i).getDailyProfitLoss(history.get(i - 1)));
            }
            accountView.setTotalChange(change);
        });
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
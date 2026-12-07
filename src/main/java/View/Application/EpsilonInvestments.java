
package View.Application;

import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityInteractor;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.CheckPortfolioStatsByTimeInteractor;
import ApplicationBusinessRules.CreatePortfolio.CreatePortfolioInteractor;
import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.DataAccessInterface.StockDataAccessInterface;
import ApplicationBusinessRules.DeletePortfolio.DeletePortfolioInteractor;
import ApplicationBusinessRules.OutputBoundary.ExecuteOrderOutputBoundary;
import ApplicationBusinessRules.UpdatePortfolioCash.CashOperation;
import ApplicationBusinessRules.UpdatePortfolioCash.UpdatePortfolioCashInteractor;
import ApplicationBusinessRules.UseCaseInteractor.ExecuteOrderUseCase;

import Entities.Portfolio;

import FrameworksAndDrivers.DataAccess.FinnhubMarketData;
import FrameworksAndDrivers.DataAccess.SussyPortfolio;
import FrameworksAndDrivers.DataAccess.SussyStock;
import FrameworksAndDrivers.Database.PortfolioDataStorage;
import FrameworksAndDrivers.View.*;
import FrameworksAndDrivers.View.Components.AppScreen;

import InterfaceAdapter.Controller.*;
import InterfaceAdapter.Presenter.*;
import InterfaceAdapter.ViewModel.*;

import javax.swing.*;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.function.Consumer;

import static FrameworksAndDrivers.View.ChartView.toPage;

public class EpsilonInvestments {

    private final int width = 1200;
    private final int height = 800;

    public void start() {
        start(
                (ApplicationBusinessRules.DataAccessInterface.PortfolioDataAccessInterface)
                        new SussyPortfolio(),
                new SussyStock()
        );
    }

    public JFrame start(
            ApplicationBusinessRules.DataAccessInterface.PortfolioDataAccessInterface portfolioDataAccess,
            StockDataAccessInterface stockDataAccess
    ) {

        // --------------------------------------------------
        // JFrame
        // --------------------------------------------------

        JFrame myFrame = new JFrame();

        myFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        myFrame.setPreferredSize(new Dimension(width, height));
        myFrame.setResizable(false);
        myFrame.pack();

        // --------------------------------------------------
        // Data Access
        // --------------------------------------------------

        // Active in-memory portfolio access
        ApplicationBusinessRules.DataAccessInterface.PortfolioDataAccessInterface activePortfolioAccess =
                portfolioDataAccess;

        // Persistent portfolio storage
        ApplicationBusinessRules.PortfolioDataAccessInterface portfolioStorage =
                new PortfolioDataStorage(Path.of("data", "portfolios.json"));

        MarketDataGateway marketData =
                new FinnhubMarketData(
                        System.getenv("FINNHUB_API_KEY")
                );

        // --------------------------------------------------
        // ViewModels
        // --------------------------------------------------

        CreatePortfolioViewModel createPortfolioViewModel =
                new CreatePortfolioViewModel();

        DeletePortfolioViewModel deletePortfolioViewModel =
                new DeletePortfolioViewModel();

        ExposureViewModel exposureViewModel =
                new ExposureViewModel();

        PortfolioStatsViewModel statsViewModel =
                new PortfolioStatsViewModel();

        UpdateCashViewModel cashViewModel =
                new UpdateCashViewModel();

        ExecuteOrderViewModel executeOrderViewModel =
                new ExecuteOrderViewModel();

        // --------------------------------------------------
        // Presenters
        // --------------------------------------------------

        CreatePortfolioPresenter createPresenter =
                new CreatePortfolioPresenter(createPortfolioViewModel);

        DeletePortfolioPresenter deletePresenter =
                new DeletePortfolioPresenter(deletePortfolioViewModel);

        ExposurePresenter exposurePresenter =
                new ExposurePresenter(exposureViewModel);

        PortfolioStatsPresenter statsPresenter =
                new PortfolioStatsPresenter(statsViewModel);

        UpdateCashPresenter cashPresenter =
                new UpdateCashPresenter(cashViewModel);

        ExecuteOrderPresenter executeOrderPresenter =
                new ExecuteOrderPresenter(executeOrderViewModel);

        // --------------------------------------------------
        // Interactors
        // --------------------------------------------------

        CreatePortfolioInteractor createInteractor =
                new CreatePortfolioInteractor(
                        portfolioStorage,
                        createPresenter
                );

        DeletePortfolioInteractor deleteInteractor =
                new DeletePortfolioInteractor(
                        portfolioStorage,
                        deletePresenter
                );

        CheckExposureBySecurityInteractor exposureInteractor =
                new CheckExposureBySecurityInteractor(
                        portfolioStorage,
                        marketData,
                        exposurePresenter
                );

        CheckPortfolioStatsByTimeInteractor statsInteractor =
                new CheckPortfolioStatsByTimeInteractor(
                        portfolioStorage,
                        statsPresenter
                );

        UpdatePortfolioCashInteractor cashInteractor =
                new UpdatePortfolioCashInteractor(
                        portfolioStorage,
                        cashPresenter
                );

        // --------------------------------------------------
        // Controllers
        // --------------------------------------------------

        CreatePortfolioController createController =
                new CreatePortfolioController(createInteractor);

        DeletePortfolioController deleteController =
                new DeletePortfolioController(deleteInteractor);

        ExposureController exposureController =
                new ExposureController(exposureInteractor);

        PortfolioStatsController statsController =
                new PortfolioStatsController(statsInteractor);

        UpdateCashController cashController =
                new UpdateCashController(cashInteractor);

        // --------------------------------------------------
        // Views
        // --------------------------------------------------

        StartView startView = new StartView(
                createController,
                deleteController,
                createPortfolioViewModel,
                deletePortfolioViewModel
        );

        AccountView accountView = new AccountView();

        // --------------------------------------------------
        // Execute Orders
        // --------------------------------------------------

        ExecuteOrderUseCase executeOrderUseCase =
                new ExecuteOrderUseCase(
                        executeOrderPresenter,
                        activePortfolioAccess,
                        portfolioStorage,
                        stockDataAccess
                );
        ExecuteOrderController executeOrderController =
                new ExecuteOrderController(executeOrderUseCase);

        ExecuteOrderView executeOrderView =
                new ExecuteOrderView(
                        myFrame,
                        executeOrderViewModel
                );

        // --------------------------------------------------
        // Load saved portfolios
        // --------------------------------------------------

        // Load all portfolios from persistent storage.
        List<StartView.PortfolioItem> portfolioItems =
                new ArrayList<>();

        for (Portfolio portfolio : portfolioStorage.findAll()) {
            portfolioItems.add(
                    new StartView.PortfolioItem(
                            portfolio.getPortfolioId(),
                            portfolio.getPortfolioName(),
                            portfolio.getPortfolioValue()
                    )
            );
        }

        startView.setPortfolios(portfolioItems);

        // --------------------------------------------------
        // Active Portfolio Tracking
        // --------------------------------------------------

        AtomicReference<UUID> activePortfolioId =
                new AtomicReference<>(null);

        Supplier<UUID> currentPortfolio =
                activePortfolioId::get;
        MenuView menuView = new MenuView();

        Consumer<AppScreen> appNavigator = screen -> {
            if (screen == AppScreen.MENU) {
                menuView.draw(myFrame);
            } else {
                handleNavigate(toPage(screen), null);
            }
        };

        // --------------------------------------------------
        // Views Using Controllers
        // --------------------------------------------------

        ExposureView exposureView = new ExposureView(
                appNavigator,
                exposureController,
                exposureViewModel,
                currentPortfolio
        );

        UpdateCashView cashView =
                new UpdateCashView(cashController, cashViewModel);

        PortfolioStatsView statsView = new PortfolioStatsView(
                appNavigator,
                statsController,
                statsViewModel,
                currentPortfolio,
                cashView
        );
        

        // --------------------------------------------------
        // Account Actions
        // --------------------------------------------------

        accountView.setActions(
                () -> cashView.show(
                        myFrame,
                        currentPortfolio.get(),
                        () -> refreshAccount(
                                accountView,
                                portfolioStorage,
                                currentPortfolio.get()
                        ),
                        CashOperation.DEPOSIT
                ),
                () -> exposureView.draw(myFrame),
                () -> statsView.draw(myFrame)
        );

        // --------------------------------------------------
        // Order Timer
        // --------------------------------------------------

        Timer orderTimer = new Timer(1000, e -> {
            executeOrderController.execute();
            executeOrderView.showExecutedOrders();
        });

        myFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                UUID portfolioId = activePortfolioId.get();
                if (portfolioId != null) {
                    Portfolio active = activePortfolioAccess.getPortfolio();
                    if (active != null &&
                            portfolioId.equals(active.getPortfolioId())) {
                        portfolioStorage.save(active);
                    }
                }
                orderTimer.stop();
            }
        });

        // --------------------------------------------------
        // Menu
        // --------------------------------------------------

        menuView.setBackListener(e -> {

            orderTimer.stop();

            Portfolio active =
                    activePortfolioAccess.getPortfolio();

            if (active != null) {
                portfolioStorage.save(active);
            }

            activePortfolioId.set(null);

            startView.draw(myFrame);
        });

        menuView.setPortfolioListener(e -> {
            statsView.draw(myFrame);
        });

        menuView.setStocksListener(
                e -> myFrame.getContentPane().removeAll()
        );

        menuView.setNewsListener(e -> {

            SearcherNavigator searcherNavigator =
                    new SearcherNavigator();

            searcherNavigator.navigateTo(Page.NEWS, "");
        });

        // --------------------------------------------------
        // Open Portfolio
        // --------------------------------------------------

        startView.setOpenPortfolioListener(e -> {

            Portfolio selectedPortfolio =
                    portfolioStorage.findById(
                            startView.getSelectedPortfolioId()
                    ).orElse(null);

            if (selectedPortfolio == null) {
                return;
            }

            activePortfolioAccess.setPortfolio(selectedPortfolio);

            activePortfolioId.set(
                    selectedPortfolio.getPortfolioId()
            );

            myFrame.getContentPane().removeAll();

            menuView.draw(myFrame);

            orderTimer.start();
        });

        // --------------------------------------------------
        // Initial Display
        // --------------------------------------------------

        startView.draw(myFrame);

        myFrame.setVisible(true);

        return myFrame;
    }

    // --------------------------------------------------
    // Navigation
    // --------------------------------------------------

    public void handleNavigate(Page page, String symbol) {

        if (page == null) {
            return;
        }

        if (page == Page.SEARCH || page == Page.NEWS) {

            SearcherNavigator navigator =
                    new SearcherNavigator();

            navigator.navigateTo(page, symbol);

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

    // --------------------------------------------------
    // Account Refresh
    // --------------------------------------------------

    private void refreshAccount(
            AccountView accountView,
            ApplicationBusinessRules.PortfolioDataAccessInterface storage,
            UUID portfolioId
    ) {

        if (portfolioId == null) {
            return;
        }

        storage.findById(portfolioId).ifPresent(portfolio -> {

            accountView.setPortfolioName(
                    portfolio.getPortfolioName()
            );

            accountView.setPortfolioValue(
                    portfolio.getPortfolioValue()
            );
        });
    }
}

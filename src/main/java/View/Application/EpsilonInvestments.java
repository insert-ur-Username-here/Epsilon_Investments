
package View.Application;

import ApplicationBusinessRules.CheckExposureBySecurity.CheckExposureBySecurityInteractor;
import ApplicationBusinessRules.CheckPortfolioStatsByTime.CheckPortfolioStatsByTimeInteractor;
import ApplicationBusinessRules.CreatePortfolio.CreatePortfolioInteractor;
import ApplicationBusinessRules.DataAccessInterface.*;
import ApplicationBusinessRules.DeletePortfolio.DeletePortfolioInteractor;
import ApplicationBusinessRules.OutputBoundary.ExecuteOrderOutputBoundary;
import ApplicationBusinessRules.UpdatePortfolioCash.CashOperation;
import ApplicationBusinessRules.InputBoundary.ExitChartInputBoundary;
import ApplicationBusinessRules.InputBoundary.LoadChartInputBoundary;
import ApplicationBusinessRules.UpdatePortfolioCash.UpdatePortfolioCashInteractor;
import ApplicationBusinessRules.UseCaseInteractor.ExecuteOrderUseCase;

import ApplicationBusinessRules.UseCaseInteractor.ExitChart;
import ApplicationBusinessRules.UseCaseInteractor.LoadChart;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;
import Entities.Order;
import Entities.Portfolio;

import Entities.TimeFrame;
import Entities.Transaction;
import FrameworksAndDrivers.DataAccess.*;
import FrameworksAndDrivers.Database.PortfolioDataStorage;
import FrameworksAndDrivers.View.*;
import FrameworksAndDrivers.View.Components.AppScreen;

import InterfaceAdapter.Controller.*;
import InterfaceAdapter.Presenter.*;
import InterfaceAdapter.ViewModel.*;

import ApplicationBusinessRules.DataAccessInterface.PositionGateway;
import FrameworksAndDrivers.DataAccess.FakeMarketDataGateway;
import FrameworksAndDrivers.DataAccess.PortfolioPositionGateway;

import ApplicationBusinessRules.UseCaseInteractor.MarketOrderUseCase;
import ApplicationBusinessRules.UseCaseInteractor.LimitOrderUseCase;

import javax.swing.*;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static FrameworksAndDrivers.View.ChartView.toPage;

public class EpsilonInvestments {

    private static final DateTimeFormatter TRADE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int width = 1200;
    private final int height = 800;

    public void start() {
        start(new SussyPortfolio(), null);
    }

    public JFrame start(
            PortfolioGetSetDataAccessInterface portfolioDataAccess,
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
        PortfolioGetSetDataAccessInterface activePortfolioAccess =
                portfolioDataAccess;

        // Persistent portfolio storage
        ApplicationBusinessRules.PortfolioDataAccessInterface portfolioStorage =
                new PortfolioDataStorage(Path.of("data", "portfolios.json"));

        MarketDataGateway quoteProvider = createQuoteProvider();
        LocalMarketHistory history = new LocalMarketHistory();
        MarketDataCollector collector = quoteProvider instanceof FakeMarketDataGateway
                ? null : new MarketDataCollector(quoteProvider, history, 30);
        MarketDataGateway marketData = collector == null ? quoteProvider
                : new CachingMarketDataGateway(
                        new LocalMarketDataGateway(quoteProvider, history, collector), 15_000);
        StockDataAccessInterface fillPrices = stockDataAccess == null
                ? new StockData(marketData) : stockDataAccess;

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
        JFrame portfolioWindow = new JFrame("Portfolio");
        portfolioWindow.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        portfolioWindow.setSize(width, height);

        // --------------------------------------------------
        // Execute Orders
        // --------------------------------------------------

        ExecuteOrderUseCase executeOrderUseCase =
                new ExecuteOrderUseCase(
                        executeOrderPresenter,
                        activePortfolioAccess,
                        portfolioStorage,
                        fillPrices
                );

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

        Runnable showPortfolio = () -> {
            refreshAccount(accountView, portfolioStorage, currentPortfolio.get());
            accountView.draw(portfolioWindow);
            if (!portfolioWindow.isVisible()) {
                portfolioWindow.setLocationRelativeTo(myFrame);
                portfolioWindow.setVisible(true);
            }
            portfolioWindow.setState(Frame.NORMAL);
            portfolioWindow.toFront();
        };

        Consumer<AppScreen> appNavigator = screen -> {
            if (screen == AppScreen.MENU) {
                portfolioWindow.dispose();
                myFrame.toFront();
            } else if (screen == AppScreen.PORTFOLIO) {
                showPortfolio.run();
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
                        portfolioWindow,
                        currentPortfolio.get(),
                        () -> refreshAccount(
                                accountView,
                                portfolioStorage,
                                currentPortfolio.get()
                        ),
                        CashOperation.DEPOSIT
                ),
                () -> exposureView.draw(portfolioWindow),
                () -> statsView.draw(portfolioWindow)
        );

        // --------------------------------------------------
        // Chart
        // --------------------------------------------------

        PositionGateway chartPositions =
                new PortfolioPositionGateway(portfolioStorage, currentPortfolio);
        ChartFeature chartFeature = new ChartFeature(myFrame, marketData, chartPositions, (page, symbol) -> {
            if (page == Page.NEWS) {
                // the searcher opens its own window, like the chart does
                new SearcherNavigator().navigateTo(Page.NEWS, symbol == null ? "" : symbol);
            }
            else if (page == Page.TRANSACTIONS)
            {
                UUID portfolioId = activePortfolioId.get();
                if (portfolioId == null) {
                    return;
                }
                StockDataAccessInterface orderStockData = stockDataAccess == null
                        ? new StockData(marketData) : stockDataAccess;
                OrderViewModel orderViewModel = new OrderViewModel();

                MarketOrderPresenter marketOrderPresenter = new MarketOrderPresenter(orderViewModel);
                LimitOrderPresenter limitOrderPresenter = new LimitOrderPresenter(orderViewModel);

                MarketOrderUseCase marketOrderUseCase = new MarketOrderUseCase(
                        marketOrderPresenter, activePortfolioAccess, orderStockData);
                LimitOrderUseCase limitOrderUseCase = new LimitOrderUseCase(limitOrderPresenter, activePortfolioAccess);

                MarketOrderController marketController = new MarketOrderController(marketOrderUseCase);
                LimitOrderController limitController = new LimitOrderController(limitOrderUseCase);

                OrderView orderView = new OrderView(marketController, limitController, orderViewModel,
                        symbol, activePortfolioAccess.getPortfolio().getCashBalance(),
                        orderStockData, () -> portfolioId.equals(activePortfolioId.get()));

                JFrame orderFrame = new JFrame("Placing an Order for " + symbol + "!");
                orderFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                orderFrame.setResizable(false);

                JPanel content = new JPanel(null);
                content.setPreferredSize(new Dimension(1200, 800));
                orderFrame.setContentPane(content);
                orderFrame.pack();

                orderView.draw(orderFrame);
                orderFrame.setLocationRelativeTo(myFrame);
                orderFrame.setVisible(true);
            }
            else {
                JOptionPane.showMessageDialog(myFrame, page + " isn't available yet.");
            }
        });

        JDialog stocksWindow = createStockPicker(myFrame, chartFeature);
        exposureView.setSecurityListener(symbol -> chartFeature.showChart(symbol, null));

        // --------------------------------------------------
        // Order Timer
        // --------------------------------------------------

        AtomicBoolean checkingOrders = new AtomicBoolean();
        Timer orderTimer = new Timer(1000, e -> {
            UUID portfolioId = activePortfolioId.get();
            Portfolio portfolio = activePortfolioAccess.getPortfolio();
            if (portfolioId == null || portfolio == null || checkingOrders.get()) {
                return;
            }
            List<String> symbols = portfolio.getOrders().stream()
                    .filter(order -> !order.isFilled())
                    .map(Order::getCompany)
                    .distinct()
                    .collect(Collectors.toList());
            if (symbols.isEmpty()) {
                return;
            }
            checkingOrders.set(true);
            CompletableFuture.supplyAsync(() -> {
                Map<String, BigDecimal> prices = new HashMap<>();
                for (String symbol : symbols) {
                    try {
                        prices.put(symbol, fillPrices.getStockPrice(symbol));
                    } catch (MarketDataException unavailable) {
                        // Retry this symbol on the next check.
                    }
                }
                return prices;
            }).whenCompleteAsync((prices, error) -> {
                checkingOrders.set(false);
                if (error != null || prices.isEmpty() || !portfolioId.equals(activePortfolioId.get())) {
                    return;
                }
                executeOrderUseCase.executeWithPrices(prices::get);
                if (!executeOrderViewModel.getDetailsText().isEmpty()) {
                    updateAccount(accountView, activePortfolioAccess.getPortfolio());
                }
                executeOrderView.showExecutedOrders();
            }, SwingUtilities::invokeLater);
        });

        myFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                orderTimer.stop();
                portfolioWindow.dispose();
                stocksWindow.dispose();
                chartFeature.closeAllWindows();
                UUID portfolioId = activePortfolioId.get();
                activePortfolioId.set(null);
                if (portfolioId != null) {
                    Portfolio active = activePortfolioAccess.getPortfolio();

                    if (active != null &&
                            portfolioId.equals(active.getPortfolioId())) {
                        portfolioStorage.save(active);
                    }
                }

                if (collector != null) {
                    collector.close();
                }
            }
        });

        // --------------------------------------------------
        // Menu
        // --------------------------------------------------

        menuView.setBackListener(e -> {

            orderTimer.stop();
            portfolioWindow.dispose();
            stocksWindow.dispose();

            Portfolio active =
                    activePortfolioAccess.getPortfolio();

            if (active != null) {
                portfolioStorage.save(active);
            }

            activePortfolioId.set(null);

            startView.draw(myFrame);
        });

        menuView.setPortfolioListener(e -> {
            refreshAccount(accountView, portfolioStorage, currentPortfolio.get());
            accountView.draw(myFrame);
            statsView.draw(myFrame);
        });

        menuView.setStocksListener(e -> {
            if (!stocksWindow.isVisible()) {
                stocksWindow.setLocationRelativeTo(myFrame);
                stocksWindow.setVisible(true);
            }
            stocksWindow.toFront();
        });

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

        storage.findById(portfolioId).ifPresent(portfolio -> updateAccount(accountView, portfolio));
    }

    private void updateAccount(AccountView accountView, Portfolio portfolio) {
        accountView.setPortfolioName(portfolio.getPortfolioName());
        accountView.setPortfolioValue(portfolio.getPortfolioValue());
        List<Object[]> transactions = portfolio.getTransactions().stream()
                .sorted(Comparator.comparing(Transaction::getExecutedAt).reversed())
                .map(transaction -> new Object[]{
                        transaction.getExecutedAt().format(TRADE_DATE_FORMAT),
                        transaction.getCompany(),
                        transaction.getBuyOrSell(),
                        transaction.getFilledQuantity(),
                        transaction.getExecutionPrice(),
                        transaction.getCashFlow()
                })
                .collect(Collectors.toList());
        accountView.setTransactions(transactions);
    }

    private static JDialog createStockPicker(JFrame owner, ChartFeature chartFeature) {
        JDialog dialog = new JDialog(owner, "Stocks", false);
        dialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);

        JTextField tickerField = new JTextField(14);
        JButton openButton = new JButton("Open Chart");
        openButton.addActionListener(event -> {
            String symbol = tickerField.getText().trim();
            if (!symbol.isEmpty()) {
                dialog.setVisible(false);
                chartFeature.showChart(symbol, null);
            }
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.add(new JLabel("Ticker symbol"));
        controls.add(tickerField);
        controls.add(openButton);
        dialog.setContentPane(controls);
        dialog.getRootPane().setDefaultButton(openButton);
        dialog.pack();
        return dialog;
    }

    // helper
    private static MarketDataGateway createQuoteProvider() {
        String key = System.getenv("FINNHUB_API_KEY");

        if (key == null || key.isBlank()) {
            System.out.println("FINNHUB_API_KEY is not set: using fake market data.");
            return new FakeMarketDataGateway();
        }

        return new FinnhubMarketData(key);
    }
}

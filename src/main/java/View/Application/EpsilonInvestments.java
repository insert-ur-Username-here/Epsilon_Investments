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
import InterfaceAdapter.Controller.LimitOrderController;
import InterfaceAdapter.Controller.MarketOrderController;
import InterfaceAdapter.Presenter.ExitChartPresenter;
import InterfaceAdapter.Presenter.LimitOrderPresenter;
import InterfaceAdapter.Presenter.LoadChartPresenter;
import InterfaceAdapter.Presenter.MarketOrderPresenter;
import InterfaceAdapter.ViewModel.ChartViewModel;
import InterfaceAdapter.ViewModel.OrderViewModel;

import javax.swing.*;

public class EpsilonInvestments {

    final private int width = 1200;
    final private int height = 800;

    private JFrame myFrame;
    private ViewInterface orderView; // TODO:

    public void start() {
        System.out.println("EpsilonInvestments.start() called"); // marker

        myFrame = new JFrame("Epsilon Investments");
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setSize(width, height);
        myFrame.setResizable(false);
        myFrame.setLocationRelativeTo(null);
        myFrame.setVisible(true); // window first, so something always appears

        try {
            buildOrders();
            showChart();
            System.out.println("Startup finished");
        } catch (RuntimeException | LinkageError e) {
            // Last-resort handler for startup. LinkageError covers missing libraries (e.g. JFreeChart)
            e.printStackTrace();
            JOptionPane.showMessageDialog(myFrame, "Startup failed: " + e,
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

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

        chartView.open("AAPL", "Apple Inc.");
    }
}
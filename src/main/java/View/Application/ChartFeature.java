package View.Application;

import ApplicationBusinessRules.DataAccessInterface.ChartSessionRepository;
import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.DataAccessInterface.PositionGateway;
import ApplicationBusinessRules.InputBoundary.ExitChartInputBoundary;
import ApplicationBusinessRules.InputBoundary.LoadChartInputBoundary;
import ApplicationBusinessRules.UseCaseInteractor.ExitChart;
import ApplicationBusinessRules.UseCaseInteractor.LoadChart;
import FrameworksAndDrivers.DataAccess.InMemoryChartSessionRepository;
import FrameworksAndDrivers.View.ChartView;
import FrameworksAndDrivers.View.Navigator;
import InterfaceAdapter.Controller.ChartController;
import InterfaceAdapter.Presenter.ExitChartPresenter;
import InterfaceAdapter.Presenter.LoadChartPresenter;
import InterfaceAdapter.ViewModel.ChartViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/* Class Overview:
Everything the app needs from the chart feature. Each stock's chart opens in its own window (like the
news window); the main window is left alone. Each window has its own session store, view model, use cases
and controller, and they share only the market data and position gateways. Swing thread only.
 */
public class ChartFeature {

    private final JFrame mainFrame;
    private final MarketDataGateway market;
    private final PositionGateway positions;
    private final Navigator navigator; // used by the chart's Transactions / News buttons
    private final Map<String, JFrame> windows = new HashMap<>(); // one window per symbol
    private int windowCount = 0;

    public ChartFeature(JFrame mainFrame, MarketDataGateway market,
                        PositionGateway positions, Navigator navigator) {
        this.mainFrame = Objects.requireNonNull(mainFrame);
        this.market = Objects.requireNonNull(market);
        this.positions = Objects.requireNonNull(positions);
        this.navigator = Objects.requireNonNull(navigator);
    }

    /**
     * Opens this stock's chart in its own window, or brings its window to the front if it's already open.
     */
    public void showChart(String symbol, String companyName) {
        if (symbol == null || symbol.isBlank()) {
            return;
        }
        String key = symbol.trim().toUpperCase();

        JFrame existing = windows.get(key);
        if (existing != null) {
            existing.setState(Frame.NORMAL); // un-minimize if needed
            existing.toFront();
            return;
        }

        ChartView view = build();
        String title = (companyName == null || companyName.isBlank() ? key : companyName.trim()) + " - Chart";

        JFrame window = new JFrame(title);
        window.setContentPane(view);
        window.setSize(1000, 700);
        int offset = 30 * (windowCount++ % 8); // stagger windows so they don't stack exactly
        window.setLocation(mainFrame.getX() + 60 + offset, mainFrame.getY() + 60 + offset);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // closing a chart must not exit the app
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                windows.remove(key);
                view.close(); // forget this window's chart
            }
        });
        windows.put(key, window);
        window.setVisible(true);
        view.open(key, companyName);
    }

    /**
     * Closes every chart window. Call when the main window closes.
     */
    public void closeAllWindows() {
        for (JFrame window : new ArrayList<>(windows.values())) {
            window.dispose();
        }
    }

    private ChartView build() {
        ChartSessionRepository sessions = new InMemoryChartSessionRepository();
        ChartViewModel viewModel = new ChartViewModel();

        LoadChartInputBoundary loadChart =
                new LoadChart(market, sessions, new LoadChartPresenter(viewModel), positions);
        ExitChartInputBoundary exitChart =
                new ExitChart(sessions, new ExitChartPresenter(viewModel));
        ChartController controller = new ChartController(loadChart, exitChart);

        return new ChartView(controller, viewModel, navigator);
    }
}
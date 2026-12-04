package FrameworksAndDrivers.View;

import ApplicationBusinessRules.OutputBoundary.SearcherOutputBoundary;
import ApplicationBusinessRules.UseCaseInteractor.SearcherInteractor;
import InterfaceAdapter.Controller.SearcherController;
import InterfaceAdapter.Presenter.SearcherPresenter;
import InterfaceAdapter.ViewModel.SearcherViewModel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class SearcherNavigator implements Navigator {

    public SearcherNavigator() {
    }

    @Override
    // this is called when page is equal to NEWS or SEARCH to open the searcher window.
    public void navigateTo(Page page, String symbol) {

        if (page != Page.NEWS && page != Page.SEARCH)
            return;

        Runnable openTask = () -> {
            SearcherViewModel viewModel = new SearcherViewModel();
            SearcherOutputBoundary presenter = new SearcherPresenter(viewModel);
            SearcherInteractor interactor = new SearcherInteractor(presenter);
            SearcherController controller = new SearcherController(interactor);
            SearcherView view = new SearcherView(viewModel, controller);

            JFrame frame = new JFrame("Companies & Market News");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(900, 650);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        };


        if (SwingUtilities.isEventDispatchThread()) {
            openTask.run();
        } else {
            SwingUtilities.invokeLater(openTask);
        }
    }
}
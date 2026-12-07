package InterfaceAdapter.ViewModel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class PortfolioStatsViewModel {

    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private PortfolioStatsState state = new PortfolioStatsState();

    public PortfolioStatsState getState() {
        return state;
    }

    public void setState(PortfolioStatsState state) {
        this.state = state;
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
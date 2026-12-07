package InterfaceAdapter.ViewModel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class ChartViewModel {
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private ChartState state = new ChartState();

    public ChartState getState() {
        return state;
    }

    public void setState(ChartState state) {
        this.state = state;
    }

    /**
     * Tells the view to redraw.
     */
    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    /**
     * Notifies other listeners that something has changed,
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}

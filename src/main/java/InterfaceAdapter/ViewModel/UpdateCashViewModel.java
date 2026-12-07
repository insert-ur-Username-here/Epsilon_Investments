package InterfaceAdapter.ViewModel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class UpdateCashViewModel {

    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private UpdateCashState state = new UpdateCashState();

    public UpdateCashState getState() {
        return state;
    }

    public void setState(UpdateCashState state) {
        this.state = state;
        support.firePropertyChange(STATE_PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
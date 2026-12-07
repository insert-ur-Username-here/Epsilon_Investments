package InterfaceAdapter.ViewModel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CreatePortfolioViewModel {

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private boolean success;
    private String message;
    private UUID portfolioId;
    private String portfolioName;
    private LocalDateTime dateCreated;
    private BigDecimal initialCash;
    private BigDecimal portfolioValue;

    // Property change listener
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    // Getters and setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        boolean oldValue = this.success;
        this.success = success;
        support.firePropertyChange("success", oldValue, success);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        String oldValue = this.message;
        this.message = message;
        support.firePropertyChange("message", oldValue, message);
    }

    public UUID getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(UUID portfolioId) {
        UUID oldValue = this.portfolioId;
        this.portfolioId = portfolioId;
        support.firePropertyChange("portfolioId", oldValue, portfolioId);
    }

    public String getPortfolioName() {
        return portfolioName;
    }

    public void setPortfolioName(String portfolioName) {
        String oldValue = this.portfolioName;
        this.portfolioName = portfolioName;
        support.firePropertyChange("portfolioName", oldValue, portfolioName);
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        LocalDateTime oldValue = this.dateCreated;
        this.dateCreated = dateCreated;
        support.firePropertyChange("dateCreated", oldValue, dateCreated);
    }

    public BigDecimal getInitialCash() {
        return initialCash;
    }

    public void setInitialCash(BigDecimal initialCash) {
        BigDecimal oldValue = this.initialCash;
        this.initialCash = initialCash;
        support.firePropertyChange("initialCash", oldValue, initialCash);
    }

    public BigDecimal getPortfolioValue() {
        return portfolioValue;
    }

    public void setPortfolioValue(BigDecimal portfolioValue) {
        BigDecimal oldValue = this.portfolioValue;
        this.portfolioValue = portfolioValue;
        support.firePropertyChange("portfolioValue", oldValue, portfolioValue);
    }

}
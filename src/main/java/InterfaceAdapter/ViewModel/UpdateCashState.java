package InterfaceAdapter.ViewModel;

public class UpdateCashState {

    private boolean success = false;
    private String message = "";               // e.g. "Added $500.00 to My Portfolio"
    private String newCashBalanceText = "";
    private String newPortfolioValueText = "";
    private String errorMessage = "";

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean v) {
        this.success = v;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String v) {
        this.message = v;
    }

    public String getNewCashBalanceText() {
        return newCashBalanceText;
    }

    public void setNewCashBalanceText(String v) {
        this.newCashBalanceText = v;
    }

    public String getNewPortfolioValueText() {
        return newPortfolioValueText;
    }

    public void setNewPortfolioValueText(String v) {
        this.newPortfolioValueText = v;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String v) {
        this.errorMessage = v;
    }
}
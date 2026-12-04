package ApplicationBusinessRules.CheckExposureBySecurity;

public interface CurrentPriceInterface {
    /**
     * Latest price for the symbol.
     * Throws IllegalStateException if the price cannot be fetched.
     */
    double getCurrentPrice(String symbol);
}
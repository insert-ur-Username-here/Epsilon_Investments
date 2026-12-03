package FrameworksAndDrivers.View;

/* How chart page asks to go somewhere else. Implemented by whoever is doing the page switcher (tba).
Symbol is the stock being viewed, or null when it doesn't apply (the sidebar pages). */

public interface Navigator {
    void navigateTo(Page page, String symbol);
}

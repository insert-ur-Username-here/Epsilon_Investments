package FrameworksAndDrivers.View.Components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class SidebarPanel extends JPanel {

    private static final AppScreen[] ITEMS = {
            AppScreen.PORTFOLIO, AppScreen.STOCKS, AppScreen.NEWS,
            AppScreen.SEARCH, AppScreen.MANAGE, AppScreen.MENU
    };

    /** No page highlighted. Kept so existing callers still compile. */
    public SidebarPanel(Consumer<AppScreen> navigator) {
        this(null, navigator);
    }

    /**
     * active: the screen being shown (highlighted), may be null.
     * navigator: called with the screen the user clicked.
     */
    public SidebarPanel(AppScreen active, Consumer<AppScreen> navigator) {
        setLayout(new GridLayout(ITEMS.length, 1, 5, 5));
        setPreferredSize(new Dimension(180, 0));

        for (AppScreen screen : ITEMS) {
            addNavigationButton(screen, screen == active, navigator);
        }
    }

    private void addNavigationButton(AppScreen screen, boolean isActive,
                                     Consumer<AppScreen> navigator) {
        JButton button = new JButton(label(screen));
        button.setFocusPainted(false);

        if (isActive) {
            button.setFont(button.getFont().deriveFont(Font.BOLD));
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(40, 110, 220)),
                    button.getBorder()));
        }

        button.addActionListener(e -> navigator.accept(screen));
        add(button);
    }

    private static String label(AppScreen screen) {
        switch (screen) {
            case MENU:      return "Menu";
            case PORTFOLIO: return "Portfolio";
            case STOCKS:    return "Stocks";
            case NEWS:      return "News";
            case SEARCH:    return "Search";
            case MANAGE:    return "Manage";
            default:        return screen.name();
        }
    }
}
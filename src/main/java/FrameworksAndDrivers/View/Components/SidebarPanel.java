package FrameworksAndDrivers.View.Components;

import java.awt.*;
import java.util.function.Consumer;

import javax.swing.*;

public class SidebarPanel extends JPanel {

    public SidebarPanel(Consumer<AppScreen> navigator) {

        setLayout(new GridLayout(8, 1, 5, 5));
        setPreferredSize(new Dimension(180, 0));

        addNavigationButton("Portfolio", AppScreen.PORTFOLIO, navigator);
        addNavigationButton("Stocks", AppScreen.STOCKS, navigator);
        addNavigationButton("News", AppScreen.NEWS, navigator);
        addNavigationButton("Search", AppScreen.SEARCH, navigator);
        addNavigationButton("Manage", AppScreen.MANAGE, navigator);
    }

    private void addNavigationButton(
            String name,
            AppScreen screen,
            Consumer<AppScreen> navigator
    ) {
        JButton button = new JButton(name);

        button.addActionListener(e -> navigator.accept(screen));

        add(button);
    }
}
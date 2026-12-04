package FrameworksAndDrivers.View;

import javax.swing.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {
    private static final Page[] ITEMS =
            {Page.PORTFOLIO, Page.STOCKS, Page.NEWS, Page.SEARCH, Page.MANAGE};

    /** active: the page being shown (highlighted). onSelect: called with the page the user clicked. */
    public SidebarPanel(Page active, Consumer<Page> onSelect) {
        setLayout(new GridLayout(ITEMS.length, 1));
        setPreferredSize(new Dimension(92, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.GRAY));

        for (Page page : ITEMS) {
            JButton button = new JButton(label(page));
            button.setFocusPainted(false);
            if (page == active) {
                button.setFont(button.getFont().deriveFont(Font.BOLD));
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(40, 110, 220)),
                        button.getBorder()));
            }
            button.addActionListener(e -> onSelect.accept(page));
            add(button);
        }
    }

    private static String label(Page page) {
        switch (page) {
            case PORTFOLIO: return "Portfolio";
            case STOCKS:    return "Stocks";
            case NEWS:      return "News";
            case SEARCH:    return "Search";
            case MANAGE:    return "Manage";
            default:        return page.name();
        }
    }
}

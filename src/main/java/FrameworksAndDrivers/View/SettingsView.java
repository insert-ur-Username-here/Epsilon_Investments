package FrameworksAndDrivers.View;

import FrameworksAndDrivers.View.ViewInterface;
import FrameworksAndDrivers.View.Components.SidebarPanel;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class SettingsView implements ViewInterface {

    private final SidebarPanel sidebar;

    public SettingsView(SidebarPanel sidebar) {
        this.sidebar = Objects.requireNonNull(sidebar);
    }

    @Override
    public void draw(JFrame myFrame) {

        // Root panel
        JPanel root = new JPanel(new BorderLayout());

        // Sidebar
        root.add(sidebar, BorderLayout.WEST);

        // Main content
        JPanel content = new JPanel(new GridBagLayout());

        JLabel title = new JLabel("Manage");

        title.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        JLabel description = new JLabel(
                "Portfolio management and application settings."
        );

        JPanel panel = new JPanel(
                new GridLayout(2, 1, 10, 10)
        );

        panel.add(title);
        panel.add(description);

        content.add(panel);

        root.add(content, BorderLayout.CENTER);

        // Display
        myFrame.setContentPane(root);

        myFrame.revalidate();
        myFrame.repaint();
    }
}
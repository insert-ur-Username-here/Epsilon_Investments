package FrameworksAndDrivers.View;

import FrameworksAndDrivers.View.ViewInterface;
import FrameworksAndDrivers.View.Components.AppScreen;
import FrameworksAndDrivers.View.Components.SidebarPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

public class SearchView implements ViewInterface {

    private final SidebarPanel sidebar;

    private final JTextField searchField;
    private final DefaultListModel<SecurityItem> resultModel;
    private final JList<SecurityItem> resultList;

    private final Consumer<String> searchAction;
    private final Consumer<String> securitySelectionAction;

    public SearchView(
            Consumer<AppScreen> navigator,
            Consumer<String> searchAction,
            Consumer<String> securitySelectionAction
    ) {

        sidebar = new SidebarPanel(navigator);

        this.searchAction = searchAction;
        this.securitySelectionAction = securitySelectionAction;

        searchField = new JTextField(25);

        resultModel = new DefaultListModel<>();
        resultList = new JList<>(resultModel);
    }

    public JPanel getView() {

        JPanel root = new JPanel(new BorderLayout());

        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(15, 15));

        content.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        // Title
        JLabel title = new JLabel("Search Securities");

        title.setFont(new Font("Arial", Font.BOLD, 26));

        // Search input
        JButton searchButton = new JButton("Search");

        searchButton.addActionListener(e -> performSearch());

        searchField.addActionListener(e -> performSearch());

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Search results
        JScrollPane resultsScroll = new JScrollPane(resultList);

        // Open security on double-click
        resultList.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                if (e.getClickCount() == 2) {

                    SecurityItem selected = resultList.getSelectedValue();

                    if (selected != null) {
                        securitySelectionAction.accept(selected.getSecurityId());
                    }
                }
            }
        });

        JButton openButton = new JButton("View Security");

        openButton.addActionListener(e -> {

            SecurityItem selected = resultList.getSelectedValue();

            if (selected != null) {
                securitySelectionAction.accept(selected.getSecurityId());
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        bottom.add(openButton);

        // Assemble
        content.add(title, BorderLayout.NORTH);
        content.add(searchPanel, BorderLayout.CENTER);
        content.add(resultsScroll, BorderLayout.SOUTH);

        resultsScroll.setPreferredSize(new Dimension(0, 400));

        root.add(content, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    private void performSearch() {

        String query = searchField.getText().trim();

        if (!query.isEmpty()) {
            searchAction.accept(query);
        }
    }

    // Called by the search presenter.
    public void setResults(List<SecurityItem> results) {

        resultModel.clear();

        for (SecurityItem security : results) {
            resultModel.addElement(security);
        }
    }

    @Override
    public void draw(JFrame myFrame) {

    }

    public static class SecurityItem {

        private final String securityId;
        private final String symbol;
        private final String companyName;

        public SecurityItem(
                String securityId,
                String symbol,
                String companyName
        ) {

            this.securityId = securityId;
            this.symbol = symbol;
            this.companyName = companyName;
        }

        public String getSecurityId() {
            return securityId;
        }

        public String getSymbol() {
            return symbol;
        }

        public String getCompanyName() {
            return companyName;
        }

        @Override
        public String toString() {
            return symbol + " - " + companyName;
        }
    }
}
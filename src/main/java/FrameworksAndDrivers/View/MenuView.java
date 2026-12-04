package FrameworksAndDrivers.View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;


public class MenuView
{
    // Navigation
    private ActionListener portfolioListener;
    private ActionListener stocksListener;
    private ActionListener newsListener;
    private ActionListener backListener;

    public void setPortfolioListener(ActionListener listener)
    {
        this.portfolioListener = listener;
    }

    public void setStocksListener(ActionListener listener)
    {
        this.stocksListener = listener;
    }

    public void setNewsListener(ActionListener listener)
    {
        this.newsListener = listener;
    }

    public void setBackListener(ActionListener listener)
    {
        this.backListener = listener;
    }

    public void draw(JFrame myFrame)
    {
        Container contentContainer = myFrame.getContentPane();
        int width = contentContainer.getWidth();
        int height = contentContainer.getHeight();
        contentContainer.setLayout(null);

        double scaleX = width / 1200.0;
        double scaleY = height / 800.0;

        // Portfolio
        JButton portfolioButton = new JButton();
        portfolioButton.setBounds((int) Math.round(87 * scaleX), (int) Math.round(228 * scaleY), (int) Math.round(360 * scaleX), (int) Math.round(360 * scaleY));
        portfolioButton.addActionListener(e ->
        {
            if (portfolioListener != null)
            {
                portfolioListener.actionPerformed(e);
            }
        });

        portfolioButton.setBorder(BorderFactory.createEmptyBorder());
        portfolioButton.setContentAreaFilled(false);
        portfolioButton.setFocusPainted(false);
        portfolioButton.setOpaque(false);
        myFrame.add(portfolioButton);

        // Stocks
        JButton stocksButton = new JButton();
        stocksButton.setBounds((int) Math.round(592 * scaleX), (int) Math.round(33 * scaleY), (int) Math.round(510 * scaleX), (int) Math.round(510 * scaleY));
        stocksButton.addActionListener(e ->
        {
            if (stocksListener != null)
            {
                stocksListener.actionPerformed(e);
            }
        });

        stocksButton.setBorder(BorderFactory.createEmptyBorder());
        stocksButton.setContentAreaFilled(false);
        stocksButton.setFocusPainted(false);
        stocksButton.setOpaque(false);
        myFrame.add(stocksButton);

        // News
        JButton newsButton = new JButton();
        newsButton.setBounds((int) Math.round(455 * scaleX), (int) Math.round(508 * scaleY), (int) Math.round(266 * scaleX), (int) Math.round(266 * scaleY));
        newsButton.addActionListener(e ->
        {
            if (newsListener != null)
            {
                newsListener.actionPerformed(e);
            }
        });

        newsButton.setBorder(BorderFactory.createEmptyBorder());
        newsButton.setContentAreaFilled(false);
        newsButton.setFocusPainted(false);
        newsButton.setOpaque(false);
        myFrame.add(newsButton);

        // Back
        JButton backButton = new JButton();
        backButton.setBounds((int) Math.round(14 * scaleX), (int) Math.round(681 * scaleY), (int) Math.round(185 * scaleX), (int) Math.round(104 * scaleY));
        backButton.addActionListener(e ->
        {
            if (backListener != null)
            {
                backListener.actionPerformed(e);
            }
        });

        backButton.setBorder(BorderFactory.createEmptyBorder());
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setOpaque(false);
        myFrame.add(backButton);

        // Background
        Image bgImage = new ImageIcon("src/main/java/Images/menuBackground.png").getImage();
        JComponent background = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        };
        background.setBounds(0, 0, width, height);
        myFrame.add(background);

        myFrame.validate();
        myFrame.repaint();
    }
}

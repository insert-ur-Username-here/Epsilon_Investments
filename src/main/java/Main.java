import View.Application.EpsilonInvestments;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        EpsilonInvestments application = new EpsilonInvestments();
        SwingUtilities.invokeLater(application::start);
    }
}

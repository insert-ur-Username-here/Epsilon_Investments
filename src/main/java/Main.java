import View.Application.EpsilonInvestments;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            EpsilonInvestments application =
                    new EpsilonInvestments();
            application.start();
        });
    }
}

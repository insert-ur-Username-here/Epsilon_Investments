import javax.swing.SwingUtilities;
import View.Application.EpsilonInvestments;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

public class Main
{
    public static void main(String[] args)
    {
        EpsilonInvestments application = new EpsilonInvestments();
        SwingUtilities.invokeLater(() -> application.start());
    }
}

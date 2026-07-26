import gui.MainDashboard;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // SwingUtilities.invokeLater ensures the GUI is built
        // on the Event Dispatch Thread — always do this in Swing.

        SwingUtilities.invokeLater(() -> new MainDashboard());

        System.out.println("  Launching GUI...");
    }
}

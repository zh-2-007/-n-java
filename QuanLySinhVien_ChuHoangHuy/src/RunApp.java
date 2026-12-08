import gui.FrmChinh;
import javax.swing.*;

public class RunApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Không thể đặt giao diện hệ thống: " + e.getMessage());
        }
        SwingUtilities.invokeLater(() -> new FrmChinh().setVisible(true));
    }
}

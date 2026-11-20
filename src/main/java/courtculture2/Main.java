package courtculture2;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
            CourtCultureFrame frame = context.getBean(CourtCultureFrame.class);
            frame.setVisible(true);
        });
    }
}
package com.cjlu.hrms;

import com.cjlu.hrms.db.DatabaseManager;
import com.cjlu.hrms.ui.LoginFrame;
import com.cjlu.hrms.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;

/** Entry point: sets up the look and feel, builds the object graph, shows the login window. */
public final class HrmsApplication {

    private HrmsApplication() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("This application needs a graphical environment.");
            System.exit(1);
        }
        Theme.install();
        SwingUtilities.invokeLater(HrmsApplication::start);
    }

    private static void start() {
        try {
            AppContext context = AppContext.bootstrap();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    context.databaseManager().shutdown();
                } catch (RuntimeException ignored) {
                    // Nothing useful can be done while the JVM is already shutting down.
                }
            }, "derby-shutdown"));

            new LoginFrame(context).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "The application could not start:\n" + e.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
            DatabaseManager.getInstance().shutdown();
        }
    }
}
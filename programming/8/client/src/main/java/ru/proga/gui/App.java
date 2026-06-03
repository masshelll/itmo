package ru.proga.gui;

import ru.proga.gui.controller.AuthController;
import ru.proga.gui.localization.Localization;
import ru.proga.gui.model.AppSession;
import ru.proga.gui.view.LoginDialog;
import ru.proga.gui.view.MainFrame;
import ru.proga.managers.ClientCredentials;
import ru.proga.managers.NetworkManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;

/**
 * Точка входа GUI-клиента.
 */
public final class App {
    private static final int DEFAULT_PORT = 50458;

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> startApplication(args));
    }

    private static void startApplication(String[] args) {
        setSystemLookAndFeel();

        String defaultHost = (args.length > 0) ? args[0] : "localhost";
        int defaultPort = (args.length > 1) ? parsePort(args[1]) : DEFAULT_PORT;

        NetworkManager networkManager = new NetworkManager();
        ClientCredentials credentials = new ClientCredentials("", "");
        AuthController authController = new AuthController(networkManager);

        LoginDialog loginDialog = new LoginDialog(
                null,
                authController,
                networkManager,
                credentials,
                defaultHost,
                defaultPort
        );
        loginDialog.setVisible(true);

        AppSession session = loginDialog.getSession();
        if (session == null) {
            closeQuietly(networkManager);
            return;
        }

        MainFrame mainFrame = new MainFrame(session);
        mainFrame.setDefaultCloseOperation(MainFrame.EXIT_ON_CLOSE);
        mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                closeQuietly(session);
            }
        });
        mainFrame.setVisible(true);
    }

    private static int parsePort(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    null,
                    Localization.format("app.warning.port", DEFAULT_PORT),
                    Localization.get("app.warning.title"),
                    JOptionPane.WARNING_MESSAGE
            );
            return DEFAULT_PORT;
        }
    }

    private static void closeQuietly(AutoCloseable closeable) {
        try {
            closeable.close();
        } catch (Exception ignored) {
        }
    }

    private static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}

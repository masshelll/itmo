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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Точка входа GUI-клиента.
 */
public final class App {
    private static final int DEFAULT_PORT = 50450;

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

        showLogin(networkManager, authController, credentials, defaultHost, defaultPort);
    }

    private static void showLogin(
            NetworkManager networkManager,
            AuthController authController,
            ClientCredentials credentials,
            String defaultHost,
            int defaultPort
    ) {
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
        mainFrame.setDefaultCloseOperation(MainFrame.DISPOSE_ON_CLOSE);
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                closeQuietly(session);
                if (mainFrame.returnToLogin()) {
                    showLogin(networkManager, authController, credentials, defaultHost, defaultPort);
                } else {
                    closeQuietly(networkManager);
                }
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

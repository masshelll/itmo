package ru.proga.gui.view;

import ru.proga.gui.controller.AuthController;
import ru.proga.gui.localization.Localization;
import ru.proga.gui.util.FormLabels;
import ru.proga.gui.localization.LocaleSelectorPanel;
import ru.proga.gui.model.AppSession;
import ru.proga.managers.ClientCredentials;
import ru.proga.managers.NetworkManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/**
 * Окно входа и регистрации.
 * Пока пользователь не войдёт успешно, главное окно не открывается.
 */
public class LoginDialog extends JDialog {
    private static final int FIELD_COLUMNS = 18;

    private final AuthController authController;
    private final ClientCredentials credentials;
    private final NetworkManager networkManager;

    private final JTextField hostField;
    private final JTextField portField;
    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final JLabel hostLabel;
    private final JLabel portLabel;
    private final JLabel loginLabel;
    private final JLabel passwordLabel;
    private final JLabel statusLabel;
    private final JButton loginButton;
    private final JButton registerButton;
    private final LocaleSelectorPanel localeSelectorPanel;
    private final Runnable localeListener = this::refreshLocale;

    private AppSession session;

    public LoginDialog(
            Window owner,
            AuthController authController,
            NetworkManager networkManager,
            ClientCredentials credentials,
            String defaultHost,
            int defaultPort
    ) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.authController = authController;
        this.networkManager = networkManager;
        this.credentials = credentials;

        hostField = new JTextField(defaultHost, FIELD_COLUMNS);
        portField = new JTextField(String.valueOf(defaultPort), 6);
        loginField = new JTextField(FIELD_COLUMNS);
        passwordField = new JPasswordField(FIELD_COLUMNS);
        hostLabel = new JLabel();
        portLabel = new JLabel();
        loginLabel = new JLabel();
        passwordLabel = new JLabel();
        statusLabel = new JLabel(" ");
        loginButton = new JButton();
        registerButton = new JButton();
        localeSelectorPanel = new LocaleSelectorPanel();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        add(buildContent(), BorderLayout.CENTER);

        refreshLocale();
        Localization.addLocaleChangeListener(localeListener);

        pack();
        setLocationRelativeTo(owner);

        loginButton.addActionListener(e -> runAuth("login"));
        registerButton.addActionListener(e -> runAuth("register"));
    }

    /**
     * @return сессия после успешного входа; {@code null}, если диалог закрыли без входа
     */
    public AppSession getSession() {
        return session;
    }

    private void refreshLocale() {
        setTitle(Localization.get("login.title"));
        FormLabels.setRequired(loginLabel, "login.login");
        FormLabels.setRequired(passwordLabel, "login.password");
        loginButton.setText(Localization.get("login.button.login"));
        registerButton.setText(Localization.get("login.button.register"));
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel north = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        north.add(localeSelectorPanel);
        root.add(north, BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(buildButtons(), BorderLayout.NORTH);
        south.add(statusLabel, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints label = new GridBagConstraints();
        label.anchor = GridBagConstraints.LINE_END;
        label.insets = new Insets(4, 4, 4, 8);

        GridBagConstraints field = new GridBagConstraints();
        field.gridwidth = GridBagConstraints.REMAINDER;
        field.fill = GridBagConstraints.HORIZONTAL;
        field.weightx = 1.0;
        field.insets = new Insets(4, 0, 4, 4);

        addRow(form, label, field, 2, loginLabel, loginField);
        addRow(form, label, field, 3, passwordLabel, passwordField);
        return form;
    }

    private static void addRow(
            JPanel form,
            GridBagConstraints labelStyle,
            GridBagConstraints fieldStyle,
            int row,
            JLabel caption,
            java.awt.Component input
    ) {
        labelStyle.gridy = row;
        fieldStyle.gridy = row;
        form.add(caption, labelStyle);
        form.add(input, fieldStyle);
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panel.add(loginButton);
        panel.add(registerButton);
        return panel;
    }

    private void runAuth(String mode) {
        setFormEnabled(false);
        statusLabel.setText(Localization.get("login.status.connecting"));

        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            finishWithError(Localization.get("login.error.port.number"));
            return;
        }

        String login = loginField.getText();
        char[] passwordChars = passwordField.getPassword();

        new SwingWorker<AuthController.AuthResult, Void>() {
            @Override
            protected AuthController.AuthResult doInBackground() {
                String password = new String(passwordChars);
                if ("login".equals(mode)) {
                    return authController.login(host, port, login, password);
                }
                return authController.register(host, port, login, password);
            }

            @Override
            protected void done() {
                String password = new String(passwordChars);
                java.util.Arrays.fill(passwordChars, '\0');
                setFormEnabled(true);
                try {
                    AuthController.AuthResult result = get();
                    if (result.success()) {
                        onAuthSuccess(host, port, login.trim(), password);
                    } else {
                        statusLabel.setText(result.message());
                    }
                } catch (Exception e) {
                    finishWithError(Localization.format("login.error.generic", e.getMessage()));
                }
            }
        }.execute();
    }

    private void onAuthSuccess(String host, int port, String login, String password) {
        credentials.setLogin(login.trim());
        credentials.setPassword(password);
        session = AppSession.create(networkManager, credentials, host, port);
        statusLabel.setText(Localization.get("login.status.success"));
        Localization.removeLocaleChangeListener(localeListener);
        dispose();
    }

    private void finishWithError(String message) {
        setFormEnabled(true);
        statusLabel.setText(message);
    }

    private void setFormEnabled(boolean enabled) {
        hostField.setEnabled(enabled);
        portField.setEnabled(enabled);
        loginField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }
}

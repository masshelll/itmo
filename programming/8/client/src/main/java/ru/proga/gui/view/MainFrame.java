package ru.proga.gui.view;

import ru.proga.gui.controller.CommandController;
import ru.proga.gui.model.AppSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Главное окно приложения (открывается только после успешного входа).
 */
public class MainFrame extends JFrame {
    private static final int DEFAULT_WIDTH = 1100;
    private static final int DEFAULT_HEIGHT = 700;
    private static final int DIVIDER_LOCATION = 520;

    private final AppSession session;
    private final JLabel userLabel;
    private final JLabel statusLabel;
    private final RouteTablePanel routeTablePanel;

    public MainFrame(AppSession session) {
        super("Маршруты");
        this.session = session;

        CommandController commandController = new CommandController(session);
        routeTablePanel = new RouteTablePanel(commandController, this::setStatusText);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(800, 500));
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setLocationRelativeTo(null);

        userLabel = new JLabel();
        statusLabel = new JLabel("Подключено к " + session.host() + ":" + session.port());
        updateUserLabel();

        add(buildContent(), BorderLayout.CENTER);

        routeTablePanel.reloadAsync();
    }

    public AppSession session() {
        return session;
    }

    public RouteTablePanel routeTablePanel() {
        return routeTablePanel;
    }

    private void setStatusText(String text) {
        statusLabel.setText(text != null ? text : "");
    }

    private void updateUserLabel() {
        userLabel.setText("Пользователь: " + session.credentials().getLogin());
        userLabel.setFont(userLabel.getFont().deriveFont(Font.BOLD));
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        top.add(userLabel, BorderLayout.WEST);

        JLabel connectionLabel = new JLabel(
                session.host() + ":" + session.port(),
                SwingConstants.RIGHT
        );
        top.add(connectionLabel, BorderLayout.EAST);
        return top;
    }

    private JSplitPane buildCenter() {
        JPanel canvasPlaceholder = createPlaceholderPanel(
                "Визуализация",
                "Здесь будет RouteCanvasPanel"
        );

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                routeTablePanel,
                canvasPlaceholder
        );
        split.setResizeWeight(0.55);
        split.setDividerLocation(DIVIDER_LOCATION);
        split.setOneTouchExpandable(true);
        return split;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout(8, 0));

        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        bottom.add(statusLabel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton exitButton = new JButton("Выход");
        exitButton.addActionListener(e -> dispose());
        actions.add(exitButton);
        bottom.add(actions, BorderLayout.EAST);

        return bottom;
    }

    private static JPanel createPlaceholderPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel label = new JLabel(
                "<html><center>" + subtitle + "</center></html>",
                SwingConstants.CENTER
        );
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }
}

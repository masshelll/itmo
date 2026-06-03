package ru.proga.gui.view;

import ru.proga.gui.controller.CommandController;
import ru.proga.gui.localization.Localization;
import ru.proga.gui.localization.LocaleSelectorPanel;
import ru.proga.gui.model.AppSession;
import ru.proga.utility.Route;

import javax.swing.BorderFactory;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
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
import java.util.List;

/**
 * Главное окно приложения (открывается только после успешного входа).
 */
public class MainFrame extends JFrame {
    private static final int DEFAULT_WIDTH = 1100;
    private static final int DEFAULT_HEIGHT = 700;
    private static final int DIVIDER_LOCATION = 520;
    private static final int POLL_INTERVAL_MS = 3000;

    private final AppSession session;
    private final JLabel userLabel;
    private final JLabel statusLabel;
    private final RouteTablePanel routeTablePanel;
    private final RouteCanvasPanel routeCanvasPanel;
    private final LocaleSelectorPanel localeSelectorPanel;
    private final JButton exitButton;
    private final Runnable localeListener = this::refreshLocale;
    private Timer pollTimer;

    public MainFrame(AppSession session) {
        super();
        this.session = session;

        CommandController commandController = new CommandController(session);
        routeCanvasPanel = new RouteCanvasPanel();
        routeTablePanel = new RouteTablePanel(commandController, this::setStatusText);
        routeTablePanel.setRoutesDisplayListener(routes -> routeCanvasPanel.setRoutes(routes));
        localeSelectorPanel = new LocaleSelectorPanel();
        userLabel = new JLabel();
        statusLabel = new JLabel();
        exitButton = new JButton();

        wireTableCanvasSelection();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(800, 500));
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setLocationRelativeTo(null);

        add(buildContent(), BorderLayout.CENTER);

        refreshLocale();
        Localization.addLocaleChangeListener(localeListener);

        routeTablePanel.reloadAsync();
        startPolling();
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

    private void refreshLocale() {
        setTitle(Localization.get("app.title"));
        userLabel.setText(Localization.format("main.user", session.credentials().getLogin()));
        userLabel.setFont(userLabel.getFont().deriveFont(Font.BOLD));
        statusLabel.setText(Localization.format("main.connected", session.host(), session.port()));
        exitButton.setText(Localization.get("main.exit"));
        routeCanvasPanel.setBorder(BorderFactory.createTitledBorder(Localization.get("main.visualization")));
        routeTablePanel.refreshLocale();
    }

    private void wireTableCanvasSelection() {
        routeTablePanel.table().getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) {
                    return;
                }
                int row = routeTablePanel.table().getSelectedRow();
                if (row < 0) {
                    routeCanvasPanel.setSelectedRouteId(null);
                    return;
                }
                Route route = routeTablePanel.tableModel().getRouteAt(row);
                if (route != null) {
                    routeCanvasPanel.setSelectedRouteId(route.getId());
                }
            }
        });

        routeCanvasPanel.setRouteClickListener(route -> {
            List<Route> displayed = routeTablePanel.tableModel().getDisplayedRoutes();
            for (int i = 0; i < displayed.size(); i++) {
                if (displayed.get(i).getId() == route.getId()) {
                    routeTablePanel.table().setRowSelectionInterval(i, i);
                    routeTablePanel.table().scrollRectToVisible(
                            routeTablePanel.table().getCellRect(i, 0, true)
                    );
                    break;
                }
            }
        });

        routeCanvasPanel.setRouteEditListener(routeTablePanel::openEditDialog);
    }

    private void startPolling() {
        pollTimer = new Timer(POLL_INTERVAL_MS, e -> routeTablePanel.pollRefreshAsync());
        pollTimer.setRepeats(true);
        pollTimer.start();
    }

    @Override
    public void dispose() {
        if (pollTimer != null) {
            pollTimer.stop();
        }
        Localization.removeLocaleChangeListener(localeListener);
        routeTablePanel.dispose();
        super.dispose();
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

        JPanel east = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        east.add(new JLabel(session.host() + ":" + session.port(), SwingConstants.RIGHT));
        east.add(localeSelectorPanel);
        top.add(east, BorderLayout.EAST);
        return top;
    }

    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                routeTablePanel,
                routeCanvasPanel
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
        exitButton.addActionListener(e -> dispose());
        actions.add(exitButton);
        bottom.add(actions, BorderLayout.EAST);

        return bottom;
    }

}

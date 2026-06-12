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
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/**
 * Главное окно приложения.
 */
public class MainFrame extends JFrame {
    private static final int DEFAULT_WIDTH = 1100;
    private static final int DEFAULT_HEIGHT = 700;
    private static final int DIVIDER_LOCATION = 520;
    private static final int POLL_INTERVAL_MS = 3000;
    private static final int STATUS_AREA_ROWS = 4;
    private static final int STATUS_PANEL_HEIGHT = 88;

    private final AppSession session;
    private final JLabel userLabel;
    private final JTextArea statusArea;
    private final JScrollPane statusScroll;
    private final RouteTablePanel routeTablePanel;
    private final RouteCanvasPanel routeCanvasPanel;
    private final LocaleSelectorPanel localeSelectorPanel;
    private final JButton exitButton;
    private final Runnable localeListener = this::refreshLocale;
    private Timer pollTimer;
    private boolean returnToLogin;

    public MainFrame(AppSession session) {
        super();
        this.session = session;

        CommandController commandController = new CommandController(session);
        routeCanvasPanel = new RouteCanvasPanel();
        routeTablePanel = new RouteTablePanel(commandController, this::setStatusText);
        routeTablePanel.setRoutesDisplayListener(routes -> routeCanvasPanel.setRoutes(routes));
        localeSelectorPanel = new LocaleSelectorPanel();
        userLabel = new JLabel();
        statusArea = new JTextArea(STATUS_AREA_ROWS, 20);
        statusArea.setEditable(false);
        statusArea.setLineWrap(false);
        statusArea.setWrapStyleWord(false);
        statusArea.setMargin(new java.awt.Insets(4, 6, 4, 6));
        statusScroll = new JScrollPane(
                statusArea,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        statusScroll.setPreferredSize(new Dimension(0, STATUS_PANEL_HEIGHT));
        statusScroll.getHorizontalScrollBar().setUnitIncrement(24);
        exitButton = new JButton();

        wireTableCanvasSelection();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(800, 500));
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setLocationRelativeTo(null);

        add(buildContent(), BorderLayout.CENTER);

        refreshLocale();
        Localization.addLocaleChangeListener(localeListener);

        setStatusText(Localization.format("main.connected", session.host(), session.port()));
        routeTablePanel.reloadAsync();
        startPolling();
    }

    public AppSession session() {
        return session;
    }

    public RouteTablePanel routeTablePanel() {
        return routeTablePanel;
    }

    public boolean returnToLogin() {
        return returnToLogin;
    }

    private void setStatusText(String text) {
        statusArea.setText(text != null ? text : "");
        statusArea.setCaretPosition(0);
    }

    private void refreshLocale() {
        setTitle(Localization.get("app.title"));
        userLabel.setText(Localization.format("main.user", session.credentials().getLogin()));
        userLabel.setFont(userLabel.getFont().deriveFont(Font.BOLD));
        statusScroll.setBorder(BorderFactory.createTitledBorder(Localization.get("main.statusOutput")));
        exitButton.setText(Localization.get("main.exit"));
        routeCanvasPanel.setBorder(BorderFactory.createTitledBorder(Localization.get("main.visualization")));
        routeCanvasPanel.refreshLocale();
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
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        top.add(userLabel, BorderLayout.WEST);
        top.add(routeTablePanel.getCommandToolbar(), BorderLayout.CENTER);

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
        bottom.add(statusScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        exitButton.addActionListener(e -> {
            returnToLogin = true;
            dispose();
        });
        actions.add(exitButton);
        bottom.add(actions, BorderLayout.EAST);

        return bottom;
    }

}

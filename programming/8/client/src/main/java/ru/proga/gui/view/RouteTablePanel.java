package ru.proga.gui.view;

import ru.proga.gui.controller.CommandController;
import ru.proga.gui.localization.Localization;
import ru.proga.gui.model.RouteStreamProcessor;
import ru.proga.gui.model.RouteTableModel;
import ru.proga.utility.Route;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

/**
 * Таблица маршрутов и кнопки команд.
 */
public class RouteTablePanel extends JPanel {
    private final RouteTableModel tableModel = new RouteTableModel();
    private final JTable table = new JTable(tableModel);
    private final CommandController commandController;
    private final Consumer<String> statusConsumer;
    private final JButton refreshButton;
    private final JButton infoButton;
    private final JButton checkIdButton;
    private final JButton clearButton;
    private final JButton removeByIdButton;
    private final JButton historyButton;
    private final JButton helpButton;
    private final JButton groupByCoordinatesButton;
    private final JButton printDistanceButton;
    private final JButton filterDistanceButton;
    private final JButton addButton;
    private final JButton editButton;
    private final JButton addIfMinButton;
    private final JButton removeGreaterButton;
    private final JButton executeScriptButton;
    private final JLabel hintLabel;
    private JPanel commandButtonsPanel;
    private JScrollPane commandToolbarScroll;
    private JLabel filterColumnLabel;
    private JComboBox<String> filterColumnCombo;
    private JLabel filterValueLabel;
    private JTextField filterValueField;
    private JLabel sortColumnLabel;
    private JComboBox<String> sortColumnCombo;
    private JLabel sortOrderLabel;
    private JComboBox<String> sortOrderCombo;
    private JButton applyStreamButton;
    private JButton resetStreamButton;
    private final Runnable localeListener = this::refreshLocale;
    private Consumer<List<Route>> routesDisplayListener;
    private volatile boolean loading;

    public void setRoutesDisplayListener(Consumer<List<Route>> listener) {
        this.routesDisplayListener = listener;
    }

    public RouteTablePanel(CommandController commandController, Consumer<String> statusConsumer) {
        super(new BorderLayout(4, 4));
        this.commandController = commandController;
        this.statusConsumer = statusConsumer;

        refreshButton = new JButton();
        infoButton = new JButton();
        checkIdButton = new JButton();
        clearButton = new JButton();
        removeByIdButton = new JButton();
        historyButton = new JButton();
        helpButton = new JButton();
        groupByCoordinatesButton = new JButton();
        printDistanceButton = new JButton();
        filterDistanceButton = new JButton();
        addButton = new JButton();
        editButton = new JButton();
        addIfMinButton = new JButton();
        removeGreaterButton = new JButton();
        executeScriptButton = new JButton();
        hintLabel = new JLabel();

        setBorder(BorderFactory.createTitledBorder(""));

        table.setAutoCreateRowSorter(false);
        table.setRowHeight(22);
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(51, 153, 255));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setToolTipText("");
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                Component cell = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );
                if (isSelected) {
                    cell.setBackground(table.getSelectionBackground());
                    cell.setForeground(table.getSelectionForeground());
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                if (cell instanceof JComponent jc) {
                    if (column == RouteTableModel.CREATION_DATE_COLUMN) {
                        jc.setToolTipText(tableModel.creationDateTooltip(row));
                    } else {
                        jc.setToolTipText(null);
                    }
                }
                return cell;
            }
        });
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);

        refreshButton.addActionListener(e -> reloadAsync());
        infoButton.addActionListener(e -> runCommandAsync("info", null, null));
        checkIdButton.addActionListener(e -> runCommandAsync("check_id", null, null));
        clearButton.addActionListener(e -> runCommandAsync("clear", null, this::reloadAsync));
        removeByIdButton.addActionListener(e -> removeSelectedAsync());
        historyButton.addActionListener(e -> runCommandAsync("history", null, null));
        helpButton.addActionListener(e -> runCommandAsync("help", null, null));
        groupByCoordinatesButton.addActionListener(e ->
                runCommandAsync("group_counting_by_coordinates", null, null));
        printDistanceButton.addActionListener(e ->
                runCommandAsync("print_field_ascending_distance", null, null));
        filterDistanceButton.addActionListener(e -> filterLessThanDistanceAsync());
        addButton.addActionListener(e -> openAddDialog());
        editButton.addActionListener(e -> openEditDialogForSelectedRow());
        addIfMinButton.addActionListener(e -> openRouteFormDialog(RouteFormDialog.Mode.ADD_IF_MIN));
        removeGreaterButton.addActionListener(e -> openRouteFormDialog(RouteFormDialog.Mode.REMOVE_GREATER));
        executeScriptButton.addActionListener(e -> runExecuteScriptAsync());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openEditDialogForSelectedRow();
                }
            }
        });

        filterColumnLabel = new JLabel();
        filterColumnCombo = new JComboBox<>();
        filterValueLabel = new JLabel();
        filterValueField = new JTextField(12);
        sortColumnLabel = new JLabel();
        sortColumnCombo = new JComboBox<>();
        sortOrderLabel = new JLabel();
        sortOrderCombo = new JComboBox<>();
        applyStreamButton = new JButton();
        resetStreamButton = new JButton();
        applyStreamButton.addActionListener(e -> applyStreamFromUi());
        resetStreamButton.addActionListener(e -> resetStreamView());

        add(buildNorthPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshLocale();
        Localization.addLocaleChangeListener(localeListener);
    }

    public void dispose() {
        Localization.removeLocaleChangeListener(localeListener);
        tableModel.dispose();
    }

    public RouteTableModel tableModel() {
        return tableModel;
    }

    public JTable table() {
        return table;
    }

    public void refreshLocale() {
        setBorder(BorderFactory.createTitledBorder(Localization.get("table.title")));
        refreshButton.setText(Localization.get("table.refresh"));
        infoButton.setText(Localization.get("table.info"));
        checkIdButton.setText(Localization.get("table.checkId"));
        clearButton.setText(Localization.get("table.clear"));
        removeByIdButton.setText(Localization.get("table.removeById"));
        historyButton.setText(Localization.get("table.history"));
        helpButton.setText(Localization.get("table.help"));
        groupByCoordinatesButton.setText(Localization.get("table.groupByCoordinates"));
        printDistanceButton.setText(Localization.get("table.printDistance"));
        filterDistanceButton.setText(Localization.get("table.filterDistance"));
        addButton.setText(Localization.get("table.add"));
        editButton.setText(Localization.get("table.edit"));
        addIfMinButton.setText(Localization.get("table.addIfMin"));
        removeGreaterButton.setText(Localization.get("table.removeGreater"));
        executeScriptButton.setText(Localization.get("table.executeScript"));
        hintLabel.setText(Localization.get("table.hint"));
        filterColumnLabel.setText(Localization.get("table.stream.filterColumn"));
        filterValueLabel.setText(Localization.get("table.stream.filterValue"));
        sortColumnLabel.setText(Localization.get("table.stream.sortColumn"));
        sortOrderLabel.setText(Localization.get("table.stream.sortOrder"));
        applyStreamButton.setText(Localization.get("table.stream.apply"));
        resetStreamButton.setText(Localization.get("table.stream.reset"));
        refillColumnCombos();
        if (commandButtonsPanel != null) {
            commandButtonsPanel.revalidate();
            updateToolbarScrollHeight();
        }
    }

    public void pollRefreshAsync() {
        if (loading) {
            return;
        }
        reloadAsync(true);
    }

    public void reloadAsync() {
        reloadAsync(false);
    }

    private void reloadAsync(boolean silent) {
        loading = true;
        if (!silent) {
            setControlsEnabled(false);
            statusConsumer.accept(Localization.get("table.loading"));
        }

        new SwingWorker<CommandController.ShowResult, Void>() {
            @Override
            protected CommandController.ShowResult doInBackground() {
                return commandController.show();
            }

            @Override
            protected void done() {
                loading = false;
                if (!silent) {
                    setControlsEnabled(true);
                }
                try {
                    CommandController.ShowResult result = get();
                    if (result.success()) {
                        if (silent) {
                            boolean serverDataChanged =
                                    tableModel.replaceAllRoutesIfChanged(result.routes());
                            boolean viewChanged = applyStreamFromUiIfChanged();
                            if (serverDataChanged || viewChanged) {
                                notifyRoutesDisplayed();
                            }
                        } else {
                            tableModel.setAllRoutes(result.routes());
                            applyStreamFromUiQuiet();
                            if (result.message() == null || result.message().isBlank()) {
                                statusConsumer.accept(Localization.format(
                                        "table.loaded",
                                        tableModel.displayedRouteCount()
                                ));
                            } else {
                                statusConsumer.accept(result.message());
                            }
                        }
                    } else if (!silent) {
                        statusConsumer.accept(result.message());
                    }
                } catch (Exception e) {
                    if (!silent) {
                        statusConsumer.accept(Localization.format("table.error", e.getMessage()));
                    }
                }
            }
        }.execute();
    }

    private JPanel buildNorthPanel() {
        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.add(buildToolbar(), BorderLayout.NORTH);
        north.add(buildStreamFilterPanel(), BorderLayout.CENTER);
        return north;
    }

    private JPanel buildStreamFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(Localization.get("table.stream.title")));

        GridBagConstraints labelStyle = new GridBagConstraints();
        labelStyle.anchor = GridBagConstraints.LINE_END;
        labelStyle.insets = new Insets(2, 4, 2, 4);

        GridBagConstraints fieldStyle = new GridBagConstraints();
        fieldStyle.fill = GridBagConstraints.HORIZONTAL;
        fieldStyle.weightx = 0.3;
        fieldStyle.insets = new Insets(2, 0, 2, 8);

        int row = 0;
        addStreamRow(panel, labelStyle, fieldStyle, row++, filterColumnLabel, filterColumnCombo);
        addStreamRow(panel, labelStyle, fieldStyle, row++, filterValueLabel, filterValueField);
        addStreamRow(panel, labelStyle, fieldStyle, row++, sortColumnLabel, sortColumnCombo);
        addStreamRow(panel, labelStyle, fieldStyle, row, sortOrderLabel, sortOrderCombo);

        GridBagConstraints buttonStyle = new GridBagConstraints();
        buttonStyle.gridx = 2;
        buttonStyle.gridy = 0;
        buttonStyle.gridheight = 4;
        buttonStyle.anchor = GridBagConstraints.NORTH;
        buttonStyle.insets = new Insets(2, 4, 2, 4);
        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.add(applyStreamButton);
        buttons.add(Box.createVerticalStrut(4));
        buttons.add(resetStreamButton);
        panel.add(buttons, buttonStyle);

        return panel;
    }

    private static void addStreamRow(
            JPanel panel,
            GridBagConstraints labelStyle,
            GridBagConstraints fieldStyle,
            int row,
            JLabel label,
            java.awt.Component field
    ) {
        labelStyle.gridy = row;
        fieldStyle.gridy = row;
        labelStyle.gridx = 0;
        fieldStyle.gridx = 1;
        panel.add(label, labelStyle);
        panel.add(field, fieldStyle);
    }

    private void refillColumnCombos() {
        int filterIndex = filterColumnCombo.getSelectedIndex();
        int sortIndex = sortColumnCombo.getSelectedIndex();
        int orderIndex = sortOrderCombo.getSelectedIndex();

        filterColumnCombo.removeAllItems();
        filterColumnCombo.addItem(Localization.get("table.stream.noFilter"));
        for (int i = 0; i < RouteTableModel.columnCount(); i++) {
            filterColumnCombo.addItem(Localization.get(RouteTableModel.columnKey(i)));
        }

        sortColumnCombo.removeAllItems();
        for (int i = 0; i < RouteTableModel.columnCount(); i++) {
            sortColumnCombo.addItem(Localization.get(RouteTableModel.columnKey(i)));
        }

        sortOrderCombo.removeAllItems();
        sortOrderCombo.addItem(Localization.get("table.stream.asc"));
        sortOrderCombo.addItem(Localization.get("table.stream.desc"));

        if (filterIndex >= 0 && filterIndex < filterColumnCombo.getItemCount()) {
            filterColumnCombo.setSelectedIndex(filterIndex);
        }
        if (sortIndex >= 0 && sortIndex < sortColumnCombo.getItemCount()) {
            sortColumnCombo.setSelectedIndex(sortIndex);
        } else if (sortColumnCombo.getItemCount() > 0) {
            sortColumnCombo.setSelectedIndex(0);
        }
        if (orderIndex >= 0 && orderIndex < sortOrderCombo.getItemCount()) {
            sortOrderCombo.setSelectedIndex(orderIndex);
        }
    }

    /** Применить Streams без повторного статуса (уже показан «загружено»). */
    private void applyStreamFromUiQuiet() {
        int filterColumn = RouteStreamProcessor.NO_FILTER_COLUMN;
        if (filterColumnCombo.getSelectedIndex() > 0) {
            filterColumn = filterColumnCombo.getSelectedIndex() - 1;
        }
        int sortColumn = Math.max(0, sortColumnCombo.getSelectedIndex());
        boolean ascending = sortOrderCombo.getSelectedIndex() != 1;
        tableModel.applyStreamView(filterColumn, filterValueField.getText(), sortColumn, ascending);
        notifyRoutesDisplayed();
    }

    /** @return {@code true}, если отображаемый список изменился */
    private boolean applyStreamFromUiIfChanged() {
        int filterColumn = RouteStreamProcessor.NO_FILTER_COLUMN;
        if (filterColumnCombo.getSelectedIndex() > 0) {
            filterColumn = filterColumnCombo.getSelectedIndex() - 1;
        }
        int sortColumn = Math.max(0, sortColumnCombo.getSelectedIndex());
        boolean ascending = sortOrderCombo.getSelectedIndex() != 1;
        return tableModel.applyStreamViewIfChanged(
                filterColumn,
                filterValueField.getText(),
                sortColumn,
                ascending
        );
    }

    private void applyStreamFromUi() {
        int filterColumn = RouteStreamProcessor.NO_FILTER_COLUMN;
        if (filterColumnCombo.getSelectedIndex() > 0) {
            filterColumn = filterColumnCombo.getSelectedIndex() - 1;
        }
        int sortColumn = Math.max(0, sortColumnCombo.getSelectedIndex());
        boolean ascending = sortOrderCombo.getSelectedIndex() != 1;

        applyStreamFromUiQuiet();
        statusConsumer.accept(Localization.format(
                "table.stream.applied",
                tableModel.displayedRouteCount(),
                tableModel.allRouteCount()
        ));
    }

    private void resetStreamView() {
        filterColumnCombo.setSelectedIndex(0);
        filterValueField.setText("");
        if (sortColumnCombo.getItemCount() > 0) {
            sortColumnCombo.setSelectedIndex(0);
        }
        sortOrderCombo.setSelectedIndex(0);
        tableModel.applyStreamView(RouteStreamProcessor.NO_FILTER_COLUMN, "", 0, true);
        statusConsumer.accept(Localization.format(
                "table.stream.resetDone",
                tableModel.displayedRouteCount()
        ));
        notifyRoutesDisplayed();
    }

    private void notifyRoutesDisplayed() {
        if (routesDisplayListener != null) {
            routesDisplayListener.accept(tableModel.getDisplayedRoutes());
        }
    }

    private JComponent buildToolbar() {
        commandButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        commandButtonsPanel.add(refreshButton);
        commandButtonsPanel.add(addButton);
        commandButtonsPanel.add(editButton);
        commandButtonsPanel.add(addIfMinButton);
        commandButtonsPanel.add(removeGreaterButton);
        commandButtonsPanel.add(executeScriptButton);
        commandButtonsPanel.add(infoButton);
        commandButtonsPanel.add(checkIdButton);
        commandButtonsPanel.add(clearButton);
        commandButtonsPanel.add(removeByIdButton);
        commandButtonsPanel.add(historyButton);
        commandButtonsPanel.add(helpButton);
        commandButtonsPanel.add(groupByCoordinatesButton);
        commandButtonsPanel.add(printDistanceButton);
        commandButtonsPanel.add(filterDistanceButton);

        commandToolbarScroll = new JScrollPane(commandButtonsPanel);
        commandToolbarScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        commandToolbarScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        commandToolbarScroll.setBorder(BorderFactory.createEmptyBorder());
        commandToolbarScroll.getHorizontalScrollBar().setUnitIncrement(24);
        updateToolbarScrollHeight();

        JPanel wrapper = new JPanel(new BorderLayout(0, 4));
        wrapper.add(commandToolbarScroll, BorderLayout.CENTER);

        JPanel hintRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hintRow.add(hintLabel);
        wrapper.add(hintRow, BorderLayout.SOUTH);
        return wrapper;
    }

    private void updateToolbarScrollHeight() {
        if (commandButtonsPanel == null || commandToolbarScroll == null) {
            return;
        }
        int buttonsHeight = commandButtonsPanel.getPreferredSize().height;
        int scrollBarHeight = commandToolbarScroll.getHorizontalScrollBar().getPreferredSize().height;
        commandToolbarScroll.setPreferredSize(new Dimension(0, buttonsHeight + scrollBarHeight));
        commandToolbarScroll.revalidate();
    }

    private void setControlsEnabled(boolean enabled) {
        for (Component component : new Component[]{
                refreshButton, addButton, editButton, addIfMinButton, removeGreaterButton, executeScriptButton,
                infoButton, checkIdButton, clearButton, removeByIdButton,
                historyButton, helpButton, groupByCoordinatesButton, printDistanceButton, filterDistanceButton,
                filterColumnCombo, filterValueField, sortColumnCombo, sortOrderCombo,
                applyStreamButton, resetStreamButton
        }) {
            component.setEnabled(enabled);
        }
    }

    private void filterLessThanDistanceAsync() {
        String distance = JOptionPane.showInputDialog(
                this,
                Localization.get("table.filter.prompt"),
                Localization.get("table.filter.title"),
                JOptionPane.QUESTION_MESSAGE
        );
        if (distance == null) {
            return;
        }
        if (distance.isBlank()) {
            statusConsumer.accept(Localization.get("table.filter.empty"));
            return;
        }
        runCommandAsync("filter_less_than_distance", distance.trim(), null);
    }

    private void removeSelectedAsync() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            statusConsumer.accept(Localization.get("table.remove.noSelection"));
            return;
        }

        Route selected = tableModel.getRouteAt(viewRow);
        if (selected == null) {
            statusConsumer.accept(Localization.get("table.remove.noSelection"));
            return;
        }

        runCommandAsync("remove_by_id", String.valueOf(selected.getId()), this::reloadAsync);
    }

    public void openEditDialog(Route route) {
        if (route == null) {
            statusConsumer.accept(Localization.get("table.edit.noSelection"));
            return;
        }
        RouteFormDialog dialog = new RouteFormDialog(
                SwingUtilities.getWindowAncestor(this),
                RouteFormDialog.Mode.EDIT,
                route
        );
        dialog.setVisible(true);
        Route result = dialog.getResultRoute();
        if (result != null) {
            submitUpdateAsync(route.getId(), result);
        }
    }

    private void openEditDialogForSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            statusConsumer.accept(Localization.get("table.edit.noSelection"));
            return;
        }
        openEditDialog(tableModel.getRouteAt(viewRow));
    }

    private void openAddDialog() {
        openRouteFormDialog(RouteFormDialog.Mode.ADD);
    }

    private void openRouteFormDialog(RouteFormDialog.Mode mode) {
        RouteFormDialog dialog = new RouteFormDialog(
                SwingUtilities.getWindowAncestor(this),
                mode,
                null
        );
        dialog.setVisible(true);
        Route result = dialog.getResultRoute();
        if (result == null) {
            return;
        }
        switch (mode) {
            case ADD -> submitAddAsync(result);
            case ADD_IF_MIN -> submitAddIfMinAsync(result);
            case REMOVE_GREATER -> submitRemoveGreaterAsync(result);
            default -> {
            }
        }
    }

    private void submitAddIfMinAsync(Route route) {
        setControlsEnabled(false);
        statusConsumer.accept(Localization.format("table.command.running", "add_if_min"));

        new SwingWorker<CommandController.ExecuteResult, Void>() {
            @Override
            protected CommandController.ExecuteResult doInBackground() {
                return commandController.addIfMin(route);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    handleRouteCommandResult(get(), "add_if_min");
                } catch (Exception e) {
                    statusConsumer.accept(Localization.format("table.error", e.getMessage()));
                }
            }
        }.execute();
    }

    private void submitRemoveGreaterAsync(Route route) {
        setControlsEnabled(false);
        statusConsumer.accept(Localization.format("table.command.running", "remove_greater"));

        new SwingWorker<CommandController.ExecuteResult, Void>() {
            @Override
            protected CommandController.ExecuteResult doInBackground() {
                return commandController.removeGreater(route);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    handleRouteCommandResult(get(), "remove_greater");
                } catch (Exception e) {
                    statusConsumer.accept(Localization.format("table.error", e.getMessage()));
                }
            }
        }.execute();
    }

    private void runExecuteScriptAsync() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Localization.get("table.script.title"));
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file == null || !file.isFile()) {
            statusConsumer.accept(Localization.get("table.script.noFile"));
            return;
        }
        runCommandAsync("execute_script", file.getAbsolutePath(), this::reloadAsync);
    }

    private void submitAddAsync(Route route) {
        setControlsEnabled(false);
        statusConsumer.accept(Localization.format("table.command.running", "add"));

        new SwingWorker<CommandController.ExecuteResult, Void>() {
            @Override
            protected CommandController.ExecuteResult doInBackground() {
                return commandController.add(route);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    handleRouteCommandResult(get(), "add");
                } catch (Exception e) {
                    statusConsumer.accept(Localization.format("table.error", e.getMessage()));
                }
            }
        }.execute();
    }

    private void submitUpdateAsync(long id, Route route) {
        setControlsEnabled(false);
        statusConsumer.accept(Localization.format("table.command.running", "update"));

        new SwingWorker<CommandController.ExecuteResult, Void>() {
            @Override
            protected CommandController.ExecuteResult doInBackground() {
                return commandController.update(id, route);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    handleRouteCommandResult(get(), "update");
                } catch (Exception e) {
                    statusConsumer.accept(Localization.format("table.error", e.getMessage()));
                }
            }
        }.execute();
    }

    private void handleRouteCommandResult(CommandController.ExecuteResult result, String commandName) {
        String message = result.message();
        if (message == null || message.isBlank()) {
            message = result.success()
                    ? Localization.get("cmd.done")
                    : Localization.get("cmd.error.rejected");
        }
        statusConsumer.accept(message);
        if (result.success()) {
            reloadAsync();
        }
    }

    private void runCommandAsync(String commandName, String argument, Runnable onSuccess) {
        setControlsEnabled(false);
        statusConsumer.accept(Localization.format("table.command.running", commandName));

        new SwingWorker<CommandController.ExecuteResult, Void>() {
            @Override
            protected CommandController.ExecuteResult doInBackground() {
                return commandController.execute(commandName, argument);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    CommandController.ExecuteResult result = get();
                    String message = result.message();
                    if (message == null || message.isBlank()) {
                        message = result.success()
                                ? Localization.get("cmd.done")
                                : Localization.get("cmd.error.rejected");
                    }
                    statusConsumer.accept(message);
                    if (result.success() && onSuccess != null) {
                        onSuccess.run();
                    }
                } catch (Exception e) {
                    statusConsumer.accept(Localization.format("table.error", e.getMessage()));
                }
            }
        }.execute();
    }
}

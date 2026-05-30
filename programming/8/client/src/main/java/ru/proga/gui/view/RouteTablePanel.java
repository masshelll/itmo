package ru.proga.gui.view;

import ru.proga.gui.controller.CommandController;
import ru.proga.gui.model.RouteTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;

/**
 * Таблица маршрутов и кнопка обновления (команда {@code show}).
 */
public class RouteTablePanel extends JPanel {
    private final RouteTableModel tableModel = new RouteTableModel();
    private final JTable table = new JTable(tableModel);
    private final CommandController commandController;
    private final Consumer<String> statusConsumer;
    private final JButton refreshButton;

    public RouteTablePanel(CommandController commandController, Consumer<String> statusConsumer) {
        super(new BorderLayout(4, 4));
        this.commandController = commandController;
        this.statusConsumer = statusConsumer;

        setBorder(BorderFactory.createTitledBorder("Таблица маршрутов"));

        table.setAutoCreateRowSorter(true);
        table.setRowHeight(22);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);

        refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> reloadAsync());

        add(buildToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public RouteTableModel tableModel() {
        return tableModel;
    }

    public JTable table() {
        return table;
    }

    /**
     * Загрузить данные с сервера в фоне и обновить таблицу.
     */
    public void reloadAsync() {
        setControlsEnabled(false);
        statusConsumer.accept("Загрузка коллекции…");

        new SwingWorker<CommandController.ShowResult, Void>() {
            @Override
            protected CommandController.ShowResult doInBackground() {
                return commandController.show();
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    CommandController.ShowResult result = get();
                    if (result.success()) {
                        tableModel.setRoutes(result.routes());
                        String message = result.message();
                        if (message == null || message.isBlank()) {
                            message = "Загружено строк: " + result.routes().size();
                        }
                        statusConsumer.accept(message);
                    } else {
                        statusConsumer.accept(result.message());
                    }
                } catch (Exception e) {
                    statusConsumer.accept("Ошибка: " + e.getMessage());
                }
            }
        }.execute();
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.add(refreshButton);

        JLabel hint = new JLabel("Сортировка заголовком — временно; фильтры по Streams — на этапе 5");
        toolbar.add(hint);
        return toolbar;
    }

    private void setControlsEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
    }
}

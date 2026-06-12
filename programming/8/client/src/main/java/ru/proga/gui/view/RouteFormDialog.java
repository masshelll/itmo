package ru.proga.gui.view;

import ru.proga.gui.localization.Localization;
import ru.proga.gui.util.FormLabels;
import ru.proga.utility.Address;
import ru.proga.utility.Coordinates;
import ru.proga.utility.Location;
import ru.proga.utility.Route;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDateTime;

/**
 * Диалог ввода полей для команд {@code add} и {@code update}.
 */
public class RouteFormDialog extends JDialog {
    public enum Mode { ADD, EDIT, ADD_IF_MIN, REMOVE_GREATER }

    private static final Color DISTANCE_HIGHLIGHT_FILL = new Color(220, 235, 255);
    private static final Color DISTANCE_HIGHLIGHT_BORDER = new Color(50, 120, 200);

    private final Mode mode;
    private final long editId;

    private final JTextField nameField = new JTextField(16);
    private final JTextField coordXField = new JTextField(8);
    private final JTextField coordYField = new JTextField(8);
    private final JTextField distanceField = new JTextField(8);
    private final JCheckBox hasFromCheck = new JCheckBox();
    private final JTextField fromXField = new JTextField(8);
    private final JTextField fromYField = new JTextField(8);
    private final JTextField fromZField = new JTextField(8);
    private final JTextField toXField = new JTextField(8);
    private final JTextField toYField = new JTextField(8);
    private final JTextField toZField = new JTextField(8);
    private final JTextField toNameField = new JTextField(16);

    private final JLabel nameLabel = new JLabel();
    private final JLabel coordXLabel = new JLabel();
    private final JLabel coordYLabel = new JLabel();
    private final JLabel distanceLabel = new JLabel();
    private final JLabel fromSectionLabel = new JLabel();
    private final JLabel fromXLabel = new JLabel();
    private final JLabel fromYLabel = new JLabel();
    private final JLabel fromZLabel = new JLabel();
    private final JLabel toSectionLabel = new JLabel();
    private final JLabel toXLabel = new JLabel();
    private final JLabel toYLabel = new JLabel();
    private final JLabel toZLabel = new JLabel();
    private final JLabel toNameLabel = new JLabel();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton okButton = new JButton();
    private final JButton cancelButton = new JButton();

    private Route resultRoute;
    private LocalDateTime preservedCreationDate;

    public RouteFormDialog(Window owner, Mode mode, Route existing) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.mode = mode;
        this.editId = existing != null ? existing.getId() : 0;

        if (mode == Mode.EDIT && existing != null) {
            fillFromRoute(existing);
        }

        buildUi();
        refreshTexts();
        pack();
        setLocationRelativeTo(owner);
    }

    public Route getResultRoute() {
        return resultRoute;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildForm(), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        errorLabel.setForeground(java.awt.Color.RED.darker());
        south.add(errorLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        okButton.addActionListener(e -> onOk());
        cancelButton.addActionListener(e -> dispose());
        buttons.add(okButton);
        buttons.add(cancelButton);
        south.add(buttons, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        hasFromCheck.addActionListener(e -> updateFromFieldsEnabled());
        updateFromFieldsEnabled();
        add(root);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints label = new GridBagConstraints();
        label.anchor = GridBagConstraints.LINE_END;
        label.insets = new Insets(3, 4, 3, 6);

        GridBagConstraints field = new GridBagConstraints();
        field.gridwidth = GridBagConstraints.REMAINDER;
        field.fill = GridBagConstraints.HORIZONTAL;
        field.weightx = 1;
        field.insets = new Insets(3, 0, 3, 4);

        int row = 0;
        addRow(form, label, field, row++, nameLabel, nameField);
        addRow(form, label, field, row++, coordXLabel, coordXField);
        addRow(form, label, field, row++, coordYLabel, coordYField);
        addRow(form, label, field, row++, distanceLabel, distanceField);

        label.gridy = row;
        field.gridy = row++;
        form.add(fromSectionLabel, label);
        form.add(hasFromCheck, field);

        addRow(form, label, field, row++, fromXLabel, fromXField);
        addRow(form, label, field, row++, fromYLabel, fromYField);
        addRow(form, label, field, row++, fromZLabel, fromZField);

        label.gridy = row;
        field.gridy = row++;
        form.add(toSectionLabel, label);
        form.add(new JLabel(), field);

        addRow(form, label, field, row++, toXLabel, toXField);
        addRow(form, label, field, row++, toYLabel, toYField);
        addRow(form, label, field, row++, toZLabel, toZField);
        addRow(form, label, field, row, toNameLabel, toNameField);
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

    private void refreshTexts() {
        switch (mode) {
            case EDIT -> setTitle(Localization.format("form.edit.title", editId));
            case ADD -> setTitle(Localization.get("form.add.title"));
            case ADD_IF_MIN -> setTitle(Localization.get("form.addIfMin.title"));
            case REMOVE_GREATER -> setTitle(Localization.get("form.removeGreater.title"));
        }
        FormLabels.setRequired(nameLabel, "form.name");
        FormLabels.setRequired(coordXLabel, "form.coordX");
        FormLabels.setRequired(coordYLabel, "form.coordY");
        FormLabels.setRequired(distanceLabel, "form.distance");
        FormLabels.setPlain(fromSectionLabel, "form.fromSection");
        hasFromCheck.setText(Localization.get("form.hasFrom"));
        FormLabels.setPlain(fromXLabel, "form.fromX");
        FormLabels.setPlain(fromYLabel, "form.fromY");
        FormLabels.setPlain(fromZLabel, "form.fromZ");
        FormLabels.setPlain(toSectionLabel, "form.toSection");
        FormLabels.setRequired(toXLabel, "form.toX");
        FormLabels.setRequired(toYLabel, "form.toY");
        FormLabels.setRequired(toZLabel, "form.toZ");
        FormLabels.setRequired(toNameLabel, "form.toName");
        okButton.setText(Localization.get("form.ok"));
        cancelButton.setText(Localization.get("form.cancel"));
        applyDistanceHighlight();
    }

    private void applyDistanceHighlight() {
        boolean highlight = mode == Mode.ADD_IF_MIN || mode == Mode.REMOVE_GREATER;
        if (highlight) {
            distanceField.setBackground(DISTANCE_HIGHLIGHT_FILL);
            distanceField.setBorder(BorderFactory.createLineBorder(DISTANCE_HIGHLIGHT_BORDER, 2));
            distanceLabel.setOpaque(true);
            distanceLabel.setBackground(DISTANCE_HIGHLIGHT_FILL);
            distanceLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 4, DISTANCE_HIGHLIGHT_BORDER));
        } else {
            distanceField.setBackground(Color.WHITE);
            distanceField.setBorder(null);
            distanceLabel.setOpaque(false);
            distanceLabel.setBackground(null);
            distanceLabel.setBorder(null);
        }
    }

    private void fillFromRoute(Route route) {
        nameField.setText(route.getName());
        if (route.getCoordinates() != null) {
            coordXField.setText(String.valueOf(route.getCoordinates().getX()));
            coordYField.setText(String.valueOf(route.getCoordinates().getY()));
        }
        distanceField.setText(String.valueOf(route.getDistance()));
        preservedCreationDate = route.getCreationDate();

        Location from = route.getFrom();
        if (from != null && from.getX() != null && from.getY() != null) {
            hasFromCheck.setSelected(true);
            fromXField.setText(String.valueOf(from.getX()));
            fromYField.setText(String.valueOf(from.getY()));
            fromZField.setText(String.valueOf(from.getZ()));
        }

        Address to = route.getTo();
        if (to != null) {
            toXField.setText(String.valueOf(to.getX()));
            toYField.setText(String.valueOf(to.getY()));
            toZField.setText(String.valueOf(to.getZ()));
            toNameField.setText(to.getName() != null ? to.getName() : "");
        }
    }

    private void updateFromFieldsEnabled() {
        boolean enabled = hasFromCheck.isSelected();
        fromXField.setEnabled(enabled);
        fromYField.setEnabled(enabled);
        fromZField.setEnabled(enabled);
    }

    private void onOk() {
        try {
            resultRoute = buildRouteFromFields();
            errorLabel.setText(" ");
            dispose();
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    private Route buildRouteFromFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException(Localization.get("form.error.name"));
        }

        int x = parseInt(coordXField.getText(), Localization.get("form.coordX"));
        int y = parseInt(coordYField.getText(), Localization.get("form.coordY"));
        Coordinates coordinates = new Coordinates();
        try {
            coordinates.setX(x);
            coordinates.setY(y);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(Localization.get("form.error.coords"));
        }

        long distance = parseLong(distanceField.getText(), Localization.get("form.distance"));
        if (distance <= 1) {
            throw new IllegalArgumentException(Localization.get("form.error.distance"));
        }

        Location from = null;
        if (hasFromCheck.isSelected()) {
            double fx = parseDouble(fromXField.getText(), Localization.get("form.fromX"));
            int fy = parseInt(fromYField.getText(), Localization.get("form.fromY"));
            double fz = parseDouble(fromZField.getText(), Localization.get("form.fromZ"));
            from = new Location(fx, fy, fz);
            from.validate();
        }

        int toX = parseInt(toXField.getText(), Localization.get("form.toX"));
        int toY = parseInt(toYField.getText(), Localization.get("form.toY"));
        long toZ = parseLong(toZField.getText(), Localization.get("form.toZ"));
        String toName = toNameField.getText().trim();
        if (toName.isEmpty()) {
            throw new IllegalArgumentException(Localization.get("form.error.toName"));
        }
        Address to = new Address(toX, toY, toZ, toName);
        to.validate();

        LocalDateTime creationDate = mode == Mode.EDIT && preservedCreationDate != null
                ? preservedCreationDate
                : LocalDateTime.now();

        return new Route(0, name, coordinates, creationDate, from, to, distance);
    }

    private static int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(Localization.format("form.error.number", fieldName));
        }
    }

    private static long parseLong(String text, String fieldName) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(Localization.format("form.error.number", fieldName));
        }
    }

    private static double parseDouble(String text, String fieldName) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(Localization.format("form.error.number", fieldName));
        }
    }
}

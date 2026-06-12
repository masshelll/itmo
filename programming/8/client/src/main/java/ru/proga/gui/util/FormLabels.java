package ru.proga.gui.util;

import ru.proga.gui.localization.Localization;

import javax.swing.JLabel;


public final class FormLabels {
    private static final String REQUIRED_MARK = " <font color='#D32F2F'>*</font>";

    private FormLabels() {
    }

    public static void setRequired(JLabel label, String localizationKey) {
        label.setText("<html>" + Localization.get(localizationKey) + REQUIRED_MARK + "</html>");
    }

    public static void setPlain(JLabel label, String localizationKey) {
        label.setText(Localization.get(localizationKey));
    }
}

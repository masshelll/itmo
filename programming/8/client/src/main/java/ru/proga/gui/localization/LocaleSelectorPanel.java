package ru.proga.gui.localization;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.util.Locale;

/**
 * Выпадающий список выбора языка.
 * При смене пункта вызывает {@link Localization#setLocale(Locale)} — все окна обновят тексты.
 */
public class LocaleSelectorPanel extends JPanel {
    private final JComboBox<String> localeCombo;
    private boolean updating;

    public LocaleSelectorPanel() {
        super(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        localeCombo = new JComboBox<>(buildItems());
        localeCombo.setSelectedIndex(findCurrentIndex());

        add(new JLabel(Localization.get("main.language")));
        add(localeCombo);

        localeCombo.addActionListener(e -> onLocaleSelected());
        Localization.addLocaleChangeListener(this::onExternalLocaleChange);
    }

    private void onLocaleSelected() {
        if (updating) {
            return;
        }
        int index = localeCombo.getSelectedIndex();
        if (index >= 0 && index < Localization.SUPPORTED_LOCALES.length) {
            Localization.setLocale(Localization.SUPPORTED_LOCALES[index]);
        }
    }

    /** Язык сменили из другого окна — синхронизируем выбор в комбобоксе. */
    private void onExternalLocaleChange() {
        updating = true;
        try {
            localeCombo.setSelectedIndex(findCurrentIndex());
            removeAll();
            add(new JLabel(Localization.get("main.language")));
            add(localeCombo);
            revalidate();
            repaint();
        } finally {
            updating = false;
        }
    }

    private static String[] buildItems() {
        String[] items = new String[Localization.SUPPORTED_LOCALES.length];
        for (int i = 0; i < items.length; i++) {
            items[i] = Localization.localeLabel(i);
        }
        return items;
    }

    private static int findCurrentIndex() {
        Locale current = Localization.locale();
        for (int i = 0; i < Localization.SUPPORTED_LOCALES.length; i++) {
            if (Localization.SUPPORTED_LOCALES[i].equals(current)) {
                return i;
            }
        }
        return 0;
    }
}

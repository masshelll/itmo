package ru.proga.gui.localization;

import java.text.MessageFormat;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Центральный класс локализации.
 * Хранит текущую {@link Locale}, загружает строки из классов {@code Messages_*}
 * и уведомляет окна о смене языка, чтобы интерфейс обновился без перезапуска.
 */
public final class Localization {
    private static final String BUNDLE_BASE_NAME = "ru.proga.gui.localization.Messages";

    public static final Locale[] SUPPORTED_LOCALES = {
            Locale.forLanguageTag("ru-RU"),
            Locale.forLanguageTag("sr-RS"),
            Locale.forLanguageTag("hr-HR"),
            Locale.CANADA
    };

    private static final String[] LOCALE_LABEL_KEYS = {
            "locale.ru",
            "locale.sr",
            "locale.hr",
            "locale.en_CA"
    };

    /**
     * Часовой пояс.
     */
    private static final ZoneId[] LOCALE_TIME_ZONES = {
            ZoneId.of("Europe/Moscow"),
            ZoneId.of("Europe/Belgrade"),
            ZoneId.of("Europe/Zagreb"),
            ZoneId.of("America/Toronto")
    };


    private static final ZoneId STORAGE_ZONE = ZoneId.of("Europe/Moscow");

    private static Locale currentLocale = Locale.forLanguageTag("ru-RU");
    private static ResourceBundle bundle = loadBundle(currentLocale);
    private static final List<Runnable> localeChangeListeners = new CopyOnWriteArrayList<>();

    private Localization() {
    }

    public static Locale locale() {
        return currentLocale;
    }

    /**
     * Меняет язык и перезагружает ресурсы.
     */
    public static void setLocale(Locale locale) {
        if (locale == null) {
            return;
        }
        currentLocale = locale;
        bundle = loadBundle(locale);
        localeChangeListeners.forEach(Runnable::run);
    }


    public static void addLocaleChangeListener(Runnable listener) {
        if (listener != null) {
            localeChangeListeners.add(listener);
        }
    }

    public static void removeLocaleChangeListener(Runnable listener) {
        localeChangeListeners.remove(listener);
    }

    public static String get(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }


    public static String format(String key, Object... args) {
        return MessageFormat.format(get(key), args);
    }


    public static String commandDisplayName(String commandName) {
        if (commandName == null || commandName.isBlank()) {
            return "";
        }
        String key = "cmd.name." + commandName;
        String value = get(key);
        if (value.startsWith("!") && value.endsWith("!")) {
            return commandName;
        }
        return value;
    }


    public static String localeLabel(int index) {
        if (index < 0 || index >= LOCALE_LABEL_KEYS.length) {
            return "";
        }
        return get(LOCALE_LABEL_KEYS[index]);
    }

    /**
     * Часовой пояс отображения для текущей локали интерфейса.
     */
    public static ZoneId displayTimeZone() {
        for (int i = 0; i < SUPPORTED_LOCALES.length; i++) {
            if (SUPPORTED_LOCALES[i].equals(currentLocale)) {
                return LOCALE_TIME_ZONES[i];
            }
        }
        return LOCALE_TIME_ZONES[0];
    }

    /**
     * Форматирование даты и времени: локаль + часовой пояс выбранного языка.
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        ZonedDateTime zoned = toDisplayZonedDateTime(dateTime);
        DateTimeFormatter formatter = DateTimeFormatter
                .ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT)
                .withLocale(currentLocale);
        return formatter.format(zoned);
    }

    public static String formatDateTimeFull(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        ZonedDateTime zoned = toDisplayZonedDateTime(dateTime);
        DateTimeFormatter formatter = DateTimeFormatter
                .ofLocalizedDateTime(FormatStyle.LONG, FormatStyle.MEDIUM)
                .withLocale(currentLocale);
        String formatted = formatter.format(zoned);
        return formatted + " (" + zoned.getZone().getId() + ")";
    }

    private static ZonedDateTime toDisplayZonedDateTime(LocalDateTime dateTime) {
        return dateTime.atZone(STORAGE_ZONE).withZoneSameInstant(displayTimeZone());
    }

    public static String formatLong(long value) {
        return NumberFormat.getIntegerInstance(currentLocale).format(value);
    }

    public static String formatDouble(double value) {
        return NumberFormat.getNumberInstance(currentLocale).format(value);
    }

    /**
     * Ключи заголовков колонок таблицы.
     */
    public static String[] columnKeys() {
        return new String[]{
                "column.id",
                "column.name",
                "column.x",
                "column.y",
                "column.creationDate",
                "column.fromX",
                "column.fromY",
                "column.fromZ",
                "column.toX",
                "column.toY",
                "column.toZ",
                "column.toName",
                "column.distance",
                "column.ownerId"
        };
    }

    private static ResourceBundle loadBundle(Locale locale) {
        return ResourceBundle.getBundle(BUNDLE_BASE_NAME, locale);
    }
}

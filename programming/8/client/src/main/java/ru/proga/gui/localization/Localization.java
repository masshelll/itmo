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
 * Центральный класс локализации (переводы интерфейса).
 * <p>
 * Хранит текущую {@link Locale}, загружает строки из классов {@code Messages_*}
 * и уведомляет окна о смене языка, чтобы интерфейс обновился без перезапуска.
 */
public final class Localization {
    private static final String BUNDLE_BASE_NAME = "ru.proga.gui.localization.Messages";

    /** Поддерживаемые локали в порядке отображения в выпадающем списке. */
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
     * Часовой пояс для каждой поддерживаемой локали (порядок как в {@link #SUPPORTED_LOCALES}).
     */
    private static final ZoneId[] LOCALE_TIME_ZONES = {
            ZoneId.of("Europe/Moscow"),
            ZoneId.of("Europe/Belgrade"),
            ZoneId.of("Europe/Zagreb"),
            ZoneId.of("America/Toronto")
    };

    /**
     * Как на сервере сохраняется {@link LocalDateTime} без зоны ({@code LocalDateTime.now()}).
     */
    private static final ZoneId STORAGE_ZONE = ZoneId.of("Europe/Moscow");

    private static Locale currentLocale = Locale.forLanguageTag("ru-RU");
    private static ResourceBundle bundle = loadBundle(currentLocale);
    private static final List<Runnable> localeChangeListeners = new CopyOnWriteArrayList<>();

    private Localization() {
    }

    /**
     * Текущая локаль приложения.
     */
    public static Locale locale() {
        return currentLocale;
    }

    /**
     * Меняет язык и перезагружает ресурсы. Все зарегистрированные слушатели получат уведомление.
     */
    public static void setLocale(Locale locale) {
        if (locale == null) {
            return;
        }
        currentLocale = locale;
        bundle = loadBundle(locale);
        localeChangeListeners.forEach(Runnable::run);
    }

    /**
     * Подписка на смену языка. Окна вызывают {@code refreshLocale()} в обработчике.
     */
    public static void addLocaleChangeListener(Runnable listener) {
        if (listener != null) {
            localeChangeListeners.add(listener);
        }
    }

    public static void removeLocaleChangeListener(Runnable listener) {
        localeChangeListeners.remove(listener);
    }

    /**
     * Простая строка по ключу, например {@code Localization.get("login.title")}.
     */
    public static String get(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }

    /**
     * Строка с подстановкой параметров через {@link MessageFormat}.
     * Пример: {@code Localization.format("main.user", login)} → «Пользователь: ivan».
     */
    public static String format(String key, Object... args) {
        return MessageFormat.format(get(key), args);
    }

    /**
     * Название языка для пункта выпадающего списка (на текущем языке интерфейса).
     */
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

    /** Полная дата, время и пояс для tooltip. */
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

    /**
     * Форматирование целого числа (разделители тысяч зависят от локали).
     */
    public static String formatLong(long value) {
        return NumberFormat.getIntegerInstance(currentLocale).format(value);
    }

    /**
     * Форматирование дробного числа.
     */
    public static String formatDouble(double value) {
        return NumberFormat.getNumberInstance(currentLocale).format(value);
    }

    /**
     * Ключи заголовков колонок таблицы в фиксированном порядке.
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

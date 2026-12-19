package io.myjava.ui.i18n;

import io.myjava.ui.state.Signal;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Reactive UTF-8 Internationalization (i18n) engine backed by {@link Signal}{@code <Locale>}.
 * Loads standard {@code .properties} bundles from classpath with locale fallback chain:
 * {@code lang_COUNTRY -> lang -> en_US -> key}.
 */
public final class I18n {
    public static final Locale ZH_CN = Locale.SIMPLIFIED_CHINESE;
    public static final Locale EN_US = Locale.US;
    public static final Locale JA_JP = Locale.JAPAN;

    private static final Signal<Locale> ACTIVE_LOCALE = Signal.of(ZH_CN);
    private static final List<String> REGISTERED_BUNDLES = new ArrayList<>();
    private static final Map<String, Map<String, String>> CATALOG = new ConcurrentHashMap<>();
    private static final Map<Locale, String> SUPPORTED_LABELS = new LinkedHashMap<>();

    static {
        SUPPORTED_LABELS.put(ZH_CN, "简体中文");
        SUPPORTED_LABELS.put(EN_US, "English");
        SUPPORTED_LABELS.put(JA_JP, "日本語");
        addBundle("i18n/myjava");
    }

    private I18n() {}

    public static Signal<Locale> localeSignal() {
        return ACTIVE_LOCALE;
    }

    public static Locale locale() {
        return ACTIVE_LOCALE.get();
    }

    public static Locale peekLocale() {
        return ACTIVE_LOCALE.peek();
    }

    public static void setLocale(Locale locale) {
        if (locale != null) {
            ensureLoaded(locale);
            ACTIVE_LOCALE.set(locale);
        }
    }

    public static void cycleLocale() {
        List<Locale> list = supportedLocales();
        int idx = list.indexOf(ACTIVE_LOCALE.peek());
        setLocale(list.get((idx + 1) % list.size()));
    }

    public static List<Locale> supportedLocales() {
        return List.copyOf(SUPPORTED_LABELS.keySet());
    }

    public static String displayName(Locale locale) {
        return SUPPORTED_LABELS.getOrDefault(locale, locale.getDisplayName(locale));
    }

    public static void registerLocale(Locale locale, String nativeDisplayName) {
        SUPPORTED_LABELS.put(locale, nativeDisplayName);
        ensureLoaded(locale);
    }

    public static synchronized void addBundle(String basePath) {
        if (!REGISTERED_BUNDLES.contains(basePath)) {
            REGISTERED_BUNDLES.add(basePath);
            for (Locale loc : SUPPORTED_LABELS.keySet()) {
                loadBundleForLocale(basePath, loc);
            }
            loadBundleForLocale(basePath, EN_US);
        }
    }

    public static void putOverride(Locale locale, String key, String value) {
        CATALOG.computeIfAbsent(localeTag(locale), _ -> new ConcurrentHashMap<>()).put(key, value);
    }

    /**
     * Reactive translation lookup. Automatically tracks {@link #localeSignal()} when called inside UI measure/paint.
     */
    public static String t(String key, Object... args) {
        Locale loc = ACTIVE_LOCALE.get();
        String pattern = lookup(loc, key);
        if (args == null || args.length == 0) {
            return pattern;
        }
        String out = pattern;
        for (int i = 0; i < args.length; i++) {
            out = out.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return out;
    }

    public static Supplier<String> text(String key, Object... args) {
        return () -> t(key, args);
    }

    public static Supplier<String> text(String key, Supplier<?> arg0) {
        return () -> t(key, arg0.get());
    }

    private static String lookup(Locale locale, String key) {
        ensureLoaded(locale);
        String fullTag = localeTag(locale);
        String val = getFrom(fullTag, key);
        if (val != null) return val;

        String langOnly = locale.getLanguage();
        val = getFrom(langOnly, key);
        if (val != null) return val;

        val = getFrom(localeTag(EN_US), key);
        if (val != null) return val;

        val = getFrom("default", key);
        return val != null ? val : key;
    }

    private static String getFrom(String tag, String key) {
        Map<String, String> map = CATALOG.get(tag);
        return map != null ? map.get(key) : null;
    }

    private static void ensureLoaded(Locale locale) {
        String tag = localeTag(locale);
        if (!CATALOG.containsKey(tag)) {
            for (String base : REGISTERED_BUNDLES) {
                loadBundleForLocale(base, locale);
            }
        }
    }

    private static void loadBundleForLocale(String basePath, Locale locale) {
        String tag = localeTag(locale);
        Map<String, String> target = CATALOG.computeIfAbsent(tag, _ -> new ConcurrentHashMap<>());
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) cl = I18n.class.getClassLoader();

        // Load base default, then language, then exact lang_COUNTRY
        loadInto(cl, basePath + ".properties", CATALOG.computeIfAbsent("default", _ -> new ConcurrentHashMap<>()));
        if (!locale.getLanguage().isEmpty()) {
            loadInto(cl, basePath + "_" + locale.getLanguage() + ".properties",
                    CATALOG.computeIfAbsent(locale.getLanguage(), _ -> new ConcurrentHashMap<>()));
        }
        loadInto(cl, basePath + "_" + tag + ".properties", target);
    }

    private static void loadInto(ClassLoader cl, String resourcePath, Map<String, String> target) {
        try (InputStream is = cl.getResourceAsStream(resourcePath)) {
            if (is == null) return;
            Properties props = new Properties();
            try (InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
            for (String name : props.stringPropertyNames()) {
                target.put(name, props.getProperty(name));
            }
        } catch (IOException ignored) {}
    }

    private static String localeTag(Locale locale) {
        if (locale == null) return "en_US";
        String lang = locale.getLanguage();
        String country = locale.getCountry();
        return country.isEmpty() ? lang : (lang + "_" + country);
    }
}

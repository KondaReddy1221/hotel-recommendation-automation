package utils;

/**
 * Backwards-compatible helper used by tests/pages to log simple messages.
 * Delegates to the project's Log helper.
 */
public final class LoggerUtil {
    private LoggerUtil() {}

    public static void info(String msg) { Log.info(msg); }
    public static void debug(String msg) { Log.debug(msg); }
    public static void warn(String msg) { Log.warn(msg); }
    public static void error(String msg) { Log.error(msg); }
}

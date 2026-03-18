import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Singleton logger. Patterns: Singleton, Strategy (LogAppender).
 * Concurrency: synchronized log() so concurrent calls don't interleave; appenders list is CopyOnWriteArrayList.
 */
public class Logger {
    private static volatile Logger instance;
    private final LogLevel minLevel;
    private final List<LogAppender> appenders = new CopyOnWriteArrayList<>();

    private Logger(LogLevel minLevel) {
        this.minLevel = minLevel;
    }

    public static Logger getInstance() {
        if (instance == null) {
            synchronized (Logger.class) {
                if (instance == null) {
                    instance = new Logger(LogLevel.DEBUG);
                }
            }
        }
        return instance;
    }

    public static Logger getInstance(LogLevel minLevel) {
        if (instance == null) {
            synchronized (Logger.class) {
                if (instance == null) {
                    instance = new Logger(minLevel);
                }
            }
        }
        return instance;
    }

    public void addAppender(LogAppender appender) {
        appenders.add(appender);
    }

    /**
     * Thread-safe: only one thread writes at a time; no interleaved lines.
     */
    public synchronized void log(LogLevel level, String message) {
        if (!level.isEnabled(minLevel)) return;
        for (LogAppender a : appenders) {
            a.append(level, message);
        }
    }

    public void debug(String msg) { log(LogLevel.DEBUG, msg); }
    public void info(String msg) { log(LogLevel.INFO, msg); }
    public void warn(String msg) { log(LogLevel.WARN, msg); }
    public void error(String msg) { log(LogLevel.ERROR, msg); }
}

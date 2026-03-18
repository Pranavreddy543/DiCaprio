/**
 * Strategy pattern: pluggable output for log messages.
 */
public interface LogAppender {
    void append(LogLevel level, String message);
}

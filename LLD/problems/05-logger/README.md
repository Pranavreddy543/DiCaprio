# Logger — LLD

## Problem Statement

Design a **thread-safe logger** that writes log messages to one or more outputs (console, file). Multiple threads may call `log()` concurrently. Support log levels (DEBUG, INFO, WARN, ERROR).

---

## Requirements

### Functional

- **log(level, message)**: Write message with level; only write if level >= configured minimum level.
- **Multiple appenders**: e.g. ConsoleAppender, FileAppender (Strategy / different outputs).
- **Single logger instance** shared across the app (Singleton).

### Non-Functional

- **Thread-safe**: Concurrent log() calls must not corrupt output or lose messages. Use a lock when writing, or a single writer thread + queue.

---

## Design

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **Singleton** | Logger.getInstance(). | One shared instance. |
| **Strategy** | LogAppender (Console, File). | Pluggable output destinations. |
| **Chain of Responsibility** | Optional: level filter in each appender. | Each appender can decide whether to log. |

---

## Concurrency Handling

1. **Synchronized write**: `log()` is `synchronized` so only one thread writes at a time. Appenders are invoked under the same lock, so no interleaved lines.
2. **Or**: Single background thread that takes from a `BlockingQueue`; producers put log events, consumer writes. Better for high throughput so calling threads don’t block on I/O.
3. **Shared state**: Logger instance and list of appenders are guarded by the same lock when adding appenders or logging.

---

## Files

- `README.md` — this file
- `Logger.java` (Singleton + synchronized log)
- `LogLevel.java`, `LogAppender.java`, `ConsoleAppender.java`

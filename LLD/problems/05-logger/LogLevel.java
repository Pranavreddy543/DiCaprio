public enum LogLevel {
    DEBUG(0),
    INFO(1),
    WARN(2),
    ERROR(3);

    private final int order;
    LogLevel(int order) { this.order = order; }
    public int getOrder() { return order; }
    public boolean isEnabled(LogLevel minLevel) { return order >= minLevel.getOrder(); }
}

import java.time.Instant;

/**
 * Strategy pattern: different fine policies (flat per day, linear, etc.).
 */
public interface FineCalculator {
    double compute(Instant dueDate, Instant returnDate);
}

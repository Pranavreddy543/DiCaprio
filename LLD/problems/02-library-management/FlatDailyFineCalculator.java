import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Strategy: flat fine per day after due date.
 */
public class FlatDailyFineCalculator implements FineCalculator {
    private final double finePerDay;

    public FlatDailyFineCalculator(double finePerDay) {
        this.finePerDay = finePerDay;
    }

    @Override
    public double compute(Instant dueDate, Instant returnDate) {
        if (!returnDate.isAfter(dueDate)) return 0;
        long days = ChronoUnit.DAYS.between(dueDate, returnDate);
        return days * finePerDay;
    }
}

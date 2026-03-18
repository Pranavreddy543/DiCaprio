import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Library member. Borrowing records are thread-safe (CopyOnWriteArrayList for read-heavy).
 */
public class Member {
    private final String memberId;
    private final String name;
    private final List<BorrowingRecord> currentBorrowals = new CopyOnWriteArrayList<>();

    public Member(String memberId, String name) {
        this.memberId = memberId;
        this.name = name;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public List<BorrowingRecord> getCurrentBorrowals() { return currentBorrowals; }

    public void addBorrowing(BorrowingRecord record) {
        currentBorrowals.add(record);
    }

    public void removeBorrowing(BorrowingRecord record) {
        currentBorrowals.remove(record);
    }
}

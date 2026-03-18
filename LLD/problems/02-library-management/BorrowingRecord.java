import java.time.Instant;

public class BorrowingRecord {
    private final String recordId;
    private final String memberId;
    private final String bookItemBarcode;
    private final Instant borrowedAt;
    private final Instant dueDate;
    private Instant returnedAt;  // null until returned

    public BorrowingRecord(String recordId, String memberId, String bookItemBarcode,
                           Instant borrowedAt, Instant dueDate) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.bookItemBarcode = bookItemBarcode;
        this.borrowedAt = borrowedAt;
        this.dueDate = dueDate;
    }

    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getBookItemBarcode() { return bookItemBarcode; }
    public Instant getBorrowedAt() { return borrowedAt; }
    public Instant getDueDate() { return dueDate; }
    public Instant getReturnedAt() { return returnedAt; }
    public void setReturnedAt(Instant returnedAt) { this.returnedAt = returnedAt; }
}

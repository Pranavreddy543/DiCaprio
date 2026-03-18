import java.util.concurrent.locks.ReentrantLock;

/**
 * One physical copy of a book. State: AVAILABLE, BORROWED, RESERVED.
 * Concurrency: each copy has its own lock so borrow/return for this copy are serialized.
 */
public class BookItem {
    private final String barcode;
    private final String bookId;
    private BookItemState state = BookItemState.AVAILABLE;
    private String borrowedByMemberId;  // when BORROWED
    private final ReentrantLock lock = new ReentrantLock();

    public BookItem(String barcode, String bookId) {
        this.barcode = barcode;
        this.bookId = bookId;
    }

    public String getBarcode() { return barcode; }
    public String getBookId() { return bookId; }
    public BookItemState getState() { return state; }
    public String getBorrowedByMemberId() { return borrowedByMemberId; }

    /**
     * Caller must hold lock. Returns true if borrowed successfully.
     */
    public boolean borrow(String memberId) {
        if (state != BookItemState.AVAILABLE) return false;
        state = BookItemState.BORROWED;
        borrowedByMemberId = memberId;
        return true;
    }

    /**
     * Caller must hold lock. Returns previous borrower id if returned successfully, null otherwise.
     */
    public String returnItem() {
        if (state != BookItemState.BORROWED) return null;
        String prev = borrowedByMemberId;
        state = BookItemState.AVAILABLE;
        borrowedByMemberId = null;
        return prev;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    /** For Library to perform borrow under lock. */
    public boolean tryBorrow(String memberId) {
        lock.lock();
        try {
            return borrow(memberId);
        } finally {
            lock.unlock();
        }
    }

    /** For Library to perform return under lock. Returns memberId who had borrowed, or null. */
    public String tryReturn() {
        lock.lock();
        try {
            return returnItem();
        } finally {
            lock.unlock();
        }
    }
}

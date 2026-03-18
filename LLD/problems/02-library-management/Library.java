import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Library facade: borrow, return, search. Uses FineCalculator strategy.
 * Concurrency: ConcurrentHashMap for members and book index; each BookItem has its own lock.
 */
public class Library {
    private final ConcurrentHashMap<String, Book> books = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<BookItem>> bookItemsByBookId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, BookItem> bookItemByBarcode = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Member> members = new ConcurrentHashMap<>();
    private final FineCalculator fineCalculator;
    private final AtomicLong recordIdGen = new AtomicLong(0);
    private final int borrowDays = 14;

    public Library(FineCalculator fineCalculator) {
        this.fineCalculator = fineCalculator;
    }

    public void addBook(Book book) {
        books.put(book.getBookId(), book);
        bookItemsByBookId.putIfAbsent(book.getBookId(), new CopyOnWriteArrayList<>());
    }

    public void addBookItem(BookItem item) {
        bookItemsByBookId.computeIfAbsent(item.getBookId(), k -> new CopyOnWriteArrayList<>()).add(item);
        bookItemByBarcode.put(item.getBarcode(), item);
    }

    public void registerMember(Member member) {
        members.put(member.getMemberId(), member);
    }

    /**
     * Borrow any available copy of the book. Thread-safe: locks only the chosen BookItem.
     */
    public BorrowingRecord borrow(String memberId, String bookId) {
        Member member = members.get(memberId);
        if (member == null) return null;
        CopyOnWriteArrayList<BookItem> copies = bookItemsByBookId.get(bookId);
        if (copies == null) return null;

        for (BookItem item : copies) {
            if (item.tryBorrow(memberId)) {
                Instant now = Instant.now();
                Instant due = now.plusSeconds(borrowDays * 24 * 3600L);
                BorrowingRecord record = new BorrowingRecord(
                    "R" + recordIdGen.incrementAndGet(), memberId, item.getBarcode(), now, due);
                member.addBorrowing(record);
                return record;
            }
        }
        return null; // no available copy
    }

    /**
     * Return by barcode; compute fine. Thread-safe: locks only this BookItem.
     */
    public double returnBook(String barcode, Instant returnTime) {
        BookItem item = bookItemByBarcode.get(barcode);
        if (item == null) return -1;
        String memberId = item.tryReturn();
        if (memberId == null) return -1; // was not borrowed

        Member member = members.get(memberId);
        if (member == null) return 0;
        BorrowingRecord record = member.getCurrentBorrowals().stream()
            .filter(r -> r.getBookItemBarcode().equals(barcode))
            .findFirst().orElse(null);
        if (record != null) {
            record.setReturnedAt(returnTime);
            member.removeBorrowing(record);
            return fineCalculator.compute(record.getDueDate(), returnTime);
        }
        return 0;
    }

    public List<Book> searchByTitle(String title) {
        List<Book> result = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) result.add(b);
        }
        return result;
    }
}

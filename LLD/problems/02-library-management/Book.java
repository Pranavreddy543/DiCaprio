/**
 * Catalog entry for a book (title, author, ISBN). Not a physical copy.
 */
public class Book {
    private final String bookId;
    private final String isbn;
    private final String title;
    private final String author;

    public Book(String bookId, String isbn, String title, String author) {
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }

    public String getBookId() { return bookId; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
}

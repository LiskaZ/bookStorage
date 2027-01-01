package bookstore.db;

import bookstore.dataobjects.Book;
import bookstore.testutil.DatabaseTest;
import org.testng.annotations.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import static org.testng.Assert.*;

public class BookDAOTest extends DatabaseTest {

    private final BookDAO dao = new BookDAO();

    @Test
    public void storesAndLoadsABook() {
        Book book = new Book("O'Neil", "It's \"new\"; Größe", "Description", 5, 4, 1, book("", "time", "magic").getKeywords());

        assertTrue(dao.store(book));
        Book loaded = dao.load(book.getID());

        assertEquals(loaded.getID(), book.getID());
        assertEquals(loaded.getAuthor(), "O'Neil");
        assertEquals(loaded.getTitle(), "It's \"new\"; Größe");
        assertEquals(loaded.getDescription(), "Description");
        assertEquals(loaded.getRating(), 5);
        assertEquals(loaded.getType(), 4);
        assertEquals(loaded.getLanguage(), 1);
        assertEquals(texts(loaded.getKeywords()), List.of("time", "magic"));
    }

    @Test
    public void loadReturnsNullForAnUnknownId() {
        assertNull(dao.load(99));
    }

    @Test
    public void loadAllReturnsEveryBook() {
        assertTrue(dao.loadAll().isEmpty());
        store("A");
        store("B");

        assertEquals(titles(dao.loadAll()), List.of("A", "B"));
    }

    @Test
    public void sameKeywordTwiceIsLinkedOnce() throws SQLException {
        store("A", "magic", "magic");

        assertEquals(count("keywords"), 1);
        assertEquals(count("books_keywords"), 1);
    }

    @Test
    public void updateChangesOnlyTheGivenBook() {
        Book book = store("Old");
        Book other = store("Other");
        Book changed = book("New");
        changed.setID(book.getID());

        assertTrue(dao.store(changed));
        assertEquals(dao.load(book.getID()).getTitle(), "New");
        assertEquals(dao.load(other.getID()).getTitle(), "Other");
        assertEquals(dao.loadAll().size(), 2);
    }

    @Test
    public void updateReplacesKeywordsAndDeletesUnusedOnes() {
        Book book = store("A", "unused", "shared");
        Book other = store("B", "shared");
        Book changed = book("A", "shared", "new");
        changed.setID(book.getID());

        assertTrue(dao.store(changed));
        assertEquals(texts(dao.load(book.getID()).getKeywords()), List.of("shared", "new"));
        assertEquals(texts(dao.load(other.getID()).getKeywords()), List.of("shared"));
        assertEqualsNoOrder(texts(new KeywordDAO().loadAll()).toArray(), new Object[]{"shared", "new"});
    }

    @Test
    public void updateCanRemoveAllKeywords() throws SQLException {
        Book book = store("A", "magic");
        Book changed = book("A");
        changed.setID(book.getID());

        assertTrue(dao.store(changed));
        assertTrue(dao.load(book.getID()).getKeywords().isEmpty());
        assertEquals(count("keywords"), 0);
    }

    @Test
    public void updatingAMissingBookChangesNothing() throws SQLException {
        Book missing = book("Missing", "magic");
        missing.setID(99);

        assertFalse(dao.store(missing));
        assertEquals(count("books"), 0);
        assertEquals(count("keywords"), 0);
    }

    @Test
    public void failedInsertIsUndoneCompletely() throws SQLException {
        execute("DROP TABLE books_keywords"); // linking the keyword fails after book and keyword were inserted
        Book book = book("A", "magic");

        assertFalse(dao.store(book));
        assertEquals(count("books"), 0);
        assertEquals(count("keywords"), 0);
        assertEquals(book.getID(), DBConnection.INVALID_ID);
    }

    @Test
    public void removeDeletesTheBookAndItsUnusedKeywords() throws SQLException {
        Book book = store("A", "unused", "shared");
        store("B", "shared");

        assertTrue(dao.remove(book.getID()));
        assertEquals(titles(dao.loadAll()), List.of("B"));
        assertEquals(texts(new KeywordDAO().loadAll()), List.of("shared"));
        assertEquals(count("books_keywords"), 1);
    }

    @Test
    public void findsBooksByKeywordIgnoringCase() {
        store("A", "Märchen", "märchen");
        store("B", "MÄRCHEN");
        store("C", "other");

        assertEquals(titles(dao.findBooksByKeyword("mÄrchen")), List.of("A", "B"));
    }

    @Test
    public void findsOnlyWholeKeywords() {
        store("A", "magic");

        assertTrue(dao.findBooksByKeyword("mag").isEmpty());
        assertTrue(dao.findBooksByKeyword("").isEmpty());
        assertTrue(dao.findBooksByKeyword("' OR '1'='1").isEmpty());
    }

    private Book store(String title, String... keywords) {
        Book book = book(title, keywords);
        assertTrue(dao.store(book));
        return book;
    }

    private static List<String> titles(List<Book> books) {
        return books.stream().map(Book::getTitle).collect(Collectors.toList());
    }
}

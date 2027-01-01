package bookstore.dataobjects;

import bookstore.db.DBConnection;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Vector;

import static org.testng.Assert.*;

public class BookTest {

    @Test
    public void newBookIsEmptyAndHasNoId() {
        Book book = new Book();

        assertEquals(book.getID(), DBConnection.INVALID_ID);
        assertEquals(book.getAuthor(), "");
        assertEquals(book.getTitle(), "");
        assertEquals(book.getDescription(), "");
        assertEquals(book.getRating(), 0);
        assertEquals(book.getType(), 0);
        assertEquals(book.getLanguage(), 0);
        assertTrue(book.getKeywords().isEmpty());
    }

    @Test
    public void constructorAssignsEveryValue() {
        Vector<Keyword> keywords = new Vector<>(List.of(new Keyword("magic")));
        Book book = new Book("Author", "Title", "Description", 5, 4, 2, keywords);

        assertEquals(book.getAuthor(), "Author");
        assertEquals(book.getTitle(), "Title");
        assertEquals(book.getDescription(), "Description");
        assertEquals(book.getRating(), 5);
        assertEquals(book.getType(), 4);
        assertEquals(book.getLanguage(), 2);
        assertSame(book.getKeywords(), keywords);
    }

    @Test
    public void settersChangeTheValues() {
        Vector<Keyword> keywords = new Vector<>();
        Book book = new Book();
        book.setID(7);
        book.setAuthor("Author");
        book.setTitle("Title");
        book.setDescription("Description");
        book.setRating(1);
        book.setType(2);
        book.setLanguage(1);
        book.setKeywords(keywords);

        assertEquals(book.getID(), 7);
        assertEquals(book.getAuthor(), "Author");
        assertEquals(book.getTitle(), "Title");
        assertEquals(book.getDescription(), "Description");
        assertEquals(book.getRating(), 1);
        assertEquals(book.getType(), 2);
        assertEquals(book.getLanguage(), 1);
        assertSame(book.getKeywords(), keywords);
    }

    @Test
    public void toStringIsTheTitle() {
        Book book = new Book();
        book.setTitle("Momo");

        assertEquals(book.toString(), "Momo");
    }

    @Test
    public void keywordStoresItsText() {
        assertEquals(new Keyword().getKeyword(), "");

        Keyword keyword = new Keyword("magic");
        assertEquals(keyword.getKeyword(), "magic");
        keyword.setKeyword("funny");
        assertEquals(keyword.getKeyword(), "funny");
    }
}

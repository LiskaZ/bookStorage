package bookstore.db;

import bookstore.dataobjects.Book;
import bookstore.dataobjects.Keyword;
import bookstore.testutil.DatabaseTest;
import org.testng.annotations.Test;

import java.sql.SQLException;
import java.util.List;

import static org.testng.Assert.*;

public class KeywordDAOTest extends DatabaseTest {

    private final KeywordDAO dao = new KeywordDAO();

    @Test
    public void storesAndLoadsAKeyword() {
        Keyword keyword = new Keyword("it's magic");

        assertTrue(dao.store(keyword));
        assertEquals(dao.load(keyword.getID()).getKeyword(), "it's magic");
    }

    @Test
    public void storingAnExistingKeywordReusesIt() throws SQLException {
        Keyword first = new Keyword("magic");
        Keyword second = new Keyword("magic");
        dao.store(first);

        assertTrue(dao.store(second));
        assertEquals(second.getID(), first.getID());
        assertEquals(count("keywords"), 1);
    }

    @Test
    public void loadReturnsNullForAnUnknownId() {
        assertNull(dao.load(99));
        assertNull(dao.loadLazy(99));
    }

    @Test
    public void removesAKeyword() {
        Keyword keyword = new Keyword("magic");
        dao.store(keyword);

        assertTrue(dao.remove(keyword));
        assertTrue(dao.loadAll().isEmpty());
    }

    @Test
    public void loadForBookReturnsOnlyItsKeywordsInOrder() throws SQLException {
        Book book = book("Momo", "time", "magic");
        new BookDAO().store(book);
        new BookDAO().store(book("Other", "other"));

        assertEquals(texts(dao.loadForBook(book.getID())), List.of("time", "magic"));
        assertTrue(dao.loadForBook(99).isEmpty());
    }
}

package bookstore.db.daobase;

import bookstore.dataobjects.Book;
import bookstore.dataobjects.DBObject;
import bookstore.dataobjects.Keyword;
import bookstore.dataobjects.annotations.DBFKEntity;
import bookstore.db.BookDAO;
import bookstore.db.KeywordDAO;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

public class DBObjectMetaInfoHelperTest {

    private final DBObjectMetaInfoHelper<Book> book = new DBObjectMetaInfoHelper<>(new Book());
    private final DBObjectMetaInfoHelper<Review> review = new DBObjectMetaInfoHelper<>(new Review());

    /** Example of an object with a foreign key, the program itself has none at the moment. */
    private static class Review extends DBObject {
        @DBFKEntity(name = "fkbooks")
        private Book book;
    }

    @Test
    public void readsTableAndColumnNames() {
        assertEquals(book.getDbTableName(), "Books");
        assertEquals(book.getDBFieldNames(), List.of("Author", "title", "description", "language", "type", "rating"));
    }

    @Test
    public void objectWithoutAnnotationHasNoTable() {
        assertEquals(new DBObjectMetaInfoHelper<>("text").getDbTableName(), "");
        assertFalse(new DBObjectMetaInfoHelper<>("text").hasPK());
    }

    @Test
    public void findsThePrimaryKeyOfTheParentClass() {
        assertTrue(book.hasPK());
        assertEquals(book.getPKColName(), "ID");
    }

    @Test
    public void findsForeignKeys() {
        assertEquals(review.getFKFieldNames(), List.of("fkbooks"));
        assertTrue(book.getFKFields().isEmpty());
    }

    @Test
    public void findsTheFieldThatPointsBackToTheObject() {
        assertEquals(book.getForeignKeyField(Review.class).getName(), "book");
        assertEquals(book.getForeignKeyField(new Review()).getName(), "book");
        assertNull(book.getForeignKeyField(Keyword.class), "a keyword has no foreign key to a book");
    }

    @Test
    public void nullFieldsAreLeftOut() {
        Book withoutTitle = new Book();
        withoutTitle.setTitle(null);

        assertEquals(book.getNonNullFields(new Book()).size(), 6);
        assertEquals(book.getNonNullFields(withoutTitle).size(), 5);
    }

    @Test
    public void createsInstancesAndDaos() {
        assertNotNull(book.createInstance());
        assertEquals(((Object) book.createDao(Book.class)).getClass(), BookDAO.class);
        assertEquals(((Object) book.createDao(Keyword.class)).getClass(), KeywordDAO.class);
    }
}

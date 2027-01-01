package bookstore.db.daobase;

import bookstore.dataobjects.Book;
import bookstore.dataobjects.Keyword;
import bookstore.db.DBConnection;
import org.testng.annotations.Test;

import java.util.Vector;

import static org.testng.Assert.assertEquals;

public class DBQueryCreatorTest {

    private final DBQueryCreator<Book> books = new DBQueryCreator<>(new DBObjectMetaInfoHelper<>(new Book()));
    private final DBQueryCreator<Keyword> keywords = new DBQueryCreator<>(new DBObjectMetaInfoHelper<>(new Keyword()));

    private static Book book() {
        return new Book("Ende", "Momo", "Time", 5, 4, 1, new Vector<>());
    }

    @Test
    public void insertQuery() {
        assertEquals(books.createInsertQuery(book()),
                "INSERT INTO Books(Author, title, description, language, type, rating)" +
                        " VALUES ('Ende', 'Momo', 'Time', 1, 4, 5)");
    }

    @Test
    public void insertQuerySkipsNullValues() {
        Book book = book();
        book.setDescription(null);

        assertEquals(books.createInsertQuery(book),
                "INSERT INTO Books(Author, title, language, type, rating) VALUES ('Ende', 'Momo', 1, 4, 5)");
    }

    @Test
    public void updateQuery() {
        Book book = book();
        book.setID(7);

        assertEquals(books.createUpdateQuery(book),
                "UPDATE Books SET Author = 'Ende', title = 'Momo', description = 'Time'," +
                        " language = 1, type = 4, rating = 5 WHERE ID = 7");
    }

    @Test
    public void singleQuotesAreDoubled() {
        assertEquals(keywords.createInsertQuery(new Keyword("it's")),
                "INSERT INTO Keywords(keyword) VALUES ('it''s')");
    }

    @Test
    public void selectQueryForOneOrAll() {
        assertEquals(keywords.createSelectQuery(3), "SELECT ID, keyword FROM Keywords WHERE ID = 3 LIMIT 1");
        assertEquals(keywords.createSelectQuery(DBConnection.INVALID_ID), "SELECT ID, keyword FROM Keywords");
    }

    @Test
    public void selectQueryForForeignKey() {
        assertEquals(keywords.createSelectQueryFK("fkbooks", 3), "SELECT ID, keyword FROM Keywords WHERE fkbooks = 3");
    }

    @Test
    public void deleteQuery() {
        assertEquals(books.createDeleteQuery(3), "DELETE FROM Books WHERE ID = 3");
    }
}

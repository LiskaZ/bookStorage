package bookstore.db;

import bookstore.testutil.DatabaseTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.sql.ResultSet;
import java.sql.SQLException;

import static org.testng.Assert.*;

public class DBConnectionTest extends DatabaseTest {

    private DBConnection db;

    @BeforeMethod
    public void createConnection() {
        db = new DBConnection();
    }

    @Test
    public void insertQueryReturnsTheNewId() {
        int first = db.insertQuery("INSERT INTO keywords(keyword) VALUES ('a')");
        int second = db.insertQuery("INSERT INTO keywords(keyword) VALUES ('b')");

        assertNotEquals(first, DBConnection.INVALID_ID);
        assertEquals(second, first + 1);
    }

    @Test
    public void insertQueryReturnsInvalidIdOnError() {
        assertEquals(db.insertQuery("INSERT INTO missing VALUES (1)"), DBConnection.INVALID_ID);
    }

    @Test
    public void selectQueryReturnsTheRows() throws SQLException {
        db.insertQuery("INSERT INTO keywords(keyword) VALUES ('a')");

        try (ResultSet res = db.selectQuery("  SELECT keyword FROM keywords  ")) {
            assertTrue(res.next());
            assertEquals(res.getString(1), "a");
            assertFalse(res.next());
        }
    }

    @Test
    public void selectQueryReturnsNullOnError() {
        assertNull(db.selectQuery("SELECT * FROM missing"));
    }

    @Test
    public void deleteQueryTellsWhetherItWorked() throws SQLException {
        db.insertQuery("INSERT INTO keywords(keyword) VALUES ('a')");

        assertTrue(db.deleteQuery("DELETE FROM keywords"));
        assertEquals(count("keywords"), 0);
        assertTrue(db.deleteQuery("DELETE FROM keywords"), "deleting nothing is no error");
        assertFalse(db.deleteQuery("DELETE FROM missing"));
    }

    @Test
    public void queryTellsWhetherItWorked() {
        assertTrue(db.query("INSERT INTO keywords(keyword) VALUES ('a')"));
        assertTrue(db.query("SELECT * FROM keywords"));
        assertFalse(db.query("INSERT INTO keywords(keyword) VALUES ('a')"), "keywords are unique");
    }
}

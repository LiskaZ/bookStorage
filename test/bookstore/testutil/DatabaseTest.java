package bookstore.testutil;

import bookstore.dataobjects.Book;
import bookstore.dataobjects.Keyword;
import bookstore.db.DBConnection;
import bookstore.db.IDBConnecter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Vector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Base class for all tests that need a database. Every test gets its own empty in-memory database,
 * created from bookStore.db.sql, so the real bookStore.db is never touched.
 */
public abstract class DatabaseTest {

    private Connection connection;

    @BeforeMethod
    public void createDatabase() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        String schema = Files.readString(Path.of("bookStore.db.sql"))
                .replace("BEGIN TRANSACTION;", "")
                .replace("COMMIT;", "");
        for (String sql : schema.split(";")) {
            if (!sql.isBlank()) {
                execute(sql);
            }
        }
        DBConnection.setDBConnecter(new InMemoryConnecter(connection));
    }

    @AfterMethod(alwaysRun = true)
    public void closeDatabase() throws SQLException {
        connection.close();
    }

    protected void execute(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    protected int count(String table) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet res = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return res.getInt(1);
        }
    }

    protected static Book book(String title, String... keywords) {
        Vector<Keyword> list = Stream.of(keywords).map(Keyword::new).collect(Collectors.toCollection(Vector::new));
        return new Book("Author of " + title, title, "About " + title, 3, 1, 2, list);
    }

    protected static List<String> texts(List<Keyword> keywords) {
        return keywords.stream().map(Keyword::getKeyword).collect(Collectors.toList());
    }

    private static class InMemoryConnecter implements IDBConnecter {
        private final Connection connection;

        InMemoryConnecter(Connection connection) {
            this.connection = connection;
        }

        @Override
        public Connection connect() {
            return connection;
        }
    }
}

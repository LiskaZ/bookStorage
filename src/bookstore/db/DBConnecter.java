package bookstore.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnecter implements IDBConnecter {

    Logger logger = LoggerFactory.getLogger(DBConnecter.class);

    private Connection conn = null;

    public Connection connect() {
        try {
            if(conn == null || conn.isClosed()) {
                try {
                    // bookstore.components.db parameters
                    String url = "jdbc:sqlite:bookStore.db";
                    // create a connection to the database
                    conn = DriverManager.getConnection(url);
                    logger.info("Connection to SQLite has been established.");
                } catch (
                        SQLException e) {
                    e.printStackTrace();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return conn;
    }
}
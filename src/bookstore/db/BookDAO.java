package bookstore.db;


import bookstore.MainProgram;
import bookstore.dataobjects.Book;
import bookstore.dataobjects.Keyword;
import bookstore.db.daobase.AbstractDAO;
import bookstore.db.daobase.IDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

public class BookDAO extends AbstractDAO<Book> implements IDAO<Book> {

    public BookDAO() {
        super(new Book());
    }

    /** Loads the book including its keywords. Returns null if it does not exist or could not be read. */
    @Override
    public Book load(int id) {
        Book book = super.load(id);
        if (book != null) {
            try {
                book.setKeywords(new KeywordDAO().loadForBook(id));
            } catch (SQLException e) {
                // without its keywords the book must not be edited, saving it would delete them
                e.printStackTrace();
                return null;
            }
        }

        return book;
    }

    /** Finds all books with the given keyword, ignoring upper and lower case. */
    public Vector<Book> findBooksByKeyword(String keyword) {

        Vector<Book> searchedBooks = new Vector<>();
        DBConnection c = MainProgram.getDBConnection();
        // compared in Java because SQLite ignores case only for A-Z, not for umlauts
        String keywordIds = new KeywordDAO().loadAll().stream()
                .filter(k -> k.getKeyword().equalsIgnoreCase(keyword))
                .map(k -> String.valueOf(k.getID()))
                .collect(Collectors.joining(", "));
        // the subquery returns each book only once, even if it has several matching keywords
        String sql = "SELECT * FROM books WHERE id IN " +
                "(SELECT fkbooks FROM books_keywords WHERE fkkeywords IN (" + keywordIds + "))";
        if (!keyword.isEmpty()) {
            try (PreparedStatement statement = c.getConnection().prepareStatement(sql)) {
                ResultSet res = statement.executeQuery();
                while (res.next()) {
                    Book instance = new Book();
                    if(instance != null && readFromResultSet(res, instance, true))
                    {
                        searchedBooks.add(instance);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return searchedBooks;
    }

    /**
     * Inserts a new book, or updates it if it already has an ID. On update the links to keywords
     * are replaced by the keywords of the given book.
     */
    @Override
    public boolean store(Book obj)
    {
        int oldId = obj.getID();
        boolean stored = inTransaction(() -> storeBookWithKeywords(obj));
        if (!stored) {
            obj.setID(oldId);
        }

        return stored;
    }

    /**
     * Deletes the book and its links to keywords. Keywords still used by another book are kept,
     * keywords that no book uses anymore are deleted.
     */
    @Override
    public boolean remove(int id)
    {
        DBConnection c = MainProgram.getDBConnection();
        return inTransaction(() -> super.remove(id)
                && c.deleteQuery("DELETE FROM books_keywords WHERE fkbooks NOT IN (SELECT id FROM books)")
                && deleteUnusedKeywords());
    }

    private boolean deleteUnusedKeywords()
    {
        return MainProgram.getDBConnection().deleteQuery(
                "DELETE FROM keywords WHERE id NOT IN (SELECT fkkeywords FROM books_keywords)");
    }

    private boolean storeBookWithKeywords(Book obj)
    {
        boolean isUpdate = obj.getID() != DBConnection.INVALID_ID;
        KeywordDAO keywordDAO = new KeywordDAO();
        for (Keyword keyword : obj.getKeywords()) {
            if (!keywordDAO.store(keyword)) {
                return false;
            }
        }

        boolean result = super.store(obj);
        if (result && isUpdate) {
            result = MainProgram.getDBConnection().deleteQuery(
                    "DELETE FROM books_keywords WHERE fkbooks = " + obj.getID());
        }

        Set<Integer> linkedKeywordIds = new HashSet<>();
        Iterator<Keyword> iter = obj.getKeywords().iterator();

        while (result && iter.hasNext())
        {
            DBConnection c = MainProgram.getDBConnection();
            Keyword kw = iter.next();
            if (!linkedKeywordIds.add(kw.getID())) {
                continue; // the same keyword was entered twice, link it only once
            }
            String sql = "INSERT INTO books_keywords VALUES(" + obj.getID() + ", " + kw.getID() + ");";
            result = c.query(sql);
        }

        if (result && isUpdate) {
            result = deleteUnusedKeywords();
        }

        return result;
    }

    /** Runs the work completely or, if it fails, undoes all of its database changes. */
    private boolean inTransaction(BooleanSupplier work)
    {
        Connection connection = MainProgram.getDBConnection().getConnection();
        boolean committed = false;
        try {
            connection.setAutoCommit(false);
            try {
                if (work.getAsBoolean()) {
                    connection.commit();
                    committed = true;
                }
            } finally {
                if (!committed) {
                    connection.rollback();
                }
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return committed;
    }

}

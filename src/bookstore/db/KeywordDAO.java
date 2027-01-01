package bookstore.db;

import bookstore.MainProgram;
import bookstore.dataobjects.Keyword;
import bookstore.db.daobase.AbstractDAO;
import bookstore.db.daobase.IDAO;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class KeywordDAO extends AbstractDAO<Keyword> implements IDAO<Keyword> {

    public KeywordDAO() { super(new Keyword());}

    /** Loads the keywords linked to the given book, in the order they were entered. */
    public Vector<Keyword> loadForBook(int bookId) throws SQLException {
        Vector<Keyword> keywords = new Vector<>();
        String sql = "SELECT k.id, k.keyword FROM keywords k " +
                "JOIN books_keywords bk ON bk.fkkeywords = k.id WHERE bk.fkbooks = ? ORDER BY bk.rowid";
        try (PreparedStatement statement = MainProgram.getDBConnection().getConnection().prepareStatement(sql)) {
            statement.setInt(1, bookId);
            ResultSet res = statement.executeQuery();
            while (res.next()) {
                Keyword keyword = new Keyword(res.getString("keyword"));
                keyword.setID(res.getInt("id"));
                keywords.add(keyword);
            }
        }

        return keywords;
    }

    @Override
    public boolean store(Keyword obj) {
        Vector<Keyword> allKeywords = loadAll();
        Keyword keywordFromDB = allKeywords.stream()
                .filter(keyword -> obj.getKeyword().equals(keyword.getKeyword()))
                .findAny()
                .orElse(null);
        if (keywordFromDB != null) {
            obj.setID(keywordFromDB.getID());
            return true;
        } else {
            return super.store(obj);
        }
    };
}

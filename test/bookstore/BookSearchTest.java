package bookstore;

import bookstore.dataobjects.Book;
import bookstore.db.BookDAO;
import bookstore.testutil.DatabaseTest;
import bookstore.testutil.Ui;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.swing.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.*;

public class BookSearchTest extends DatabaseTest {

    private final BookDAO dao = new BookDAO();
    private Book first;
    private Book second;
    private BookSearch search;
    private JTable table;
    private JTextField searchField;

    @BeforeMethod
    public void createSearch() {
        first = book("First", "magic", "mystery");
        second = book("Second", "Magic");
        dao.store(first);
        dao.store(second);
        dao.store(book("Third", "other"));
        Ui.run(() -> {
            search = new BookSearch();
            table = Ui.find(search, JTable.class);
            searchField = Ui.find(search, JTextField.class);
        });
    }

    @Test
    public void showsTheBooksWithTheKeyword() {
        search("magic");

        assertEquals(titles(), List.of("First", "Second"));
    }

    @Test
    public void newSearchReplacesTheOldResults() {
        search("magic");
        search("other");
        assertEquals(titles(), List.of("Third"));

        search("nothing");
        assertEquals(titles(), List.of());
    }

    @Test
    public void selectingABookShowsItsDetails() {
        search("magic");
        Ui.run(() -> table.setRowSelectionInterval(1, 1));

        List<String> labels = Ui.labels(search);
        assertTrue(labels.containsAll(List.of("Title: Second", "Author: Author of Second", "Description: About Second",
                "Language: english", "Type: intimate", "Rating: 3")), labels.toString());
    }

    @Test
    public void refreshWithoutASearchShowsNothing() {
        Ui.run(() -> search.refreshResults());

        assertEquals(titles(), List.of());
    }

    @Test
    public void refreshShowsChangesAndKeepsSelectionAndInput() {
        search("magic");
        Ui.run(() -> {
            table.setRowSelectionInterval(1, 1);
            searchField.setText("not searched yet");
        });
        Book changed = book("Changed", "magic");
        changed.setID(second.getID());
        dao.store(changed);

        Ui.run(() -> search.refreshResults());

        assertEquals(titles(), List.of("First", "Changed"));
        assertEquals(table.getSelectedRow(), 1);
        assertTrue(Ui.labels(search).contains("Title: Changed"));
        assertEquals(searchField.getText(), "not searched yet");
    }

    @Test
    public void refreshRemovesDeletedBooksAndTheirDetails() {
        search("magic");
        Ui.run(() -> table.setRowSelectionInterval(0, 0));
        dao.remove(first.getID());

        Ui.run(() -> search.refreshResults());

        assertEquals(titles(), List.of("Second"));
        assertEquals(table.getSelectedRow(), -1);
        assertFalse(Ui.labels(search).contains("Title: First"));
    }

    @Test
    public void suggestsKeywordsThatStartWithTheInput() throws Exception {
        Ui.run(() -> searchField.setText("MAG"));
        assertEqualsNoOrder(suggestions().toArray(), new Object[]{"magic", "Magic"});

        Ui.run(() -> searchField.setText("x"));
        assertEquals(suggestions(), List.of());
    }

    @Test
    public void suggestionsDoNotTakeTheFocusWhileTyping() throws Exception {
        Ui.run(() -> searchField.setText("m"));

        assertFalse(popup().isFocusable());
    }

    @Test
    public void clickingASuggestionFillsItIn() throws Exception {
        Ui.run(() -> searchField.setText("my"));
        JMenuItem suggestion = (JMenuItem) popup().getComponent(0);
        Ui.run(suggestion::doClick);

        assertEquals(searchField.getText(), "mystery");
        assertFalse(popup().isVisible());
    }

    @Test
    public void updateSearchSuggestionsLoadsNewKeywords() throws Exception {
        dao.store(book("Fourth", "brandnew"));
        Ui.run(() -> {
            search.updateSearchSuggestions();
            searchField.setText("brand");
        });

        assertEquals(suggestions(), List.of("brandnew"));
    }

    @Test
    public void exportWithoutResultsShowsAMessage() {
        List<String> messages = Ui.run(() -> Ui.button(search, "Export to Excel").doClick());

        assertEquals(messages, List.of("There are no books to export. Please search for books first."));
    }

    @Test
    public void writesTheResultsToExcel() throws Exception {
        search("magic");
        Path file = Files.createTempFile("books", ".xlsx");
        try {
            // called directly because the button opens a file chooser
            Method write = BookSearch.class.getDeclaredMethod("writeBooksToExcel", String.class);
            write.setAccessible(true);
            write.invoke(search, file.toString());

            try (Workbook workbook = WorkbookFactory.create(file.toFile(), null, true)) {
                Sheet sheet = workbook.getSheet("Books");
                assertEquals(sheet.getPhysicalNumberOfRows(), 3);
                assertEquals(cells(sheet.getRow(0)), List.of("Author", "Title", "Description", "Language", "Type", "Rating"));
                assertEquals(cells(sheet.getRow(1)), List.of("Author of First", "First", "About First", "english", "intimate", "3.0"));
                assertEquals(cells(sheet.getRow(2)).get(1), "Second");
            }
        } finally {
            Files.delete(file);
        }
    }

    private void search(String keyword) {
        Ui.run(() -> {
            searchField.setText(keyword);
            Ui.button(search, "Search").doClick();
        });
    }

    private List<String> titles() {
        List<String> titles = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++) {
            titles.add(table.getValueAt(row, 2).toString());
        }
        return titles;
    }

    private JPopupMenu popup() throws Exception {
        Field field = BookSearch.class.getDeclaredField("suggestionsPopup");
        field.setAccessible(true);
        return (JPopupMenu) field.get(search);
    }

    private List<String> suggestions() throws Exception {
        List<String> texts = new ArrayList<>();
        for (MenuElement item : popup().getSubElements()) {
            texts.add(((JMenuItem) item).getText());
        }
        return texts;
    }

    private static List<String> cells(Row row) {
        List<String> values = new ArrayList<>();
        row.forEach(cell -> values.add(cell.toString()));
        return values;
    }
}

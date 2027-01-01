package bookstore;

import bookstore.dataobjects.Book;
import bookstore.db.BookDAO;
import bookstore.testutil.DatabaseTest;
import bookstore.testutil.Ui;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.*;

public class BookOverviewTest extends DatabaseTest {

    private static final int TITLE = 2;
    private static final int EDIT = 5;
    private static final int DELETE = 6;

    private final BookDAO dao = new BookDAO();
    private Book b;
    private BookOverview overview;
    private JTable table;

    @BeforeMethod
    public void createOverview() {
        b = book("b");
        dao.store(b);
        dao.store(book("C"));
        dao.store(book("a"));
        Ui.run(() -> {
            overview = new BookOverview();
            table = overview.bookOverview;
            table.setSize(700, 300);
            table.doLayout();
            table.getTableHeader().setSize(700, 20);
        });
    }

    @Test
    public void showsAllBooks() {
        assertEquals(titles(), List.of("b", "C", "a"));
        assertEquals(table.getValueAt(0, 0), b.getID());
        assertEquals(table.getValueAt(0, 1), "Author of b");
        assertEquals(table.getValueAt(0, 3), "intimate");
        assertEquals(table.getValueAt(0, 4), 3);
    }

    @Test
    public void editComesBeforeDelete() {
        assertEquals(table.getColumnName(EDIT), "Edit");
        assertEquals(table.getColumnName(DELETE), "Delete");
    }

    @Test
    public void clickingTheHeaderSortsIgnoringCase() {
        Ui.run(() -> clickHeader(TITLE));

        assertEquals(titles(), List.of("a", "b", "C"));
    }

    @Test
    public void clickingTheHeaderAgainReversesTheOrder() {
        Ui.run(() -> clickHeader(TITLE));
        Ui.run(() -> clickHeader(TITLE));

        assertEquals(titles(), List.of("C", "b", "a"));
    }

    @Test
    public void idsAreSortedAsNumbers() {
        Ui.run(() -> {
            table.setValueAt(100, 0, 0);
            table.setValueAt(20, 1, 0);
            table.setValueAt(3, 2, 0);
            clickHeader(0);
        });

        assertEquals(List.of(table.getValueAt(0, 0), table.getValueAt(1, 0), table.getValueAt(2, 0)), List.of(3, 20, 100));
    }

    @Test
    public void clickingTheHeaderOfAButtonDoesNotSort() {
        Ui.run(() -> {
            clickHeader(TITLE);
            clickHeader(EDIT);
            clickHeader(DELETE);
        });

        assertEquals(titles(), List.of("a", "b", "C"));
    }

    @Test
    public void clickingEditPassesTheIdOfTheBookEvenIfSorted() {
        List<Integer> edited = new ArrayList<>();
        overview.setOnEditBook(edited::add);

        Ui.run(() -> {
            sortByTitle();
            click(1, EDIT);
            click(1, TITLE); // only the button opens the book
        });

        assertEquals(table.getValueAt(1, TITLE), "b");
        assertEquals(edited, List.of(b.getID()));
    }

    @Test
    public void clickingDeleteRemovesTheBookEvenIfSorted() {
        List<String> events = new ArrayList<>();
        overview.setOnBookRemoved(() -> events.add("removed"));

        List<String> messages = Ui.run(() -> {
            sortByTitle();
            pressDelete(1);
        });

        assertEquals(messages, List.of("b removed"));
        assertEquals(events, List.of("removed"));
        assertEquals(titles(), List.of("a", "C"));
        assertNull(dao.load(b.getID()));
    }

    @Test
    public void failedDeleteKeepsTheRow() throws Exception {
        execute("DROP TABLE books_keywords");

        List<String> messages = Ui.run(() -> pressDelete(0));

        assertEquals(messages, List.of("b could not be removed."));
        assertEquals(titles(), List.of("b", "C", "a"));
    }

    @Test
    public void updateBookChangesItsRow() {
        Book changed = new Book("New author", "New title", "", 5, 4, 1, null);
        changed.setID(b.getID());

        Ui.run(() -> overview.updateBook(changed));

        assertEquals(titles(), List.of("New title", "C", "a"));
        assertEquals(table.getValueAt(0, 1), "New author");
        assertEquals(table.getValueAt(0, 3), "funny or magic");
        assertEquals(table.getValueAt(0, 4), 5);
    }

    private void sortByTitle() {
        table.getRowSorter().toggleSortOrder(TITLE);
    }

    private void pressDelete(int row) {
        ((JButton) table.getCellEditor(row, DELETE).getTableCellEditorComponent(
                table, table.getValueAt(row, DELETE), false, row, DELETE)).doClick();
    }

    private void click(int row, int column) {
        click(table, table.getCellRect(row, column, true));
    }

    private void clickHeader(int column) {
        click(table.getTableHeader(), table.getTableHeader().getHeaderRect(column));
    }

    private static void click(Component component, Rectangle r) {
        component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_CLICKED, 0, InputEvent.BUTTON1_DOWN_MASK,
                (int) r.getCenterX(), (int) r.getCenterY(), 1, false, MouseEvent.BUTTON1));
    }

    private List<String> titles() {
        List<String> titles = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++) {
            titles.add(table.getValueAt(row, TITLE).toString());
        }
        return titles;
    }
}

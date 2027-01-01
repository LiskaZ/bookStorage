package bookstore;

import bookstore.db.BookDAO;
import bookstore.testutil.BookForm;
import bookstore.testutil.DatabaseTest;
import bookstore.testutil.Ui;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static org.testng.Assert.*;

/** Tests that the tabs of the program work together. */
public class MainProgramTest extends DatabaseTest {

    private JTabbedPane tabs;
    private JTable overview;
    private JTable results;

    @BeforeMethod
    public void createProgram() {
        new BookDAO().store(book("Momo", "magic"));
        Ui.run(() -> {
            tabs = Ui.find(new MainProgram(), JTabbedPane.class);
            overview = Ui.find((Container) tabs.getComponentAt(0), JTable.class);
            Container search = (Container) tabs.getComponentAt(1);
            results = Ui.find(search, JTable.class);
            Ui.find(search, JTextField.class).setText("magic");
            Ui.button(search, "Search").doClick();
        });
    }

    @Test
    public void hasAllTabsWithIcons() {
        assertEquals(tabs.getTabCount(), 3);
        assertEquals(List.of(tabs.getTitleAt(0), tabs.getTitleAt(1), tabs.getTitleAt(2)),
                List.of("Overview", "Search Books", "Add Book"));
        assertNotNull(tabs.getIconAt(0), "images/book.png was not found");
    }

    @Test
    public void deletingABookRemovesItFromTheSearchResults() {
        assertEquals(results.getRowCount(), 1);

        pressDelete(0);

        assertEquals(overview.getRowCount(), 0);
        assertEquals(results.getRowCount(), 0);
    }

    @Test
    public void editingABookUpdatesTheSearchResults() {
        int id = (Integer) overview.getValueAt(0, 0);
        BookOverview bo = (BookOverview) tabs.getComponentAt(0);
        BookSearch bs = (BookSearch) tabs.getComponentAt(1);

        Ui.run(() -> BookRegistration.showEditDialog(id, bo, bs), dialog -> {
            BookForm form = new BookForm(dialog.getContentPane());
            form.title.setText("Changed");
            form.click("Save");
        });

        assertEquals(overview.getValueAt(0, 2), "Changed");
        assertEquals(results.getValueAt(0, 2), "Changed");
    }

    @Test
    public void addedBookCanBeDeletedAgain() {
        Ui.run(() -> {
            BookForm form = new BookForm((Container) tabs.getComponentAt(2));
            form.fill("Ende", "Added", "Description", 1, 1, 1);
            form.click("Submit");
        });
        assertEquals(overview.getValueAt(1, 2), "Added");

        pressDelete(1);

        assertEquals(overview.getRowCount(), 1);
        assertEquals(new BookDAO().loadAll().size(), 1);
    }

    private void pressDelete(int row) {
        int column = overview.getColumn("Delete").getModelIndex();
        Ui.run(() -> ((JButton) overview.getCellEditor(row, column).getTableCellEditorComponent(
                overview, overview.getValueAt(row, column), false, row, column)).doClick());
    }
}

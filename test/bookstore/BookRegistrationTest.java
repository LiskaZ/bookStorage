package bookstore;

import bookstore.dataobjects.Book;
import bookstore.db.BookDAO;
import bookstore.testutil.BookForm;
import bookstore.testutil.DatabaseTest;
import bookstore.testutil.FakeOpenLibrary;
import bookstore.testutil.Ui;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

public class BookRegistrationTest extends DatabaseTest {

    private final BookDAO dao = new BookDAO();
    private BookOverview overview;
    private BookSearch search;
    private BookForm form;

    @BeforeMethod
    public void createForm() {
        Ui.run(() -> {
            overview = new BookOverview();
            search = new BookSearch();
            form = new BookForm(new BookRegistration(overview, search).createBookRegistration("Add Book"));
        });
    }

    @Test
    public void submitStoresTheBookAndClearsTheForm() {
        List<String> messages = Ui.run(() -> {
            form.fill("Ende", "Momo", "Time", 1, 4, 5, "time", "magic");
            form.click("Submit");
        });

        assertEquals(messages, List.of("Book Momo added to database."));
        Book stored = dao.load(dao.loadAll().get(0).getID());
        assertEquals(stored.getAuthor(), "Ende");
        assertEquals(stored.getTitle(), "Momo");
        assertEquals(stored.getDescription(), "Time");
        assertEquals(stored.getLanguage(), 1);
        assertEquals(stored.getType(), 4);
        assertEquals(stored.getRating(), 5);
        assertEquals(texts(stored.getKeywords()), List.of("time", "magic"));
        assertEquals(overview.bookOverview.getValueAt(0, 2), "Momo");
        assertFormIsEmpty();
    }

    @DataProvider
    public Object[][] incompleteBooks() {
        return new Object[][]{
                {"", "Momo", "Time", 1, 4, 5},
                {"Ende", "", "Time", 1, 4, 5},
                {"Ende", "Momo", "", 1, 4, 5},
                {"Ende", "Momo", "Time", 0, 4, 5},
                {"Ende", "Momo", "Time", 1, 0, 5},
                {"Ende", "Momo", "Time", 1, 4, 0},
        };
    }

    @Test(dataProvider = "incompleteBooks")
    public void incompleteBookIsNotStored(String author, String title, String description, int language, int type, int rating) {
        Ui.run(() -> {
            form.fill(author, title, description, language, type, 5);
            if (rating == 0) {
                form.rating.starsReset();
            }
            form.click("Submit");
        });

        assertTrue(dao.loadAll().isEmpty());
        assertEquals(form.title.getText(), title, "the input must be kept");
    }

    @Test
    public void failedSaveShowsAnErrorAndKeepsTheInput() throws Exception {
        execute("DROP TABLE books_keywords");

        List<String> messages = Ui.run(() -> {
            form.fill("Ende", "Momo", "Time", 1, 4, 5, "magic");
            form.click("Submit");
        });

        assertEquals(messages, List.of("Book Momo could not be saved. The database was not changed."));
        assertEquals(form.title.getText(), "Momo");
        assertEquals(overview.bookOverview.getRowCount(), 0);
    }

    @Test
    public void resetClearsTheForm() {
        Ui.run(() -> {
            form.fill("Ende", "Momo", "Time", 1, 4, 5, "time");
            form.click("Reset");
        });

        assertFormIsEmpty();
    }

    @Test
    public void editDialogShowsTheSavedValues() {
        Book book = storedBook();

        Ui.run(() -> BookRegistration.showEditDialog(book.getID(), overview, search), dialog -> {
            BookForm edit = new BookForm(dialog.getContentPane());
            edit.fill("x", "x", "x", 1, 1, 1, "x", "x", "x");
            edit.click("Reset");

            assertEquals(edit.author.getText(), "Author of Momo");
            assertEquals(edit.title.getText(), "Momo");
            assertEquals(edit.description.getText(), "About Momo");
            assertEquals(edit.language.getSelectedItem(), "english");
            assertEquals(edit.type.getSelectedItem(), "intimate");
            assertEquals(edit.rating.getStar(), 3);
            assertEquals(edit.keywords.get(0).getText(), "time");
            assertEquals(edit.keywords.get(1).getText(), "magic");
            assertEquals(edit.keywords.get(2).getText(), "");
        });
    }

    @Test
    public void savingInTheEditDialogUpdatesTheBook() {
        Book book = storedBook();

        Ui.run(() -> BookRegistration.showEditDialog(book.getID(), overview, search), dialog -> {
            BookForm edit = new BookForm(dialog.getContentPane());
            edit.title.setText("Changed");
            edit.keywords.get(0).setText("");
            edit.click("Save");
            assertFalse(dialog.isVisible(), "saving closes the dialog");
        });

        assertEquals(dao.loadAll().size(), 1);
        assertEquals(dao.load(book.getID()).getTitle(), "Changed");
        assertEquals(texts(dao.load(book.getID()).getKeywords()), List.of("magic"));
        assertEquals(overview.bookOverview.getValueAt(0, 2), "Changed");
    }

    @Test
    public void closingTheEditDialogChangesNothing() {
        Book book = storedBook();

        Ui.run(() -> BookRegistration.showEditDialog(book.getID(), overview, search),
                dialog -> new BookForm(dialog.getContentPane()).title.setText("Changed"));

        assertEquals(dao.load(book.getID()).getTitle(), "Momo");
    }

    @Test
    public void editingAMissingBookShowsAnError() {
        List<String> messages = Ui.run(() -> BookRegistration.showEditDialog(99, overview, search));

        assertEquals(messages, List.of("The book could not be loaded."));
    }

    @DataProvider
    public Object[][] invalidIsbns() {
        return new Object[][]{{""}, {"123456789"}, {"12345678901"}, {"12345678901234"}, {"12345abcde"},
                {"12345678X0"}, {"123456789012X"}};
    }

    @Test(dataProvider = "invalidIsbns")
    public void invalidIsbnShowsAnError(String isbn) {
        List<String> messages = Ui.run(() -> {
            form.isbn.setText(isbn);
            form.click("Load From ISBN");
        });

        assertEquals(messages, List.of("A valid ISBN has either 10 or 13 digits. The last of 10 digits may also be an X."));
    }

    @DataProvider
    public Object[][] validIsbns() {
        return new Object[][]{{"1234567890123", "1234567890123"}, {"1234567890", "1234567890"},
                {"080442957X", "080442957X"}, {"080442957x", "080442957X"}};
    }

    @Test(dataProvider = "validIsbns")
    public void loadsTitleAndAuthorForAnIsbn(String isbn, String queriedIsbn) throws Exception {
        try (FakeOpenLibrary library = new FakeOpenLibrary()) {
            library.answer("/isbn/" + queriedIsbn + ".json", "{\"title\": \"Momo\", \"authors\": [{\"key\": \"/authors/A1\"}]}");
            library.answer("/authors/A1.json", "{\"name\": \"Michael Ende\"}");

            Ui.run(() -> {
                form.isbn.setText(isbn);
                form.click("Load From ISBN");
            });
            // the data is loaded in the background
            for (int i = 0; i < 100 && form.title.getText().isEmpty(); i++) {
                Thread.sleep(50);
            }
        }

        assertEquals(form.title.getText(), "Momo");
        assertEquals(form.author.getText(), "Michael Ende");
    }

    private Book storedBook() {
        Book book = book("Momo", "time", "magic");
        dao.store(book);
        Ui.run(() -> overview.addBook(new Object[]{book.getID(), book.getAuthor(), book.getTitle(),
                "intimate", book.getRating(), book.getID(), book.getID()}));
        return book;
    }

    private void assertFormIsEmpty() {
        assertEquals(form.author.getText(), "");
        assertEquals(form.title.getText(), "");
        assertEquals(form.description.getText(), "");
        assertEquals(form.language.getSelectedIndex(), 0);
        assertEquals(form.type.getSelectedIndex(), 0);
        assertEquals(form.rating.getStar(), 0);
        form.keywords.forEach(keyword -> assertEquals(keyword.getText(), ""));
    }
}

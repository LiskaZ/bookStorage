package bookstore.isbn;

import bookstore.testutil.FakeOpenLibrary;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class OpenLibraryJSONQueryTest {

    private FakeOpenLibrary library;

    @BeforeMethod
    public void startLibrary() throws Exception {
        library = new FakeOpenLibrary();
    }

    @AfterMethod(alwaysRun = true)
    public void stopLibrary() throws Exception {
        library.close();
    }

    @Test
    public void loadsTitleAndAuthor() {
        library.answer("/isbn/1234567890.json", "{\"title\": \"Momo\", \"authors\": [{\"key\": \"/authors/A1\"}]}");
        library.answer("/authors/A1.json", "{\"name\": \"Michael Ende\"}");

        ISBNBook book = OpenLibraryJSONQuery.queryBook("1234567890");

        assertEquals(book.title, "Momo");
        assertEquals(book.author, "Michael Ende");
        assertEquals(book.ISBN, "1234567890");
    }

    @Test
    public void authorStaysEmptyIfThereIsNone() {
        library.answer("/isbn/1234567890.json", "{\"title\": \"Momo\"}");

        ISBNBook book = OpenLibraryJSONQuery.queryBook("1234567890");

        assertEquals(book.title, "Momo");
        assertEquals(book.author, "");
    }

    @Test
    public void unknownIsbnGivesAnInvalidBook() {
        assertFalse(OpenLibraryJSONQuery.queryBook("1234567890").isValid());
    }
}

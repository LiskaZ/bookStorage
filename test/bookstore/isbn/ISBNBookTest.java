package bookstore.isbn;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class ISBNBookTest {

    @Test
    public void isValidWithTitleOrAuthor() {
        assertTrue(new ISBNBook("Title", "Author", "1").isValid());
        assertTrue(new ISBNBook("Title", "", "1").isValid());
        assertTrue(new ISBNBook("", "Author", "1").isValid());
        assertFalse(new ISBNBook("", "", "1").isValid());
    }

    @Test
    public void toStringContainsAllValues() {
        assertEquals(new ISBNBook("Momo", "Ende", "123").toString(), "Title: Momo, Author: Ende, ISBN: 123");
    }
}

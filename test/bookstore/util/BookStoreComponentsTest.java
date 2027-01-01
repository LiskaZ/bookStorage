package bookstore.util;

import org.testng.annotations.Test;

import javax.swing.*;

import static org.testng.Assert.*;

public class BookStoreComponentsTest {

    @Test
    public void componentsShowTheGivenText() {
        assertEquals(BookStoreComponents.createButton("Save").getText(), "Save");
        assertEquals(BookStoreComponents.createLabel("Author").getText(), "Author");
        assertEquals(BookStoreComponents.createTitle("Overview").getText(), "Overview");
    }

    @Test
    public void titleIsCentered() {
        assertEquals(BookStoreComponents.createTitle("Overview").getHorizontalAlignment(), JLabel.CENTER);
    }

    @Test
    public void textFieldIsEmpty() {
        assertEquals(BookStoreComponents.createTextField().getText(), "");
    }
}

package bookstore.testutil;

import bookstore.starrating.StarRating;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Access to the input fields of the form for adding and editing books. */
public class BookForm {

    public final JTextField isbn;
    public final JTextField author;
    public final JTextField title;
    public final JTextField description;
    public final List<JTextField> keywords;
    public final JComboBox<?> language;
    public final JComboBox<?> type;
    public final StarRating rating;
    private final Container container;

    public BookForm(Container container) {
        this.container = container;
        List<JTextField> fields = Ui.findAll(container, JTextField.class);
        isbn = fields.get(0);
        author = fields.get(1);
        title = fields.get(2);
        description = fields.get(3);
        keywords = fields.subList(4, 11);
        language = Ui.findAll(container, JComboBox.class).get(0);
        type = Ui.findAll(container, JComboBox.class).get(1);
        rating = Ui.find(container, StarRating.class);
    }

    public void fill(String author, String title, String description, int language, int type, int rating, String... keywords) {
        this.author.setText(author);
        this.title.setText(title);
        this.description.setText(description);
        this.language.setSelectedIndex(language);
        this.type.setSelectedIndex(type);
        this.rating.setStar(rating);
        for (int i = 0; i < keywords.length; i++) {
            this.keywords.get(i).setText(keywords[i]);
        }
    }

    public void click(String button) {
        Ui.button(container, button).doClick();
    }
}

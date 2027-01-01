package bookstore;

import org.testng.annotations.Test;

import javax.swing.*;

import static org.testng.Assert.*;

public class ButtonRendererTest {

    private final JTable table = new JTable(1, 1);
    private final ButtonRenderer renderer = new ButtonRenderer("Edit");

    @Test
    public void showsItsTextInsteadOfTheCellValue() {
        JButton button = (JButton) renderer.getTableCellRendererComponent(table, 42, false, false, 0, 0);

        assertEquals(button.getText(), "Edit");
    }

    @Test
    public void usesTheSelectionColorsOnlyIfSelected() {
        assertEquals(renderer.getTableCellRendererComponent(table, 42, true, false, 0, 0).getBackground(),
                table.getSelectionBackground());
        assertEquals(renderer.getTableCellRendererComponent(table, 42, false, false, 0, 0).getBackground(),
                UIManager.getColor("Button.background"));
    }
}

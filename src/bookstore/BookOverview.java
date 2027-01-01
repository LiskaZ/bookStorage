package bookstore;

import bookstore.dataobjects.Book;
import bookstore.db.BookDAO;
import bookstore.util.BookUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import static bookstore.util.BookStoreComponents.createTitle;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Vector;
import java.util.function.IntConsumer;

public class BookOverview extends JPanel {

    private final String[] columnNames = { "ID", "Author", "Title", "Type", "Rating", "Edit", "Delete" };
    DefaultTableModel tableModel= new DefaultTableModel(columnNames, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column == 6; // only "Delete" uses a cell editor
        }
    };
    JTable bookOverview = new JTable(tableModel);
    private Runnable onBookRemoved = () -> {};
    private IntConsumer onEditBook = bookId -> {};

    public BookOverview() {
        super();

        createBookOverview("Overview");
    }

    public void createBookOverview(String text) {
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        JLabel title = createTitle(text);

        this.add(title, CENTER_ALIGNMENT);
        this.add(Box.createHorizontalGlue());

        getBooksFromDataBase();
        renderBookTable();

        this.add(bookOverview.getTableHeader(), CENTER_ALIGNMENT);
        this.add(new JScrollPane(bookOverview), CENTER_ALIGNMENT);
    }

    private void renderBookTable() {
        bookOverview.setRowHeight(30);
        bookOverview.getColumn("ID").setMaxWidth(30);
        bookOverview.getColumn("Rating").setMaxWidth(40);
        bookOverview.getColumn("Type").setMaxWidth(70);
        bookOverview.getColumn("Delete").setMaxWidth(42);
        bookOverview.getColumn("Delete").setCellRenderer(new ButtonRenderer("x"));
        bookOverview.getColumn("Delete").setCellEditor(
                new ButtonEditor(new JCheckBox(), this));
        bookOverview.getColumn("Edit").setMinWidth(60);
        bookOverview.getColumn("Edit").setMaxWidth(60);
        bookOverview.getColumn("Edit").setCellRenderer(new ButtonRenderer("Edit"));
        bookOverview.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = bookOverview.rowAtPoint(e.getPoint());
                int column = bookOverview.columnAtPoint(e.getPoint());
                if (SwingUtilities.isLeftMouseButton(e) && row >= 0 && column >= 0
                        && "Edit".equals(bookOverview.getColumnName(column))) {
                    int modelRow = bookOverview.convertRowIndexToModel(row);
                    onEditBook.accept((Integer) tableModel.getValueAt(modelRow, 0));
                }
            }
        });

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        bookOverview.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        bookOverview.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        bookOverview.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        // Enable sorting. The table itself sorts when a header is clicked and reverses the order on the next click
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        for (int column = 0; column < tableModel.getColumnCount(); column++) {
            sorter.setComparator(column, BookOverview::compareCells);
            sorter.setSortable(column, column <= 4); // not the buttons
        }
        bookOverview.setRowSorter(sorter);
    }

    /** Compares numbers by value and everything else as text, ignoring upper and lower case. */
    private static int compareCells(Object o1, Object o2) {
        if (o1 instanceof Integer && o2 instanceof Integer) {
            return Integer.compare((Integer) o1, (Integer) o2);
        }
        return o1.toString().toLowerCase().compareTo(o2.toString().toLowerCase());
    }

    private void getBooksFromDataBase() {
        Object [][] books = getBooks();
        for (Object[] book : books) {
            tableModel.addRow(book);
        }
    }

    public void addBook(Object[] book) {
        tableModel.addRow(book);
    }

    /** Shows the changed values of a book that is already in the table. */
    public void updateBook(Book book) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (tableModel.getValueAt(row, 0).equals(book.getID())) {
                tableModel.setValueAt(book.getAuthor(), row, 1);
                tableModel.setValueAt(book.getTitle(), row, 2);
                tableModel.setValueAt(BookUtil.getType(book.getType()), row, 3);
                tableModel.setValueAt(book.getRating(), row, 4);
                return;
            }
        }
    }

    public void removeBook(int bookRow) {
        DefaultTableModel model = (DefaultTableModel) bookOverview.getModel();
        // bookRow is the row as displayed; after sorting it differs from the row in the model
        model.removeRow(bookOverview.convertRowIndexToModel(bookRow));
        onBookRemoved.run();
    }

    public void setOnBookRemoved(Runnable onBookRemoved) {
        this.onBookRemoved = onBookRemoved;
    }

    /** Sets what happens when "Edit" is clicked; it receives the ID of the book. */
    public void setOnEditBook(IntConsumer onEditBook) {
        this.onEditBook = onEditBook;
    }

    private Object[][] getBooks() {
        ArrayList<Object[]> rows = new ArrayList<>();

        BookDAO bookstore = new BookDAO();
        Vector<Book> books = bookstore.loadAll();
        books.forEach(book -> {
                    Object[] row = {
                            book.getID(),
                            book.getAuthor(),
                            book.getTitle(),
                            BookUtil.getType(book.getType()),
                            book.getRating(),
                            book.getID(),
                            book.getID()};
                    rows.add(row);
                }
        );
        Object[][] data = new Object[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            data[i] = rows.get(i);
        }

        return data;
    }
}

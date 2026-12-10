package jobsheet.jobsheet14.src.experiments.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import jobsheet.jobsheet14.src.experiments.backend.Book;
import jobsheet.jobsheet14.src.experiments.backend.Category;

/** Book form. The category is chosen from a combo box, not typed as an id. */
public class FrmBook extends JFrame {

    private final JTextField txtIdBook = new JTextField();
    private final JComboBox<Category> cmbCategory = new JComboBox<>();
    private final JTextField txtTitle = new JTextField();
    private final JTextField txtPublisher = new JTextField();
    private final JTextField txtAuthor = new JTextField();
    private final JTextField txtSearch = new JTextField();
    private final JButton btnSave = new JButton("Save");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnNewAdd = new JButton("New");
    private final JButton btnSearch = new JButton("Search");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Category", "Title", "Publisher", "Author"}, 0);
    private final JTable tblBooks = new JTable(model);

    public FrmBook() {
        setTitle("Book Form");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        txtIdBook.setEnabled(false);
        tblBooks.setDefaultEditor(Object.class, null);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(FormRow.of("ID Book", txtIdBook));
        form.add(FormRow.of("Category", cmbCategory));
        form.add(FormRow.of("Title", txtTitle));
        form.add(FormRow.of("Publisher", txtPublisher));
        form.add(FormRow.of("Author", txtAuthor));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.add(txtSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);
        form.add(FormRow.of("Search", searchRow));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(btnSave);
        buttons.add(btnDelete);
        buttons.add(btnNewAdd);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tblBooks), BorderLayout.CENTER);

        btnSave.addActionListener(e -> save());
        btnDelete.addActionListener(e -> delete());
        btnNewAdd.addActionListener(e -> emptyForm());
        btnSearch.addActionListener(e -> search());
        tblBooks.getSelectionModel().addListSelectionListener(e -> selectRow());

        displayCmbCategory();
        emptyForm();
        showData();
    }

    private void displayCmbCategory() {
        DefaultComboBoxModel<Category> items = new DefaultComboBoxModel<>();
        for (Category category : new Category().getAll()) {
            items.addElement(category);
        }
        cmbCategory.setModel(items);
    }

    private void save() {
        String title = txtTitle.getText().trim();
        Category category = (Category) cmbCategory.getSelectedItem();
        if (title.isEmpty() || category == null) {
            JOptionPane.showMessageDialog(this,
                    "Category and title are required.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Book book = new Book(category, title,
                txtPublisher.getText().trim(), txtAuthor.getText().trim());
        if (!txtIdBook.getText().isBlank()) {
            book.setIdBook(Integer.parseInt(txtIdBook.getText()));
        }
        book.save();
        emptyForm();
        showData();
    }

    private void delete() {
        if (txtIdBook.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a row first.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete book " + txtTitle.getText() + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        Book book = new Book();
        book.setIdBook(Integer.parseInt(txtIdBook.getText()));
        if (!book.delete()) {
            JOptionPane.showMessageDialog(this,
                    "Delete failed, the book still has a loan record.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        emptyForm();
        showData();
    }

    private void search() {
        String keyword = txtSearch.getText().trim();
        fill(keyword.isEmpty() ? new Book().getAll() : new Book().search(keyword));
    }

    private void showData() {
        fill(new Book().getAll());
    }

    private void fill(List<Book> books) {
        model.setRowCount(0);
        for (Book book : books) {
            model.addRow(new Object[]{
                    book.getIdBook(), book.getCategory().getName(), book.getTitle(),
                    book.getPublisher(), book.getAuthor()
            });
        }
    }

    private void selectRow() {
        int row = tblBooks.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtIdBook.setText(String.valueOf(model.getValueAt(row, 0)));
        selectCategory(String.valueOf(model.getValueAt(row, 1)));
        txtTitle.setText(String.valueOf(model.getValueAt(row, 2)));
        txtPublisher.setText(String.valueOf(model.getValueAt(row, 3)));
        txtAuthor.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    private void selectCategory(String name) {
        for (int i = 0; i < cmbCategory.getItemCount(); i++) {
            if (cmbCategory.getItemAt(i).getName().equals(name)) {
                cmbCategory.setSelectedIndex(i);
                return;
            }
        }
    }

    private void emptyForm() {
        txtIdBook.setText("");
        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }
        txtTitle.setText("");
        txtPublisher.setText("");
        txtAuthor.setText("");
        tblBooks.clearSelection();
        txtTitle.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmBook frame = new FrmBook();
            frame.setMinimumSize(new Dimension(520, 380));
            frame.setVisible(true);
        });
    }
}

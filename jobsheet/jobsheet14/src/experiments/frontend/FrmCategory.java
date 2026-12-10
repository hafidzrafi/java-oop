package jobsheet.jobsheet14.src.experiments.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import jobsheet.jobsheet14.src.experiments.backend.Category;

/** Category form: the pattern the other three forms repeat. */
public class FrmCategory extends JFrame {

    private final JTextField txtIdCategory = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtDescription = new JTextField();
    private final JTextField txtSearch = new JTextField();
    private final JButton btnSave = new JButton("Save");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnNewAdd = new JButton("New");
    private final JButton btnSearch = new JButton("Search");
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"ID", "Name", "Description"}, 0);
    private final JTable tblCategory = new JTable(model);

    public FrmCategory() {
        setTitle("Category Form");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 480);
        setLocationRelativeTo(null);

        txtIdCategory.setEnabled(false);
        tblCategory.setDefaultEditor(Object.class, null);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(FormRow.of("ID Category", txtIdCategory));
        form.add(FormRow.of("Name", txtName));
        form.add(FormRow.of("Description", txtDescription));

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
        add(new JScrollPane(tblCategory), BorderLayout.CENTER);

        btnSave.addActionListener(e -> save());
        btnDelete.addActionListener(e -> delete());
        btnNewAdd.addActionListener(e -> emptyForm());
        btnSearch.addActionListener(e -> search());
        tblCategory.getSelectionModel().addListSelectionListener(e -> selectRow());

        emptyForm();
        showData();
    }

    private void save() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Category category = new Category(name, txtDescription.getText().trim());
        if (!txtIdCategory.getText().isBlank()) {
            category.setIdCategory(Integer.parseInt(txtIdCategory.getText()));
        }
        category.save();
        emptyForm();
        showData();
    }

    private void delete() {
        if (txtIdCategory.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a row first.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete category " + txtName.getText() + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        Category category = new Category();
        category.setIdCategory(Integer.parseInt(txtIdCategory.getText()));
        if (!category.delete()) {
            JOptionPane.showMessageDialog(this,
                    "Delete failed, the category is still used by a book.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        emptyForm();
        showData();
    }

    private void search() {
        String keyword = txtSearch.getText().trim();
        fill(keyword.isEmpty() ? new Category().getAll() : new Category().search(keyword));
    }

    private void showData() {
        fill(new Category().getAll());
    }

    private void fill(List<Category> categories) {
        model.setRowCount(0);
        for (Category category : categories) {
            model.addRow(new Object[]{
                    category.getIdCategory(), category.getName(), category.getDescription()
            });
        }
    }

    private void selectRow() {
        int row = tblCategory.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtIdCategory.setText(String.valueOf(model.getValueAt(row, 0)));
        txtName.setText(String.valueOf(model.getValueAt(row, 1)));
        txtDescription.setText(String.valueOf(model.getValueAt(row, 2)));
    }

    private void emptyForm() {
        txtIdCategory.setText("");
        txtName.setText("");
        txtDescription.setText("");
        tblCategory.clearSelection();
        txtName.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmCategory frame = new FrmCategory();
            frame.setMinimumSize(new Dimension(420, 360));
            frame.setVisible(true);
        });
    }
}

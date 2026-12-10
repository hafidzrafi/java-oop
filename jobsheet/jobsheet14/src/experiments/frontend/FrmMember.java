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

import jobsheet.jobsheet14.src.experiments.backend.Member;

/** Member form, same shape as FrmCategory with different columns. */
public class FrmMember extends JFrame {

    private final JTextField txtIdMember = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtSearch = new JTextField();
    private final JButton btnSave = new JButton("Save");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnNewAdd = new JButton("New");
    private final JButton btnSearch = new JButton("Search");
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"ID", "Name", "Address", "Phone"}, 0);
    private final JTable tblMember = new JTable(model);

    public FrmMember() {
        setTitle("Member Form");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(600, 480);
        setLocationRelativeTo(null);

        txtIdMember.setEnabled(false);
        tblMember.setDefaultEditor(Object.class, null);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(FormRow.of("ID Member", txtIdMember));
        form.add(FormRow.of("Name", txtName));
        form.add(FormRow.of("Address", txtAddress));
        form.add(FormRow.of("Phone", txtPhone));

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
        add(new JScrollPane(tblMember), BorderLayout.CENTER);

        btnSave.addActionListener(e -> save());
        btnDelete.addActionListener(e -> delete());
        btnNewAdd.addActionListener(e -> emptyForm());
        btnSearch.addActionListener(e -> search());
        tblMember.getSelectionModel().addListSelectionListener(e -> selectRow());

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
        Member member = new Member(name,
                txtAddress.getText().trim(), txtPhone.getText().trim());
        if (!txtIdMember.getText().isBlank()) {
            member.setIdMember(Integer.parseInt(txtIdMember.getText()));
        }
        member.save();
        emptyForm();
        showData();
    }

    private void delete() {
        if (txtIdMember.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Select a row first.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete member " + txtName.getText() + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        Member member = new Member();
        member.setIdMember(Integer.parseInt(txtIdMember.getText()));
        if (!member.delete()) {
            JOptionPane.showMessageDialog(this,
                    "Delete failed, the member still has a loan record.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        emptyForm();
        showData();
    }

    private void search() {
        String keyword = txtSearch.getText().trim();
        fill(keyword.isEmpty() ? new Member().getAll() : new Member().search(keyword));
    }

    private void showData() {
        fill(new Member().getAll());
    }

    private void fill(List<Member> members) {
        model.setRowCount(0);
        for (Member member : members) {
            model.addRow(new Object[]{
                    member.getIdMember(), member.getName(),
                    member.getAddress(), member.getPhone()
            });
        }
    }

    private void selectRow() {
        int row = tblMember.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtIdMember.setText(String.valueOf(model.getValueAt(row, 0)));
        txtName.setText(String.valueOf(model.getValueAt(row, 1)));
        txtAddress.setText(String.valueOf(model.getValueAt(row, 2)));
        txtPhone.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void emptyForm() {
        txtIdMember.setText("");
        txtName.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        tblMember.clearSelection();
        txtName.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmMember frame = new FrmMember();
            frame.setMinimumSize(new Dimension(440, 360));
            frame.setVisible(true);
        });
    }
}

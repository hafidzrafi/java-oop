package jobsheet.jobsheet14.src.assignments.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import jobsheet.jobsheet14.src.assignments.backend.Borrowing;
import jobsheet.jobsheet14.src.experiments.backend.Book;
import jobsheet.jobsheet14.src.experiments.backend.Member;
import jobsheet.jobsheet14.src.experiments.frontend.FormRow;

/**
 * Loan desk: type a member id or book id, press Search, and the name appears
 * next to it. Borrow records today's date, Return stamps the selected row.
 */
public class FrmLoan extends JFrame {

    private final JTextField txtMemberId = new JTextField();
    private final JButton btnSearchMember = new JButton("Search");
    private final JLabel lblMemberName = new JLabel("-");
    private final JTextField txtBookId = new JTextField();
    private final JButton btnSearchBook = new JButton("Search");
    private final JLabel lblBookTitle = new JLabel("-");
    private final JButton btnBorrow = new JButton("Borrow");
    private final JButton btnReturn = new JButton("Return");
    private final JButton btnNewAdd = new JButton("New");
    private final JButton btnRefresh = new JButton("Refresh");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Member", "Book", "Borrow Date", "Return Date"}, 0);
    private final JTable tblLoan = new JTable(model);

    private Member member;
    private Book book;

    public FrmLoan() {
        setTitle("Loan Form");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 500);
        setLocationRelativeTo(null);

        tblLoan.setDefaultEditor(Object.class, null);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(FormRow.of("ID Member", withButton(txtMemberId, btnSearchMember, lblMemberName)));
        form.add(FormRow.of("ID Book", withButton(txtBookId, btnSearchBook, lblBookTitle)));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(btnBorrow);
        buttons.add(btnReturn);
        buttons.add(btnNewAdd);
        buttons.add(btnRefresh);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tblLoan), BorderLayout.CENTER);

        btnSearchMember.addActionListener(e -> findMember());
        btnSearchBook.addActionListener(e -> findBook());
        btnBorrow.addActionListener(e -> borrow());
        btnReturn.addActionListener(e -> returnBook());
        btnNewAdd.addActionListener(e -> emptyForm());
        btnRefresh.addActionListener(e -> showData());
        tblLoan.getSelectionModel().addListSelectionListener(e -> selectRow());

        emptyForm();
        showData();
    }

    private static JPanel withButton(JTextField field, JButton button, JLabel result) {
        field.setPreferredSize(new Dimension(80, field.getPreferredSize().height));
        result.setPreferredSize(new Dimension(220, result.getPreferredSize().height));

        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.add(field, BorderLayout.WEST);
        search.add(button, BorderLayout.CENTER);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.add(search, BorderLayout.WEST);
        row.add(result, BorderLayout.CENTER);
        return row;
    }

    private void findMember() {
        Integer id = parseId(txtMemberId);
        member = id == null ? null : new Member().getById(id);
        lblMemberName.setText(member == null ? "Not found" : member.getName());
    }

    private void findBook() {
        Integer id = parseId(txtBookId);
        book = id == null ? null : new Book().getById(id);
        lblBookTitle.setText(book == null ? "Not found" : book.getTitle());
    }

    private Integer parseId(JTextField field) {
        try {
            return Integer.valueOf(field.getText().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void borrow() {
        if (member == null || book == null) {
            JOptionPane.showMessageDialog(this,
                    "Search a valid member and book first.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Borrowing loan = new Borrowing(member, book, java.time.LocalDate.now().toString(), null);
        loan.save();
        emptyForm();
        showData();
    }

    private void returnBook() {
        int row = tblLoan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a loan row first.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String returnDate = String.valueOf(model.getValueAt(row, 4));
        if (!"null".equals(returnDate) && !returnDate.isBlank()) {
            JOptionPane.showMessageDialog(this, "That loan is already returned.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Borrowing loan = new Borrowing();
        loan.setIdLoan(Integer.parseInt(String.valueOf(model.getValueAt(row, 0))));
        loan.returnBook();
        emptyForm();
        showData();
    }

    private void showData() {
        fill(new Borrowing().getAll());
    }

    private void fill(List<Borrowing> loans) {
        model.setRowCount(0);
        for (Borrowing loan : loans) {
            model.addRow(new Object[]{
                    loan.getIdLoan(), loan.getMember().getName(), loan.getBook().getTitle(),
                    loan.getBorrowDate(), loan.getReturnDate()
            });
        }
    }

    /**
     * The table shows names, not ids, so selecting a row only fills the two
     * labels. Borrowing still requires searching the ids explicitly.
     */
    private void selectRow() {
        int row = tblLoan.getSelectedRow();
        if (row < 0) {
            return;
        }
        lblMemberName.setText(String.valueOf(model.getValueAt(row, 1)));
        lblBookTitle.setText(String.valueOf(model.getValueAt(row, 2)));
    }

    private void emptyForm() {
        member = null;
        book = null;
        txtMemberId.setText("");
        txtBookId.setText("");
        lblMemberName.setText("-");
        lblBookTitle.setText("-");
        tblLoan.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmLoan frame = new FrmLoan();
            frame.setMinimumSize(new Dimension(560, 400));
            frame.setVisible(true);
        });
    }
}

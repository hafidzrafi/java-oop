
import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CobaAntarmuka {

    static JFrame frame;
    static JTextField txtNIM;
    static JTextField txtNama;
    static JButton btnCreate;
    static JButton btnUpdate;
    static JButton btnDelete;
    static JTable tabel;
    static DefaultTableModel model;

    static int selectedRow = -1;

    public static void main(String[] args) {

        frame = new JFrame();

        frame.setSize(400, 300);
        frame.setTitle("Aplikasi Database Java");
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setLayout(null);

        // Label NIM
        JLabel lblNIM = new JLabel("NIM");
        lblNIM.setBounds(30, 30, 100, 25);
        frame.add(lblNIM);

        // Label Nama
        JLabel lblNama = new JLabel("Nama");
        lblNama.setBounds(30, 65, 100, 25);
        frame.add(lblNama);

        // Input NIM
        txtNIM = new JTextField();
        txtNIM.setBounds(140, 30, 210, 25);
        frame.add(txtNIM);

        // Input Nama
        txtNama = new JTextField();
        txtNama.setBounds(140, 65, 210, 25);
        frame.add(txtNama);

        // Tombol
        btnCreate = new JButton("Create");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");

        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        btnCreate.setBounds(30, 120, 100, 30);
        btnUpdate.setBounds(140, 120, 100, 30);
        btnDelete.setBounds(250, 120, 100, 30);

        frame.add(btnCreate);
        frame.add(btnUpdate);
        frame.add(btnDelete);

        // Membuat Model Tabel
        String[] kolom = {"NIM", "Nama"};

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Membuat JTable
        tabel = new JTable(model);

        // Menambahkan ScrollPane
        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBounds(30, 170, 210, 75);
        frame.add(scrollPane);

        // Tombol Edit dan View
        JButton btnEdit = new JButton("Edit");
        JButton btnView = new JButton("View");

        btnEdit.setBounds(250, 170, 100, 30);
        btnView.setBounds(250, 210, 100, 30);

        frame.add(btnEdit);
        frame.add(btnView);

        // EVENT CREATE
        btnCreate.addActionListener(e -> {

            String nim = txtNIM.getText().trim();
            String nama = txtNama.getText().trim();

            if (nim.isEmpty() || nama.isEmpty()) {
                JOptionPane.showMessageDialog(
                    frame, "NIM dan Nama harus diisi!"
                );
                return;
            }

            try {
                Integer.parseInt(nim);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame, "NIM harus berupa angka!"
                );
                return;
            }

            model.addRow(new Object[]{nim, nama});

            resetForm();

        });

        // EVENT VIEW
        btnView.addActionListener(e -> {

            int row = tabel.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                    frame, "Pilih data terlebih dahulu!"
                );
                return;
            }

            String nim = model.getValueAt(row, 0).toString();
            String nama = model.getValueAt(row, 1).toString();

            JOptionPane.showMessageDialog(
                frame,
                "NIM : " + nim + "\nNama : " + nama,
                "Detail Data",
                JOptionPane.INFORMATION_MESSAGE
            );

        });

        // EVENT EDIT
        btnEdit.addActionListener(e -> {

            btnCreate.setEnabled(false);
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);

            int row = tabel.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                    frame, "Pilih data yang ingin diedit!"
                );
                return;
            }

            selectedRow = row;

            txtNIM.setText(
                model.getValueAt(row, 0).toString()
            );

            txtNama.setText(
                model.getValueAt(row, 1).toString()
            );
            

        });

        // EVENT UPDATE
        btnUpdate.addActionListener(e -> {

            String nim = txtNIM.getText().trim();
            String nama = txtNama.getText().trim();

            if (nim.isEmpty() || nama.isEmpty()) {
                JOptionPane.showMessageDialog(
                    frame, "NIM dan Nama harus diisi!"
                );
                return;
            }

            try {
                Integer.parseInt(nim);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame, "NIM harus berupa angka!"
                );
                return;
            }

            if (selectedRow != -1) {

                model.setValueAt(nim, selectedRow, 0);
                model.setValueAt(nama, selectedRow, 1);

                resetForm();

            }

        });

        // EVENT DELETE
        btnDelete.addActionListener(e -> {

            if (selectedRow != -1) {

                int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Yakin ingin menghapus data ini?",
                    "Konfirmasi Delete",
                    JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {

                    model.removeRow(selectedRow);

                    resetForm();

                }

            }

        });

        frame.setVisible(true);
    }

    // METHOD RESET FORM
    public static void resetForm() {

        txtNIM.setText("");
        txtNama.setText("");

        selectedRow = -1;

        btnCreate.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

    }
}

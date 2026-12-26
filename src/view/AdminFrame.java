package view;

import config.KoneksiDB;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.Layanan;

public class AdminFrame extends JFrame {

    private DefaultTableModel modelLayanan = new DefaultTableModel(
        new String[]{"ID", "Nama Layanan", "Deskripsi", "Harga", "Satuan"}, 0
    );

    private DefaultTableModel modelLaporan = new DefaultTableModel(
        new String[]{"No. Nota", "Pelanggan", "Tanggal Masuk", "Status", "Total Bayar"}, 0
    );

    private JTable tblLayanan = new JTable(modelLayanan);

    private JLabel lblTotalPendapatan = new JLabel(
        "Total Pendapatan (Cucian Selesai): Rp 0"
    );

    private JTextField txtNama = new JTextField();
    private JTextField txtDesk = new JTextField();
    private JTextField txtHarga = new JTextField();

    private JComboBox<String> cbSatuan = new JComboBox<>(
        new String[]{"kg", "pcs"}
    );

    public AdminFrame(Admin admin) {

        setTitle("Dashboard Admin - " + admin.getNama());
        setSize(860, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        topBar.add(new JLabel(admin.getInfoAkses()), BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        JPanel pnlLayanan = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        form.add(new JLabel("Nama Layanan:"));
        form.add(txtNama);

        form.add(new JLabel("Deskripsi:"));
        form.add(txtDesk);

        form.add(new JLabel("Harga (Rp):"));
        form.add(txtHarga);

        form.add(new JLabel("Satuan:"));
        form.add(cbSatuan);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        pnlBtn.add(btnTambah);
        pnlBtn.add(btnUbah);
        pnlBtn.add(btnHapus);
        pnlBtn.add(btnReset);

        form.add(new JLabel("Aksi:"));
        form.add(pnlBtn);

        pnlLayanan.add(form, BorderLayout.NORTH);
        pnlLayanan.add(new JScrollPane(tblLayanan), BorderLayout.CENTER);

        JPanel pnlLaporan = new JPanel(new BorderLayout(10, 10));

        lblTotalPendapatan.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        lblTotalPendapatan.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 5, 15)
        );

        pnlLaporan.add(lblTotalPendapatan, BorderLayout.NORTH);

        pnlLaporan.add(
            new JScrollPane(new JTable(modelLaporan)),
            BorderLayout.CENTER
        );

        tabs.addTab("Kelola Layanan (CRUD)", pnlLayanan);
        tabs.addTab("Laporan Transaksi", pnlLaporan);

        add(tabs, BorderLayout.CENTER);

        tblLayanan.getSelectionModel().addListSelectionListener(e -> {

            int row = tblLayanan.getSelectedRow();

            if (row >= 0) {
                txtNama.setText(modelLayanan.getValueAt(row, 1).toString());
                txtDesk.setText(modelLayanan.getValueAt(row, 2).toString());
                txtHarga.setText(modelLayanan.getValueAt(row, 3).toString());
                cbSatuan.setSelectedItem(
                    modelLayanan.getValueAt(row, 4).toString()
                );
            }
        });

        btnTambah.addActionListener(e -> {

            try {
                Layanan l = new Layanan(
                    txtNama.getText(),
                    txtDesk.getText(),
                    Double.parseDouble(txtHarga.getText()),
                    cbSatuan.getSelectedItem().toString()
                );

                if (l.tambah()) {
                    JOptionPane.showMessageDialog(
                        this, "Layanan berhasil ditambahkan!"
                    );

                    muatData();
                    resetForm();
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Input tidak valid: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        btnUbah.addActionListener(e -> {

            int row = tblLayanan.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(
                    this, "Pilih layanan pada tabel terlebih dahulu!"
                );
                return;
            }

            try {
                int id = Integer.parseInt(
                    modelLayanan.getValueAt(row, 0).toString()
                );

                Layanan l = new Layanan(
                    txtNama.getText(),
                    txtDesk.getText(),
                    Double.parseDouble(txtHarga.getText()),
                    cbSatuan.getSelectedItem().toString()
                );

                if (l.ubah(id)) {
                    JOptionPane.showMessageDialog(
                        this, "Data layanan berhasil diubah!"
                    );

                    muatData();
                    resetForm();
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Input tidak valid: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        btnHapus.addActionListener(e -> {

            int row = tblLayanan.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(
                    this, "Pilih layanan yang ingin dihapus!"
                );
                return;
            }

            int id = Integer.parseInt(
                modelLayanan.getValueAt(row, 0).toString()
            );

            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus layanan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi == JOptionPane.YES_OPTION
                    && new Layanan().hapus(id)) {

                JOptionPane.showMessageDialog(
                    this, "Layanan berhasil dihapus."
                );

                muatData();
                resetForm();
            }
        });

        btnReset.addActionListener(e -> resetForm());

        muatData();
    }

    private void muatData() {

        modelLayanan.setRowCount(0);
        modelLaporan.setRowCount(0);

        NumberFormat nf = NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

        try (Statement st = KoneksiDB.getConnection().createStatement()) {

            ResultSet rs = st.executeQuery(
                "SELECT * FROM layanan ORDER BY id_layanan DESC"
            );

            while (rs.next()) {
                modelLayanan.addRow(new Object[]{
                    rs.getInt("id_layanan"),
                    rs.getString("nama_layanan"),
                    rs.getString("deskripsi"),
                    rs.getDouble("harga"),
                    rs.getString("satuan")
                });
            }

            String sqlLap =
                "SELECT n.nomor_nota, u.nama, t.tanggal_masuk, " +
                "t.status_cucian, t.total_harga " +
                "FROM transaksi t JOIN user u ON t.id_user = u.id_user " +
                "LEFT JOIN nota n ON t.id_transaksi = n.id_transaksi " +
                "ORDER BY t.tanggal_masuk DESC";

            ResultSet rsLap = st.executeQuery(sqlLap);

            double totalSelesai = 0;

            while (rsLap.next()) {

                double total = rsLap.getDouble("total_harga");

                if ("Selesai".equals(rsLap.getString("status_cucian"))) {
                    totalSelesai += total;
                }

                modelLaporan.addRow(new Object[]{
                    rsLap.getString("nomor_nota"),
                    rsLap.getString("nama"),
                    rsLap.getString("tanggal_masuk"),
                    rsLap.getString("status_cucian"),
                    nf.format(total)
                });
            }

            lblTotalPendapatan.setText(
                "Total Pendapatan (Cucian Selesai): " +
                nf.format(totalSelesai)
            );

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void resetForm() {
        txtNama.setText("");
        txtDesk.setText("");
        txtHarga.setText("");
        tblLayanan.clearSelection();
    }
}

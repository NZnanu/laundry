package view;

import config.KoneksiDB;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kasir;
import model.Nota;
import model.Transaksi;

public class KasirFrame extends JFrame {
    private Kasir kasir;
    private DefaultTableModel modelTrx = new DefaultTableModel(new String[]{"ID", "No. Nota", "Pelanggan", "Total", "Status"}, 0);
    private JTable tblTrx = new JTable(modelTrx);

    private JComboBox<String> cbPelanggan = new JComboBox<>();
    private JComboBox<String> cbLayanan = new JComboBox<>();
    private JTextField txtBerat = new JTextField();

    public KasirFrame(Kasir kasir) {
        this.kasir = kasir;
        setTitle("Dashboard Kasir - " + kasir.getNama());
        setSize(860, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        topBar.add(new JLabel(kasir.getInfoAkses()), BorderLayout.WEST);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel pnlKiri = new JPanel(new BorderLayout());
        pnlKiri.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 8));
        form.setBorder(BorderFactory.createTitledBorder("Input Transaksi Baru"));
        form.add(new JLabel("Pelanggan:"));
        form.add(cbPelanggan);
        form.add(new JLabel("Layanan:"));
        form.add(cbLayanan);
        form.add(new JLabel("Berat / Jumlah:"));
        form.add(txtBerat);

        JButton btnSimpan = new JButton("Simpan Transaksi");
        form.add(new JLabel(""));
        form.add(btnSimpan);
        pnlKiri.add(form, BorderLayout.NORTH);
        add(pnlKiri, BorderLayout.WEST);

        JPanel pnlKanan = new JPanel(new BorderLayout(5, 5));
        pnlKanan.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 15));
        pnlKanan.add(new JScrollPane(tblTrx), BorderLayout.CENTER);

        JPanel pnlAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Diterima", "Dicuci", "Selesai"});
        JButton btnUpdate = new JButton("Update Status");
        JButton btnNota = new JButton("Cetak Nota");

        pnlAksi.add(new JLabel("Status Baru:"));
        pnlAksi.add(cbStatus);
        pnlAksi.add(btnUpdate);
        pnlAksi.add(btnNota);
        pnlKanan.add(pnlAksi, BorderLayout.SOUTH);
        add(pnlKanan, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> {
            try {
                int idPel = Integer.parseInt(cbPelanggan.getSelectedItem().toString().split(" - ")[0]);
                String[] lay = cbLayanan.getSelectedItem().toString().split(" - ");
                int idLay = Integer.parseInt(lay[0]);
                double harga = Double.parseDouble(lay[2]);
                double berat = Double.parseDouble(txtBerat.getText());

                if (Transaksi.buatTransaksi(idPel, kasir.getIdUser(), idLay, harga, berat)) {
                    JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!");
                    txtBerat.setText("");
                    muatData();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Pastikan berat diisi angka dengan benar!");
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = tblTrx.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris transaksi pada tabel terlebih dahulu!");
                return;
            }
            int idTrx = Integer.parseInt(modelTrx.getValueAt(row, 0).toString());
            String statusBaru = cbStatus.getSelectedItem().toString();
            if (Transaksi.updateStatus(idTrx, kasir.getIdUser(), statusBaru, "Diperbarui oleh kasir")) {
                JOptionPane.showMessageDialog(this, "Status cucian berhasil diperbarui!");
                muatData();
            }
        });

        btnNota.addActionListener(e -> {
            int row = tblTrx.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih transaksi untuk mencetak nota!");
                return;
            }
            int idTrx = Integer.parseInt(modelTrx.getValueAt(row, 0).toString());
            JTextArea area = new JTextArea(Nota.getTeksNota(idTrx));
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Cetak Nota Transaksi", JOptionPane.PLAIN_MESSAGE);
        });

        muatDropdown();
        muatData();
    }

    private void muatDropdown() {
        try (Statement st = KoneksiDB.getConnection().createStatement()) {
            ResultSet rsP = st.executeQuery("SELECT id_user, nama FROM user WHERE role = 'pelanggan'");
            while (rsP.next()) {
                cbPelanggan.addItem(rsP.getInt("id_user") + " - " + rsP.getString("nama"));
            }
            ResultSet rsL = st.executeQuery("SELECT id_layanan, nama_layanan, harga FROM layanan");
            while (rsL.next()) {
                cbLayanan.addItem(rsL.getInt("id_layanan") + " - " + rsL.getString("nama_layanan") + " - " + rsL.getDouble("harga"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void muatData() {
        modelTrx.setRowCount(0);
        String sql = "SELECT t.id_transaksi, n.nomor_nota, u.nama, t.total_harga, t.status_cucian " +
                     "FROM transaksi t JOIN user u ON t.id_user = u.id_user " +
                     "LEFT JOIN nota n ON t.id_transaksi = n.id_transaksi ORDER BY t.tanggal_masuk DESC";
        try (Statement st = KoneksiDB.getConnection().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                modelTrx.addRow(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getString("nomor_nota"),
                    rs.getString("nama"),
                    Nota.formatRupiah(rs.getDouble("total_harga")),
                    rs.getString("status_cucian")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
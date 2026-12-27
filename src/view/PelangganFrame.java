package view;

import config.KoneksiDB;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Nota;
import model.Pelanggan;
import model.Transaksi;

public class PelangganFrame extends JFrame {
    private Pelanggan pelanggan;
    private DefaultTableModel modelRiwayat = new DefaultTableModel(new String[]{"ID", "No. Nota", "Tanggal Masuk", "Total Bayar", "Status"}, 0);
    private JTable tblRiwayat = new JTable(modelRiwayat);

    private JComboBox<String> cbLayanan = new JComboBox<>();
    private JTextField txtBerat = new JTextField();

    public PelangganFrame(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
        setTitle("Dashboard Pelanggan - " + pelanggan.getNama());
        setSize(840, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        topBar.add(new JLabel(pelanggan.getInfoAkses()), BorderLayout.WEST);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel pnlKiri = new JPanel(new BorderLayout());
        pnlKiri.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 8));
        form.setBorder(BorderFactory.createTitledBorder("Pesan Laundry Mandiri"));
        form.add(new JLabel("Pilih Layanan:"));
        form.add(cbLayanan);
        form.add(new JLabel("Perkiraan Berat / Jml:"));
        form.add(txtBerat);

        JButton btnPesan = new JButton("Kirim Pesanan");
        form.add(new JLabel(""));
        form.add(btnPesan);
        pnlKiri.add(form, BorderLayout.NORTH);
        add(pnlKiri, BorderLayout.WEST);

        JPanel pnlKanan = new JPanel(new BorderLayout(5, 5));
        pnlKanan.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 15));
        pnlKanan.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JPanel pnlBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRiwayatStatus = new JButton("Lihat Log Status");
        JButton btnNota = new JButton("Unduh / Lihat Nota");
        pnlBawah.add(btnRiwayatStatus);
        pnlBawah.add(btnNota);
        pnlKanan.add(pnlBawah, BorderLayout.SOUTH);
        add(pnlKanan, BorderLayout.CENTER);

        btnPesan.addActionListener(e -> {
            try {
                String[] lay = cbLayanan.getSelectedItem().toString().split(" - ");
                int idLay = Integer.parseInt(lay[0]);
                double harga = Double.parseDouble(lay[2]);
                double berat = Double.parseDouble(txtBerat.getText());

                if (Transaksi.buatTransaksi(pelanggan.getIdUser(), pelanggan.getIdUser(), idLay, harga, berat)) {
                    JOptionPane.showMessageDialog(this, "Pesanan laundry berhasil dikirim!");
                    txtBerat.setText("");
                    muatRiwayat();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal mengirim pesanan!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Masukkan berat/jumlah dengan angka valid!");
            }
        });

        btnRiwayatStatus.addActionListener(e -> {
            int row = tblRiwayat.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris transaksi terlebih dahulu!");
                return;
            }
            int idTrx = Integer.parseInt(modelRiwayat.getValueAt(row, 0).toString());
            tampilkanLogStatus(idTrx);
        });

        btnNota.addActionListener(e -> {
            int row = tblRiwayat.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih baris transaksi untuk melihat nota!");
                return;
            }
            int idTrx = Integer.parseInt(modelRiwayat.getValueAt(row, 0).toString());
            JTextArea area = new JTextArea(Nota.getTeksNota(idTrx));
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Bukti Nota Pelanggan", JOptionPane.PLAIN_MESSAGE);
        });

        muatLayanan();
        muatRiwayat();
    }

    private void muatLayanan() {
        try (Statement st = KoneksiDB.getConnection().createStatement()) {
            ResultSet rs = st.executeQuery("SELECT id_layanan, nama_layanan, harga FROM layanan");
            while (rs.next()) {
                cbLayanan.addItem(rs.getInt("id_layanan") + " - " + rs.getString("nama_layanan") + " - " + rs.getDouble("harga"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        String sql = "SELECT t.id_transaksi, n.nomor_nota, t.tanggal_masuk, t.total_harga, t.status_cucian " +
                     "FROM transaksi t LEFT JOIN nota n ON t.id_transaksi = n.id_transaksi " +
                     "WHERE t.id_user = ? ORDER BY t.tanggal_masuk DESC";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, pelanggan.getIdUser());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelRiwayat.addRow(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getString("nomor_nota"),
                    rs.getString("tanggal_masuk"),
                    Nota.formatRupiah(rs.getDouble("total_harga")),
                    rs.getString("status_cucian")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void tampilkanLogStatus(int idTransaksi) {
        StringBuilder sb = new StringBuilder("Riwayat Perubahan Status Cucian:\n\n");
        String sql = "SELECT rs.status, rs.keterangan, rs.tanggal_update, u.nama " +
                     "FROM riwayat_status rs JOIN user u ON rs.id_user = u.id_user " +
                     "WHERE rs.id_transaksi = ? ORDER BY rs.tanggal_update ASC";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sb.append("• [").append(rs.getString("tanggal_update")).append("] ")
                  .append(rs.getString("status")).append(" - ")
                  .append(rs.getString("keterangan"))
                  .append(" (Petugas: ").append(rs.getString("nama")).append(")\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Log Status Cucian", JOptionPane.INFORMATION_MESSAGE);
    }
}
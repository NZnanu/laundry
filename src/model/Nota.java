package model;

import config.KoneksiDB;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Nota {
    public static final String PREFIX = "INV";

    public static String formatRupiah(double angka) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return nf.format(angka);
    }

    public static String generateNomor(int idTransaksi) {
        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("%s-%s-%04d", PREFIX, tgl, idTransaksi);
    }

    public static String getTeksNota(int idTransaksi) {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT n.nomor_nota, t.*, u.nama, u.no_hp, l.nama_layanan, l.satuan, dt.subtotal " +
                     "FROM nota n " +
                     "JOIN transaksi t ON n.id_transaksi = t.id_transaksi " +
                     "JOIN user u ON t.id_user = u.id_user " +
                     "JOIN detail_transaksi dt ON t.id_transaksi = dt.id_transaksi " +
                     "JOIN layanan l ON dt.id_layanan = l.id_layanan " +
                     "WHERE t.id_transaksi = ?";

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                sb.append("========================================\n");
                sb.append("            LAUNDRY BERKAH              \n");
                sb.append("========================================\n");
                sb.append("No. Nota   : ").append(rs.getString("nomor_nota")).append("\n");
                sb.append("Pelanggan  : ").append(rs.getString("nama")).append(" (").append(rs.getString("no_hp")).append(")\n");
                sb.append("Tgl Masuk  : ").append(rs.getString("tanggal_masuk")).append("\n");
                sb.append("Status     : ").append(rs.getString("status_cucian")).append("\n");
                sb.append("----------------------------------------\n");
                sb.append("Layanan    : ").append(rs.getString("nama_layanan")).append("\n");
                sb.append("Berat/Jml  : ").append(rs.getDouble("berat")).append(" ").append(rs.getString("satuan")).append("\n");
                sb.append("Total Bayar: ").append(formatRupiah(rs.getDouble("total_harga"))).append("\n");
                sb.append("========================================\n");
                sb.append("  Terima kasih telah menggunakan jasa   \n");
                sb.append("            Laundry Berkah              \n");
                sb.append("========================================\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
}
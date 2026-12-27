package model;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Transaksi {

    public static boolean buatTransaksi(int idPelanggan, int idPetugas, int idLayanan, double harga, double berat) {
        if (berat <= 0) return false;

        Connection conn = KoneksiDB.getConnection();
        try {
            conn.setAutoCommit(false);
            double total = harga * berat;

            String sqlTrx = "INSERT INTO transaksi (id_user, berat, status_cucian, total_harga) VALUES (?, ?, 'Diterima', ?)";
            PreparedStatement psTrx = conn.prepareStatement(sqlTrx, Statement.RETURN_GENERATED_KEYS);
            psTrx.setInt(1, idPelanggan);
            psTrx.setDouble(2, berat);
            psTrx.setDouble(3, total);
            psTrx.executeUpdate();

            ResultSet rsKey = psTrx.getGeneratedKeys();
            rsKey.next();
            int idTrx = rsKey.getInt(1);

            String sqlDet = "INSERT INTO detail_transaksi (id_transaksi, id_layanan, harga, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement psDet = conn.prepareStatement(sqlDet);
            psDet.setInt(1, idTrx);
            psDet.setInt(2, idLayanan);
            psDet.setDouble(3, harga);
            psDet.setDouble(4, total);
            psDet.executeUpdate();

            String sqlNota = "INSERT INTO nota (id_transaksi, nomor_nota) VALUES (?, ?)";
            PreparedStatement psNota = conn.prepareStatement(sqlNota);
            psNota.setInt(1, idTrx);
            psNota.setString(2, Nota.generateNomor(idTrx));
            psNota.executeUpdate();

            String sqlRiw = "INSERT INTO riwayat_status (id_transaksi, id_user, status, keterangan) VALUES (?, ?, 'Diterima', 'Pesanan masuk')";
            PreparedStatement psRiw = conn.prepareStatement(sqlRiw);
            psRiw.setInt(1, idTrx);
            psRiw.setInt(2, idPetugas);
            psRiw.executeUpdate();

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean updateStatus(int idTransaksi, int idKasir, String statusBaru, String keterangan) {
        Connection conn = KoneksiDB.getConnection();
        try {
            String sql = statusBaru.equals("Selesai")
                ? "UPDATE transaksi SET status_cucian = ?, tanggal_selesai = NOW() WHERE id_transaksi = ?"
                : "UPDATE transaksi SET status_cucian = ? WHERE id_transaksi = ?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, statusBaru);
            ps.setInt(2, idTransaksi);
            ps.executeUpdate();

            String sqlRiw = "INSERT INTO riwayat_status (id_transaksi, id_user, status, keterangan) VALUES (?, ?, ?, ?)";
            PreparedStatement psRiw = conn.prepareStatement(sqlRiw);
            psRiw.setInt(1, idTransaksi);
            psRiw.setInt(2, idKasir);
            psRiw.setString(3, statusBaru);
            psRiw.setString(4, keterangan);
            return psRiw.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}
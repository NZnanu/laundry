package model;

import config.KoneksiDB;
import java.sql.*;

public class Pelanggan extends User {
    public Pelanggan(int idUser, String nama, String email) {
        super(idUser, nama, email, "pelanggan");
    }

    @Override
    public String getInfoAkses() {
        return "Hak Akses Pelanggan (" + getNama() + "): Pesan laundry, cek status cucian, & cetak nota.";
    }

    public static boolean registrasi(String nama, String email, String password, String noHp, String alamat) {
        String sql = "INSERT INTO user (nama, email, password, no_hp, alamat, role) VALUES (?, ?, ?, ?, ?, 'pelanggan')";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, noHp);
            ps.setString(5, alamat);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}

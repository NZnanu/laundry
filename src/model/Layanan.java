package model;

import config.KoneksiDB;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Layanan implements KelolaData {

    private String namaLayanan;
    private String deskripsi;
    private double harga;
    private String satuan;

    public Layanan() {}

    public Layanan(String namaLayanan, String deskripsi, double harga, String satuan) {
        this.namaLayanan = namaLayanan;
        this.deskripsi = deskripsi;
        this.setHarga(harga);
        this.satuan = satuan;
    }

    public void setHarga(double harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga layanan harus lebih dari Rp 0!");
        }
        this.harga = harga;
    }

    public double getHarga() {
        return harga;
    }

    @Override
    public boolean tambah() {
        String sql = "INSERT INTO layanan (nama_layanan, deskripsi, harga, satuan) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, namaLayanan);
            ps.setString(2, deskripsi);
            ps.setDouble(3, getHarga());
            ps.setString(4, satuan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean ubah(int id) {
        String sql = "UPDATE layanan SET nama_layanan = ?, deskripsi = ?, harga = ?, satuan = ? WHERE id_layanan = ?";

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, namaLayanan);
            ps.setString(2, deskripsi);
            ps.setDouble(3, getHarga());
            ps.setString(4, satuan);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean hapus(int id) {
        String sql = "DELETE FROM layanan WHERE id_layanan = ?";

        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}

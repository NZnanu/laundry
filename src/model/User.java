package model;

import config.KoneksiDB;
import java.sql.*;

public abstract class User {
    protected int idUser;
    protected String nama;
    protected String email;
    protected String role;

    public User(int idUser, String nama, String email, String role) {
        this.idUser = idUser;
        this.setNama(nama);
        this.email = email;
        this.role = role;
    }

    public void setNama(String nama) { this.nama = nama.trim(); }
    public int getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public String getRole() { return role; }

    public abstract String getInfoAkses();

    public static User login(String email, String password) {
        String sql = "SELECT * FROM user WHERE email = ? AND password = ?";
        try (PreparedStatement ps = KoneksiDB.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id_user");
                String nama = rs.getString("nama");
                String role = rs.getString("role");
                switch (role) {
                    case "admin": return new Admin(id, nama, email);
                    case "kasir": return new Kasir(id, nama, email);
                    default: return new Pelanggan(id, nama, email);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

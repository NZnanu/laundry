package model;

public class Admin extends User {
    public Admin(int idUser, String nama, String email) {
        super(idUser, nama, email, "admin");
    }

    @Override
    public String getInfoAkses() {
        return "Hak Akses Admin (" + getNama() + "): Kelola data layanan (CRUD) & lihat laporan pendapatan.";
    }
}

package model;

public class Kasir extends User {
    public Kasir(int idUser, String nama, String email) {
        super(idUser, nama, email, "kasir");
    }

    @Override
    public String getInfoAkses() {
        return "Hak Akses Kasir (" + getNama() + "): Input transaksi outlet, ubah status cucian, & cetak nota.";
    }
}

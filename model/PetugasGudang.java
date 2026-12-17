package model;

public class PetugasGudang extends User {
    public PetugasGudang() {
        super();
    }

    public PetugasGudang(int idUser, String nama, String username, String password) {
        super(idUser, nama, username, password);
    }

    @Override
    public String getRole() {
        return "PETUGAS";
    }

    @Override
    public String[] getHakAkses() {
        return new String[]{
            "LIHAT_BARANG",
            "TRANSAKSI_MASUK",
            "TRANSAKSI_KELUAR"
        };
    }
}

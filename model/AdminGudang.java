package model;

public class AdminGudang extends User {
    public AdminGudang() {
        super();
    }

    public AdminGudang(int idUser, String nama, String username, String password) {
        super(idUser, nama, username, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String[] getHakAkses() {
        return new String[]{
            "KELOLA_BARANG",
            "LIHAT_BARANG",
            "KELOLA_SUPPLIER",
            "TRANSAKSI_MASUK",
            "TRANSAKSI_KELUAR",
            "LIHAT_STATISTIK"
        };
    }

    public String lihatStatistik(int totalBarang, int totalSupplier, int stokMenipis) {
        return "Total Barang: " + totalBarang + " | Total Supplier: " + totalSupplier + " | Stok Menipis: " + stokMenipis;
    }

    public String lihatStatistik(int totalBarang, int totalSupplier, int stokMenipis, int stokKosong) {
        return "Total Barang: " + totalBarang
                + " | Total Supplier: " + totalSupplier
                + " | Stok Menipis: " + stokMenipis
                + " | Stok Kosong: " + stokKosong;
    }
}

package model;

public class Barang {
    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private String satuan;
    private int stok;
    private int stokMinimum;
    private Supplier supplier;

    public Barang() {}

    public Barang(int idBarang, String kodeBarang, String namaBarang, String satuan, int stok, int stokMinimum) {
        this(idBarang, kodeBarang, namaBarang, satuan, stok, stokMinimum, null);
    }

    public Barang(int idBarang, String kodeBarang, String namaBarang, String satuan, int stok, int stokMinimum, Supplier supplier) {
        this.idBarang = idBarang;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.satuan = satuan;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.supplier = supplier;
    }

    public void tambahStok(int jumlah) {
        if (jumlah > 0) {
            this.stok += jumlah;
        }
    }

    public boolean kurangiStok(int jumlah) {
        if (jumlah > 0 && this.stok >= jumlah) {
            this.stok -= jumlah;
            return true;
        }
        return false;
    }

    public boolean isStokKosong() {
        return this.stok <= 0;
    }

    public boolean isStokMenipis() {
        return this.stok > 0 && this.stok <= this.stokMinimum;
    }

    public String getStatusStok() {
        if (isStokKosong()) {
            return "KOSONG";
        }
        if (isStokMenipis()) {
            return "MENIPIS";
        }
        return "AMAN";
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public String getNamaSupplier() {
        return (supplier != null && supplier.getNamaSupplier() != null)
                ? supplier.getNamaSupplier()
                : "-";
    }

    @Override
    public String toString() {
        return kodeBarang + " - " + namaBarang + " (Stok: " + stok + " " + satuan + ")";
    }
}

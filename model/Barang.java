package model;

public class Barang {
    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private String satuan;
    private int stok;
    private int stokMinimum;

    public Barang() {}

    public Barang(int idBarang, String kodeBarang, String namaBarang, String satuan, int stok, int stokMinimum) {
        this.idBarang = idBarang;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.satuan = satuan;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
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

    @Override
    public String toString() {
        return kodeBarang + " - " + namaBarang + " (Stok: " + stok + " " + satuan + ")";
    }
}

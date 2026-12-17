package model;

import java.util.Date;

public abstract class Transaksi {
    private int idTransaksi;
    private Date tanggal;
    private int jumlah;
    private String keterangan;
    private Barang barang;
    private User user;

    public Transaksi() {
        this.tanggal = new Date();
    }

    public Transaksi(int idTransaksi, Date tanggal, int jumlah, String keterangan, Barang barang, User user) {
        this.idTransaksi = idTransaksi;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
        this.barang = barang;
        this.user = user;
    }

    public abstract boolean prosesTransaksi();

    public abstract String getJenis();

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public Barang getBarang() {
        return barang;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

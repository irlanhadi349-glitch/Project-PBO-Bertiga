package model;

import java.util.Date;

public class TransaksiKeluar extends Transaksi {
    public TransaksiKeluar() {
        super();
    }

    public TransaksiKeluar(int idTransaksi, Date tanggal, int jumlah, String keterangan, Barang barang, User user) {
        super(idTransaksi, tanggal, jumlah, keterangan, barang, user);
    }

    @Override
    public boolean prosesTransaksi() {
        if (getBarang() != null && getJumlah() > 0) {
            return getBarang().kurangiStok(getJumlah());
        }
        return false;
    }

    @Override
    public String getJenis() {
        return "KELUAR";
    }
}

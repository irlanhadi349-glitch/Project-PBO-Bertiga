package model;

import java.util.Date;

public class TransaksiMasuk extends Transaksi {
    private Supplier supplier;

    public TransaksiMasuk() {
        super();
    }

    public TransaksiMasuk(int idTransaksi, Date tanggal, int jumlah, String keterangan, Barang barang, User user, Supplier supplier) {
        super(idTransaksi, tanggal, jumlah, keterangan, barang, user);
        this.supplier = supplier;
    }

    @Override
    public boolean prosesTransaksi() {
        if (getBarang() != null && getJumlah() > 0) {
            getBarang().tambahStok(getJumlah());
            return true;
        }
        return false;
    }

    @Override
    public String getJenis() {
        return "MASUK";
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }
}

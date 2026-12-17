package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class TransaksiDAO implements CrudDAO<Transaksi> {
    private Connection conn;
    private BarangDAO barangDAO;
    private UserDAO userDAO;
    private SupplierDAO supplierDAO;

    public TransaksiDAO() {
        try {
            this.conn = DatabaseConnection.getInstance().getConnection();
            this.barangDAO = new BarangDAO();
            this.userDAO = new UserDAO();
            this.supplierDAO = new SupplierDAO();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean simpanTransaksi(Transaksi t) {
        if (!t.prosesTransaksi()) {
            return false;
        }
        try {
            conn.setAutoCommit(false);
            boolean inserted = insert(t);
            boolean stockUpdated = barangDAO.updateStok(t.getBarang().getIdBarang(), t.getBarang().getStok());
            if (inserted && stockUpdated) {
                conn.commit();
                conn.setAutoCommit(true);
                return true;
            }
            conn.rollback();
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
        }
        return false;
    }

    public List<Transaksi> getRiwayat() {
        return getAll();
    }

    private Transaksi mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_transaksi");
        int idUser = rs.getInt("id_user");
        int idBarang = rs.getInt("id_barang");
        int idSupplier = rs.getInt("id_supplier");
        boolean supplierIsNull = rs.wasNull();
        String jenis = rs.getString("jenis");
        int jumlah = rs.getInt("jumlah");
        Timestamp tanggal = rs.getTimestamp("tanggal");
        String keterangan = rs.getString("keterangan");

        User user = userDAO.getById(idUser);
        Barang barang = barangDAO.getById(idBarang);

        if ("MASUK".equalsIgnoreCase(jenis)) {
            Supplier supplier = supplierIsNull ? null : supplierDAO.getById(idSupplier);
            return new TransaksiMasuk(id, tanggal, jumlah, keterangan, barang, user, supplier);
        } else {
            return new TransaksiKeluar(id, tanggal, jumlah, keterangan, barang, user);
        }
    }

    @Override
    public boolean insert(Transaksi obj) {
        String sql = "INSERT INTO transaksi (id_user, id_barang, id_supplier, jenis, jumlah, tanggal, keterangan) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, obj.getUser().getIdUser());
            ps.setInt(2, obj.getBarang().getIdBarang());
            if (obj instanceof TransaksiMasuk && ((TransaksiMasuk) obj).getSupplier() != null) {
                ps.setInt(3, ((TransaksiMasuk) obj).getSupplier().getIdSupplier());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, obj.getJenis());
            ps.setInt(5, obj.getJumlah());
            ps.setTimestamp(6, new Timestamp(obj.getTanggal().getTime()));
            ps.setString(7, obj.getKeterangan() == null ? "" : obj.getKeterangan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean update(Transaksi obj) {
        String sql = "UPDATE transaksi SET jumlah = ?, keterangan = ? WHERE id_transaksi = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, obj.getJumlah());
            ps.setString(2, obj.getKeterangan());
            ps.setInt(3, obj.getIdTransaksi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public Transaksi getById(int id) {
        String sql = "SELECT * FROM transaksi WHERE id_transaksi = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Transaksi> getAll() {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC, id_transaksi DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}

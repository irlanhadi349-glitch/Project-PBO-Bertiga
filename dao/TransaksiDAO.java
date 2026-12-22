package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class TransaksiDAO implements CrudDAO<Transaksi> {
    private static final String BASE_SELECT =
            "SELECT t.id_transaksi, t.jenis, t.jumlah, t.tanggal, t.keterangan, "
            + "u.id_user, u.nama AS user_nama, u.username, u.password, u.role, "
            + "b.id_barang, b.kode_barang, b.nama_barang, b.satuan, b.stok, b.stok_minimum, "
            + "sb.id_supplier AS barang_id_supplier, sb.nama_supplier AS barang_nama_supplier, "
            + "sb.alamat AS barang_alamat_supplier, sb.no_telp AS barang_telp_supplier, "
            + "st.id_supplier AS trx_id_supplier, st.nama_supplier AS trx_nama_supplier, "
            + "st.alamat AS trx_alamat_supplier, st.no_telp AS trx_telp_supplier "
            + "FROM transaksi t "
            + "INNER JOIN user u ON t.id_user = u.id_user "
            + "INNER JOIN barang b ON t.id_barang = b.id_barang "
            + "LEFT JOIN supplier sb ON b.id_supplier = sb.id_supplier "
            + "LEFT JOIN supplier st ON t.id_supplier = st.id_supplier";

    private Connection conn;
    private BarangDAO barangDAO;

    public TransaksiDAO() {
        try {
            this.conn = DatabaseConnection.getInstance().getConnection();
            this.barangDAO = new BarangDAO();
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
        String jenis = rs.getString("jenis");
        int jumlah = rs.getInt("jumlah");
        Timestamp tanggal = rs.getTimestamp("tanggal");
        String keterangan = rs.getString("keterangan");

        int idUser = rs.getInt("id_user");
        String namaUser = rs.getString("user_nama");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String role = rs.getString("role");
        User user = "ADMIN".equalsIgnoreCase(role)
                ? new AdminGudang(idUser, namaUser, username, password)
                : new PetugasGudang(idUser, namaUser, username, password);

        int barangIdSup = rs.getInt("barang_id_supplier");
        Supplier supplierBarang = rs.wasNull() ? null : new Supplier(
                barangIdSup,
                rs.getString("barang_nama_supplier"),
                rs.getString("barang_alamat_supplier"),
                rs.getString("barang_telp_supplier")
        );

        Barang barang = new Barang(
                rs.getInt("id_barang"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getString("satuan"),
                rs.getInt("stok"),
                rs.getInt("stok_minimum"),
                supplierBarang
        );

        if ("MASUK".equalsIgnoreCase(jenis)) {
            int trxIdSup = rs.getInt("trx_id_supplier");
            Supplier supplierTrx = rs.wasNull() ? null : new Supplier(
                    trxIdSup,
                    rs.getString("trx_nama_supplier"),
                    rs.getString("trx_alamat_supplier"),
                    rs.getString("trx_telp_supplier")
            );
            return new TransaksiMasuk(id, tanggal, jumlah, keterangan, barang, user, supplierTrx);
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
        String sql = BASE_SELECT + " WHERE t.id_transaksi = ?";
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
        String sql = BASE_SELECT + " ORDER BY t.tanggal DESC, t.id_transaksi DESC";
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

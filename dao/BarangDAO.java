package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Barang;
import model.Supplier;

public class BarangDAO implements CrudDAO<Barang> {
    private static final String BASE_SELECT =
            "SELECT b.id_barang, b.kode_barang, b.nama_barang, b.satuan, b.stok, b.stok_minimum, "
            + "s.id_supplier, s.nama_supplier, s.alamat, s.no_telp "
            + "FROM barang b LEFT JOIN supplier s ON b.id_supplier = s.id_supplier";

    private Connection conn;

    public BarangDAO() {
        try {
            this.conn = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        int idSupplier = rs.getInt("id_supplier");
        Supplier supplier = null;
        if (!rs.wasNull()) {
            supplier = new Supplier(
                    idSupplier,
                    rs.getString("nama_supplier"),
                    rs.getString("alamat"),
                    rs.getString("no_telp")
            );
        }
        return new Barang(
                rs.getInt("id_barang"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getString("satuan"),
                rs.getInt("stok"),
                rs.getInt("stok_minimum"),
                supplier
        );
    }

    public List<Barang> cari(String keyword) {
        List<Barang> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE b.kode_barang LIKE ? OR b.nama_barang LIKE ? OR s.nama_supplier LIKE ? ORDER BY b.id_barang ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Barang> getStokKosong() {
        List<Barang> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE b.stok <= 0 ORDER BY b.id_barang ASC";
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

    public List<Barang> getStokMenipis() {
        List<Barang> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE b.stok > 0 AND b.stok <= b.stok_minimum ORDER BY b.id_barang ASC";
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

    public boolean updateStok(int idBarang, int stokBaru) {
        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setInt(2, idBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public String generateKodeBarang() {
        String sql = "SELECT MAX(CAST(SUBSTRING(kode_barang, 5) AS UNSIGNED)) "
                + "FROM barang WHERE kode_barang REGEXP '^BRG-[0-9]+$'";
        int nomorBerikutnya = 1;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                nomorBerikutnya = rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return String.format("BRG-%03d", nomorBerikutnya);
    }

    @Override
    public boolean insert(Barang obj) {
        if (obj.getKodeBarang() == null || obj.getKodeBarang().trim().isEmpty()) {
            obj.setKodeBarang(generateKodeBarang());
        }
        String sql = "INSERT INTO barang (kode_barang, nama_barang, satuan, stok, stok_minimum, id_supplier) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obj.getKodeBarang());
            ps.setString(2, obj.getNamaBarang());
            ps.setString(3, obj.getSatuan());
            ps.setInt(4, obj.getStok());
            ps.setInt(5, obj.getStokMinimum());
            if (obj.getSupplier() != null && obj.getSupplier().getIdSupplier() > 0) {
                ps.setInt(6, obj.getSupplier().getIdSupplier());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean update(Barang obj) {
        String sql = "UPDATE barang SET kode_barang = ?, nama_barang = ?, satuan = ?, stok = ?, stok_minimum = ?, id_supplier = ? WHERE id_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obj.getKodeBarang());
            ps.setString(2, obj.getNamaBarang());
            ps.setString(3, obj.getSatuan());
            ps.setInt(4, obj.getStok());
            ps.setInt(5, obj.getStokMinimum());
            if (obj.getSupplier() != null && obj.getSupplier().getIdSupplier() > 0) {
                ps.setInt(6, obj.getSupplier().getIdSupplier());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setInt(7, obj.getIdBarang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM barang WHERE id_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public Barang getById(int id) {
        String sql = BASE_SELECT + " WHERE b.id_barang = ?";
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
    public List<Barang> getAll() {
        List<Barang> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY b.id_barang ASC";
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

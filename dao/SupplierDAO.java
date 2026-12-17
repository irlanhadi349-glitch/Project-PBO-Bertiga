package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Supplier;

public class SupplierDAO implements CrudDAO<Supplier> {
    private Connection conn;

    public SupplierDAO() {
        try {
            this.conn = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Supplier mapRow(ResultSet rs) throws SQLException {
        return new Supplier(
                rs.getInt("id_supplier"),
                rs.getString("nama_supplier"),
                rs.getString("alamat"),
                rs.getString("no_telp")
        );
    }

    @Override
    public boolean insert(Supplier obj) {
        String sql = "INSERT INTO supplier (nama_supplier, alamat, no_telp) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obj.getNamaSupplier());
            ps.setString(2, obj.getAlamat());
            ps.setString(3, obj.getNoTelp());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean update(Supplier obj) {
        String sql = "UPDATE supplier SET nama_supplier = ?, alamat = ?, no_telp = ? WHERE id_supplier = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, obj.getNamaSupplier());
            ps.setString(2, obj.getAlamat());
            ps.setString(3, obj.getNoTelp());
            ps.setInt(4, obj.getIdSupplier());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM supplier WHERE id_supplier = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public Supplier getById(int id) {
        String sql = "SELECT * FROM supplier WHERE id_supplier = ?";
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
    public List<Supplier> getAll() {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT * FROM supplier ORDER BY id_supplier ASC";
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

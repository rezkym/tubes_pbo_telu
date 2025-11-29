package org.tubespbo.repository;

import org.tubespbo.db.ConnectionProvider;
import org.tubespbo.domain.Matakuliah;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MatakuliahRepository {
    private final ConnectionProvider connectionProvider;

    public MatakuliahRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public List<Matakuliah> findAll() {
        String sql = "SELECT kode_mk, nama_matakuliah, sks FROM matakuliah";
        List<Matakuliah> result = new ArrayList<>();
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal mengambil daftar matakuliah", ex);
        }
        return result;
    }

    public Optional<Matakuliah> findByKode(String kodeMk) {
        String sql = "SELECT kode_mk, nama_matakuliah, sks FROM matakuliah WHERE kode_mk = ?";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, kodeMk);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal mengambil matakuliah", ex);
        }
    }

    public Matakuliah save(Matakuliah mk) {
        String sql = "INSERT INTO matakuliah (kode_mk, nama_matakuliah, sks) VALUES (?, ?, ?)";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, mk.getKodeMk());
            ps.setString(2, mk.getNama());
            ps.setInt(3, mk.getSks());
            ps.executeUpdate();
            return mk;
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal menyimpan matakuliah", ex);
        }
    }

    public boolean update(Matakuliah mk) {
        String sql = "UPDATE matakuliah SET nama_matakuliah = ?, sks = ? WHERE kode_mk = ?";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, mk.getNama());
            ps.setInt(2, mk.getSks());
            ps.setString(3, mk.getKodeMk());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal memperbarui matakuliah", ex);
        }
    }

    public boolean delete(String kodeMk) {
        String sql = "DELETE FROM matakuliah WHERE kode_mk = ?";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, kodeMk);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal menghapus matakuliah", ex);
        }
    }

    private Matakuliah mapRow(ResultSet rs) throws SQLException {
        return new Matakuliah(
                rs.getString("kode_mk"),
                rs.getString("nama_matakuliah"),
                rs.getInt("sks"),
                null,
                LocalDate.now(),
                null
        );
    }
}

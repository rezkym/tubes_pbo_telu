package org.tubespbo.repository;

import org.tubespbo.db.ConnectionProvider;
import org.tubespbo.dto.KelasResponse;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KelasRepository {
    private final ConnectionProvider connectionProvider;

    public KelasRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public KelasResponse create(String nip, String kodeMk, String tahunAjaran, String semester) {
        String sql = "INSERT INTO kelas (nip, kode_mk, tahun_ajaran, semester) VALUES (?, ?, ?, ?)";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nip);
            ps.setString(2, kodeMk);
            ps.setString(3, tahunAjaran);
            ps.setString(4, semester);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                Integer id = null;
                if (keys.next()) {
                    id = keys.getInt(1);
                }
                return new KelasResponse(id, nip, kodeMk, tahunAjaran, semester);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal menyimpan kelas", ex);
        }
    }

    public List<KelasResponse> findAll() {
        String sql = "SELECT id_kelas, nip, kode_mk, tahun_ajaran, semester FROM kelas";
        List<KelasResponse> list = new ArrayList<>();
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal mengambil daftar kelas", ex);
        }
    }

    private KelasResponse mapRow(ResultSet rs) throws SQLException {
        return new KelasResponse(
                rs.getInt("id_kelas"),
                rs.getString("nip"),
                rs.getString("kode_mk"),
                rs.getString("tahun_ajaran"),
                rs.getString("semester")
        );
    }
}

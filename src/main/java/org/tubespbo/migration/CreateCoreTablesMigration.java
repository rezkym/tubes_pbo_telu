package org.tubespbo.migration;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Initializes the core tables based on the ERD.
 */
public class CreateCoreTablesMigration implements Migration {
    private static final List<String> STATEMENTS = List.of(
            """
            CREATE TABLE IF NOT EXISTS admin (
                id_admin INT AUTO_INCREMENT PRIMARY KEY,
                nama VARCHAR(100) NOT NULL,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """,
            """
            CREATE TABLE IF NOT EXISTS dosen (
                nip VARCHAR(30) PRIMARY KEY,
                nama_dosen VARCHAR(100) NOT NULL,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """,
            """
            CREATE TABLE IF NOT EXISTS matakuliah (
                kode_mk VARCHAR(20) PRIMARY KEY,
                nama_matakuliah VARCHAR(100) NOT NULL,
                sks TINYINT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """,
            """
            CREATE TABLE IF NOT EXISTS kelas (
                id_kelas INT AUTO_INCREMENT PRIMARY KEY,
                nip VARCHAR(30) NOT NULL,
                kode_mk VARCHAR(20) NOT NULL,
                tahun_ajaran VARCHAR(20) NOT NULL,
                semester ENUM('Ganjil','Genap','Pendek') NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_kelas_dosen FOREIGN KEY (nip) REFERENCES dosen(nip),
                CONSTRAINT fk_kelas_matakuliah FOREIGN KEY (kode_mk) REFERENCES matakuliah(kode_mk)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """,
            """
            CREATE TABLE IF NOT EXISTS mahasiswa (
                nim VARCHAR(30) PRIMARY KEY,
                nama_mahasiswa VARCHAR(100) NOT NULL,
                prodi VARCHAR(50) NOT NULL,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                id_kelas INT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_mahasiswa_kelas FOREIGN KEY (id_kelas) REFERENCES kelas(id_kelas)
                    ON UPDATE CASCADE ON DELETE SET NULL
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """,
            """
            CREATE TABLE IF NOT EXISTS presensi (
                id_absensi INT AUTO_INCREMENT PRIMARY KEY,
                id_kelas INT NOT NULL,
                nim VARCHAR(30) NOT NULL,
                status ENUM('Hadir','Izin','Alfa') NOT NULL,
                tanggal DATE NOT NULL,
                pertemuan_ke INT NOT NULL,
                waktu_presensi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_presensi_kelas FOREIGN KEY (id_kelas) REFERENCES kelas(id_kelas)
                    ON UPDATE CASCADE ON DELETE CASCADE,
                CONSTRAINT fk_presensi_mahasiswa FOREIGN KEY (nim) REFERENCES mahasiswa(nim)
                    ON UPDATE CASCADE ON DELETE CASCADE,
                CONSTRAINT uc_presensi UNIQUE (id_kelas, nim, pertemuan_ke)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """
    );

    @Override
    public String getName() {
        return "Create core tables";
    }

    @Override
    public void apply(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : STATEMENTS) {
                statement.addBatch(sql);
            }
            statement.executeBatch();
        }
    }
}

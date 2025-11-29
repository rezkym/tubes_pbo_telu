package org.tubespbo.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Wadah yang mengelompokkan mahasiswa dan presensi.
 */
public class Kelas {
    private int idKelas;
    private String tahunAjaran;
    private String semester;
    private final List<Mahasiswa> daftarMahasiswa = new ArrayList<>();
    private final List<Presensi> daftarPresensi = new ArrayList<>();

    public Kelas(int idKelas, String tahunAjaran, String semester) {
        this.idKelas = idKelas;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
    }

    public void tambahPresensi(Presensi presensi) {
        if (presensi != null) {
            daftarPresensi.add(presensi);
        }
    }

    public List<Presensi> getPresensi() {
        return Collections.unmodifiableList(daftarPresensi);
    }

    public void tambahMahasiswa(Mahasiswa mahasiswa) {
        if (mahasiswa != null && !daftarMahasiswa.contains(mahasiswa)) {
            daftarMahasiswa.add(mahasiswa);
            mahasiswa.setKelas(this);
        }
    }

    public List<Mahasiswa> getDaftarMahasiswa() {
        return Collections.unmodifiableList(daftarMahasiswa);
    }

    public List<Presensi> getPresensiByTanggal(LocalDate tanggal) {
        return daftarPresensi.stream()
                .filter(p -> Objects.equals(p.getTanggal(), tanggal))
                .toList();
    }

    public Map<String, Long> getRekapPresensiMahasiswa() {
        return daftarPresensi.stream()
                .filter(p -> p.getMahasiswa() != null)
                .collect(Collectors.groupingBy(p -> p.getMahasiswa().getNim(), Collectors.counting()));
    }

    public int getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(int idKelas) {
        this.idKelas = idKelas;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    public void setTahunAjaran(String tahunAjaran) {
        this.tahunAjaran = tahunAjaran;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }
}

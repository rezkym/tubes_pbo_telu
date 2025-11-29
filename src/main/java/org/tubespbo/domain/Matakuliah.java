package org.tubespbo.domain;

import java.time.LocalDate;

/**
 * Representasi mata kuliah yang diajarkan.
 */
public class Matakuliah {
    private String kodeMk;
    private String nama;
    private int sks;
    private Dosen dosenPengajar;
    private LocalDate tanggal;
    private Kelas kelas;

    public Matakuliah(String kodeMk, String nama, int sks, Dosen dosenPengajar, LocalDate tanggal, Kelas kelas) {
        this.kodeMk = kodeMk;
        this.nama = nama;
        this.sks = sks;
        this.dosenPengajar = dosenPengajar;
        this.tanggal = tanggal;
        this.kelas = kelas;
    }

    public String info() {
        return String.format("%s - %s", kodeMk, nama);
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public Dosen getDosenPengajar() {
        return dosenPengajar;
    }

    public void setDosenPengajar(Dosen dosenPengajar) {
        this.dosenPengajar = dosenPengajar;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public Kelas getKelas() {
        return kelas;
    }

    public void setKelas(Kelas kelas) {
        this.kelas = kelas;
    }
}

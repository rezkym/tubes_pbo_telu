package org.tubespbo.dto;

public class KelasResponse {
    public Integer idKelas;
    public String nip;
    public String kodeMk;
    public String tahunAjaran;
    public String semester;

    public KelasResponse(Integer idKelas, String nip, String kodeMk, String tahunAjaran, String semester) {
        this.idKelas = idKelas;
        this.nip = nip;
        this.kodeMk = kodeMk;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
    }
}

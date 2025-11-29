package org.tubespbo.api;

import com.google.gson.Gson;
import org.tubespbo.domain.Dosen;
import org.tubespbo.domain.Mahasiswa;
import org.tubespbo.domain.Matakuliah;
import org.tubespbo.dto.*;
import org.tubespbo.service.*;

import static spark.Spark.*;

/**
 * Menyediakan REST API ringan untuk kebutuhan Postman.
 */
public class ApiServer {
    private final Gson gson = JsonUtil.gson();
    private final AuthService authService;
    private final DosenService dosenService;
    private final MahasiswaService mahasiswaService;
    private final MatakuliahService matakuliahService;
    private final PresensiService presensiService;
    private final KelasService kelasService;

    public ApiServer(AuthService authService,
                     DosenService dosenService,
                     MahasiswaService mahasiswaService,
                     MatakuliahService matakuliahService,
                     PresensiService presensiService,
                     KelasService kelasService) {
        this.authService = authService;
        this.dosenService = dosenService;
        this.mahasiswaService = mahasiswaService;
        this.matakuliahService = matakuliahService;
        this.presensiService = presensiService;
        this.kelasService = kelasService;
    }

    public void start(int port) {
        port(port);
        initExceptionHandler(ex -> {
            System.err.println("Gagal memulai REST API: " + ex.getMessage());
            ex.printStackTrace();
        });
        before((req, res) -> res.type("application/json"));

        exception(IllegalArgumentException.class, (ex, req, res) -> {
            res.status(400);
            res.body(gson.toJson(new ErrorResponse(ex.getMessage())));
        });
        exception(RuntimeException.class, (ex, req, res) -> {
            res.status(500);
            res.body(gson.toJson(new ErrorResponse("Terjadi kesalahan: " + ex.getMessage())));
        });

        post("/login", (req, res) -> {
            LoginRequest request = gson.fromJson(req.body(), LoginRequest.class);
            if (request == null || request.username == null || request.password == null) {
                throw new IllegalArgumentException("Username dan password wajib diisi");
            }
            LoginResponse response = authService.login(request.username, request.password);
            return response;
        }, gson::toJson);

        get("/dosen", (req, res) -> dosenService.list(), gson::toJson);

        post("/dosen", (req, res) -> {
            DosenRequest request = gson.fromJson(req.body(), DosenRequest.class);
            validateDosen(request);
            Dosen dosen = new Dosen(request.username, request.password, request.nip, request.namaDosen);
            return dosenService.create(dosen);
        }, gson::toJson);

        put("/dosen/:nip", (req, res) -> {
            DosenRequest request = gson.fromJson(req.body(), DosenRequest.class);
            validateDosen(request);
            String nip = req.params(":nip");
            Dosen dosen = new Dosen(request.username, request.password, nip, request.namaDosen);
            boolean updated = dosenService.update(dosen);
            if (!updated) {
                res.status(404);
                return new ErrorResponse("Dosen tidak ditemukan");
            }
            return dosen;
        }, gson::toJson);

        delete("/dosen/:nip", (req, res) -> {
            boolean deleted = dosenService.delete(req.params(":nip"));
            if (!deleted) {
                res.status(404);
                return new ErrorResponse("Dosen tidak ditemukan");
            }
            res.status(204);
            return "";
        });

        get("/mahasiswa", (req, res) -> mahasiswaService.list(), gson::toJson);

        post("/mahasiswa", (req, res) -> {
            MahasiswaRequest request = gson.fromJson(req.body(), MahasiswaRequest.class);
            validateMahasiswa(request);
            Mahasiswa mahasiswa = new Mahasiswa(request.username, request.password, request.nim, request.nama, request.prodi);
            mahasiswa.setIdKelas(request.idKelas);
            return mahasiswaService.create(mahasiswa);
        }, gson::toJson);

        put("/mahasiswa/:nim", (req, res) -> {
            MahasiswaRequest request = gson.fromJson(req.body(), MahasiswaRequest.class);
            validateMahasiswa(request);
            String nim = req.params(":nim");
            Mahasiswa mahasiswa = new Mahasiswa(request.username, request.password, nim, request.nama, request.prodi);
            mahasiswa.setIdKelas(request.idKelas);
            boolean updated = mahasiswaService.update(mahasiswa);
            if (!updated) {
                res.status(404);
                return new ErrorResponse("Mahasiswa tidak ditemukan");
            }
            return mahasiswa;
        }, gson::toJson);

        delete("/mahasiswa/:nim", (req, res) -> {
            boolean deleted = mahasiswaService.delete(req.params(":nim"));
            if (!deleted) {
                res.status(404);
                return new ErrorResponse("Mahasiswa tidak ditemukan");
            }
            res.status(204);
            return "";
        });

        get("/matakuliah", (req, res) -> matakuliahService.list(), gson::toJson);

        post("/matakuliah", (req, res) -> {
            MatakuliahRequest request = gson.fromJson(req.body(), MatakuliahRequest.class);
            validateMatakuliah(request);
            Matakuliah mk = new Matakuliah(request.kodeMk, request.namaMatakuliah, request.sks, null, null, null);
            return matakuliahService.create(mk);
        }, gson::toJson);

        put("/matakuliah/:kode", (req, res) -> {
            MatakuliahRequest request = gson.fromJson(req.body(), MatakuliahRequest.class);
            validateMatakuliah(request);
            String kode = req.params(":kode");
            Matakuliah mk = new Matakuliah(kode, request.namaMatakuliah, request.sks, null, null, null);
            boolean updated = matakuliahService.update(mk);
            if (!updated) {
                res.status(404);
                return new ErrorResponse("Matakuliah tidak ditemukan");
            }
            return mk;
        }, gson::toJson);

        delete("/matakuliah/:kode", (req, res) -> {
            boolean deleted = matakuliahService.delete(req.params(":kode"));
            if (!deleted) {
                res.status(404);
                return new ErrorResponse("Matakuliah tidak ditemukan");
            }
            res.status(204);
            return "";
        });

        get("/kelas", (req, res) -> kelasService.list(), gson::toJson);

        post("/kelas", (req, res) -> {
            KelasRequest request = gson.fromJson(req.body(), KelasRequest.class);
            if (request == null || request.nip == null || request.kodeMk == null || request.tahunAjaran == null || request.semester == null) {
                throw new IllegalArgumentException("nip, kodeMk, tahunAjaran, semester wajib diisi");
            }
            return kelasService.create(request.nip, request.kodeMk, request.tahunAjaran, request.semester);
        }, gson::toJson);

        post("/presensi/dosen", (req, res) -> {
            PresensiInputRequest request = gson.fromJson(req.body(), PresensiInputRequest.class);
            return presensiService.inputOlehDosen(request);
        }, gson::toJson);

        post("/presensi/mahasiswa", (req, res) -> {
            PresensiInputRequest request = gson.fromJson(req.body(), PresensiInputRequest.class);
            return presensiService.inputOlehMahasiswa(request);
        }, gson::toJson);

        put("/presensi/:id", (req, res) -> {
            PresensiUpdateRequest request = gson.fromJson(req.body(), PresensiUpdateRequest.class);
            if (request == null || request.status == null) {
                throw new IllegalArgumentException("Status wajib diisi");
            }
            int id = Integer.parseInt(req.params(":id"));
            boolean updated = presensiService.perbaikiStatus(id, request.status);
            if (!updated) {
                res.status(404);
                return new ErrorResponse("Data presensi tidak ditemukan");
            }
            return new ErrorResponse("Status presensi diperbarui");
        }, gson::toJson);

        get("/presensi/rekap", (req, res) -> {
            Integer idKelas = req.queryParams("id_kelas") != null ? Integer.parseInt(req.queryParams("id_kelas")) : null;
            String tanggal = req.queryParams("tanggal");
            return presensiService.rekap(idKelas, tanggal);
        }, gson::toJson);

        get("/presensi/mahasiswa/:nim", (req, res) -> presensiService.riwayat(req.params(":nim")), gson::toJson);

        // Mulai server dan pastikan siap sebelum keluar dari main thread.
        init();
        awaitInitialization();
    }

    private void validateDosen(DosenRequest request) {
        if (request == null || request.nip == null || request.namaDosen == null || request.username == null || request.password == null) {
            throw new IllegalArgumentException("nip, namaDosen, username, password wajib diisi");
        }
    }

    private void validateMahasiswa(MahasiswaRequest request) {
        if (request == null || request.nim == null || request.nama == null || request.prodi == null || request.username == null || request.password == null) {
            throw new IllegalArgumentException("nim, nama, prodi, username, password wajib diisi");
        }
    }

    private void validateMatakuliah(MatakuliahRequest request) {
        if (request == null || request.kodeMk == null || request.namaMatakuliah == null) {
            throw new IllegalArgumentException("kodeMk dan namaMatakuliah wajib diisi");
        }
    }
}

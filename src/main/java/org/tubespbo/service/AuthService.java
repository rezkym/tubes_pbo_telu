package org.tubespbo.service;

import org.tubespbo.domain.Dosen;
import org.tubespbo.domain.Mahasiswa;
import org.tubespbo.dto.LoginResponse;
import org.tubespbo.repository.AdminRepository;
import org.tubespbo.repository.DosenRepository;
import org.tubespbo.repository.MahasiswaRepository;

import java.util.Optional;

public class AuthService {
    private final AdminRepository adminRepository;
    private final DosenRepository dosenRepository;
    private final MahasiswaRepository mahasiswaRepository;

    public AuthService(AdminRepository adminRepository, DosenRepository dosenRepository, MahasiswaRepository mahasiswaRepository) {
        this.adminRepository = adminRepository;
        this.dosenRepository = dosenRepository;
        this.mahasiswaRepository = mahasiswaRepository;
    }

    public LoginResponse login(String username, String password) {
        Optional<LoginResponse> admin = adminRepository.findByUsernameAndPassword(username, password)
                .map(a -> new LoginResponse("ADMIN", "admin", a.getUsername()));
        if (admin.isPresent()) {
            return admin.get();
        }

        Optional<LoginResponse> dosen = dosenRepository.findByUsernameAndPassword(username, password)
                .map(d -> new LoginResponse("DOSEN", d.getNip(), d.getNama()));
        if (dosen.isPresent()) {
            return dosen.get();
        }

        Optional<LoginResponse> mahasiswa = mahasiswaRepository.findByUsernameAndPassword(username, password)
                .map(m -> new LoginResponse("MAHASISWA", m.getNim(), m.getNama()));
        return mahasiswa.orElseThrow(() -> new IllegalArgumentException("Username atau password salah"));
    }
}

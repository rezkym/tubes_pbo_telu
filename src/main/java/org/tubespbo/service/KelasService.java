package org.tubespbo.service;

import org.tubespbo.dto.KelasResponse;
import org.tubespbo.repository.KelasRepository;

import java.util.List;

public class KelasService {
    private final KelasRepository kelasRepository;

    public KelasService(KelasRepository kelasRepository) {
        this.kelasRepository = kelasRepository;
    }

    public KelasResponse create(String nip, String kodeMk, String tahunAjaran, String semester) {
        return kelasRepository.create(nip, kodeMk, tahunAjaran, semester);
    }

    public List<KelasResponse> list() {
        return kelasRepository.findAll();
    }
}

package org.tubespbo.service;

import org.tubespbo.domain.Matakuliah;
import org.tubespbo.repository.MatakuliahRepository;

import java.util.List;

public class MatakuliahService {
    private final MatakuliahRepository matakuliahRepository;

    public MatakuliahService(MatakuliahRepository matakuliahRepository) {
        this.matakuliahRepository = matakuliahRepository;
    }

    public List<Matakuliah> list() {
        return matakuliahRepository.findAll();
    }

    public Matakuliah create(Matakuliah mk) {
        return matakuliahRepository.save(mk);
    }

    public boolean update(Matakuliah mk) {
        return matakuliahRepository.update(mk);
    }

    public boolean delete(String kodeMk) {
        return matakuliahRepository.delete(kodeMk);
    }
}

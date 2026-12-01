package de.likeherotozero.service;

import de.likeherotozero.model.Emission;
import de.likeherotozero.repository.EmissionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service 
public class EmissionService {

    private final EmissionRepository emissionRepository;

    public EmissionService(EmissionRepository emissionRepository) {
        this.emissionRepository = emissionRepository;
    }

    public List<Emission> getAllEmissions() {
        return emissionRepository.findAll();
    }

    public Optional<Emission> getEmissionById(Long id) {
        return emissionRepository.findById(id);
    }

    public List<Emission> getEmissionsByCountry(Long countryId) {
        return emissionRepository.findByCountryIdOrderByYearDesc(countryId);
    }

    public List<Integer> getAvailabeYears() {
        return emissionRepository.findDistinctYears();
        }

    public List<Emission> getLatestEmissions() {
        return emissionRepository.findLatestEmissions();
        }
}

package de.likeherotozero.service;

import de.likeherotozero.model.Emission;
import de.likeherotozero.repository.EmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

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

    public List<Integer> getAvailableYears() {
        return emissionRepository.findDistinctYears();
    }

    public List<Emission> getLatestEmissions() {
        return emissionRepository.findLatestEmissions();
    }

    public List<Emission> searchLatestEmissions(
            String search, String sort) {

        return emissionRepository.searchLatestEmissions(
                normalizeSearch(search),
                resolveSort(sort)
        );
    }

    public List<Emission> searchAllEmissions(
            String search, Integer year, String sort) {

        return emissionRepository.searchAllEmissions(
                normalizeSearch(search),
                year,
                resolveSort(sort)
        );
    }

    private String normalizeSearch(String search) {
        return search == null ? "" : search.trim();
    }

    private Sort resolveSort(String sort) {

        if (sort == null) {
            sort = "country-asc";
        }

        return switch (sort) {
            case "country-desc" ->
                Sort.by(Sort.Direction.DESC, "country.name");

            case "emissions-asc" ->
                Sort.by(Sort.Direction.ASC, "co2Value");

            case "emissions-desc" ->
                Sort.by(Sort.Direction.DESC, "co2Value");

            default ->
                Sort.by(Sort.Direction.ASC, "country.name");
        };
    }
}
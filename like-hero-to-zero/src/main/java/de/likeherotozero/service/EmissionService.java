package de.likeherotozero.service;

import de.likeherotozero.model.Country;
import de.likeherotozero.model.Emission;
import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
public class EmissionService {

    private final EmissionRepository emissionRepository;
    private final CountryRepository countryRepository;

    public EmissionService(
            EmissionRepository emissionRepository,
            CountryRepository countryRepository) {

        this.emissionRepository = emissionRepository;
        this.countryRepository = countryRepository;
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

    @Transactional
    public Emission createEmission(
            Long countryId,
            Integer year,
            BigDecimal co2Value,
            String source) {

        validateEmissionData(countryId, year, co2Value, source);

        Country country = countryRepository.findById(countryId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Das ausgewählte Land existiert nicht."));

        if (emissionRepository.existsByCountryIdAndYear(
                countryId, year)) {

            throw new IllegalArgumentException(
                    "Für dieses Land und Jahr existiert bereits ein Datensatz.");
        }

        Emission emission = new Emission();

        emission.setCountry(country);
        emission.setYear(year);
        emission.setCo2Value(co2Value);
        emission.setSource(source.strip());

        return emissionRepository.save(emission);
    }

    @Transactional
    public Emission updateEmission(
            Long id,
            Long countryId,
            Integer year,
            BigDecimal co2Value,
            String source) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Die Datensatz-ID ist ungültig.");
        }

        validateEmissionData(countryId, year, co2Value, source);

        Emission emission = emissionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Der Emissionsdatensatz existiert nicht."));

        Country country = countryRepository.findById(countryId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Das ausgewählte Land existiert nicht."));

        Optional<Emission> existingEmission =
                emissionRepository.findByCountryIdAndYear(
                        countryId, year);

        if (existingEmission.isPresent()
                && !existingEmission.get().getId().equals(id)) {

            throw new IllegalArgumentException(
                    "Für dieses Land und Jahr existiert bereits ein Datensatz.");
        }

        emission.setCountry(country);
        emission.setYear(year);
        emission.setCo2Value(co2Value);
        emission.setSource(source.strip());

        return emissionRepository.save(emission);
    }

    private void validateEmissionData(
            Long countryId,
            Integer year,
            BigDecimal co2Value,
            String source) {

        if (countryId == null || countryId <= 0) {
            throw new IllegalArgumentException(
                    "Bitte wählen Sie ein gültiges Land aus.");
        }

        if (year == null) {
            throw new IllegalArgumentException(
                    "Bitte geben Sie ein Erhebungsjahr an.");
        }

        if (year < 1750 || year > Year.now().getValue()) {
            throw new IllegalArgumentException(
                    "Das Erhebungsjahr muss zwischen 1750 und dem aktuellen Jahr liegen.");
        }

        if (co2Value == null) {
            throw new IllegalArgumentException(
                    "Bitte geben Sie einen Emissionswert an.");
        }

        if (co2Value.signum() < 0) {
            throw new IllegalArgumentException(
                    "Der Emissionswert darf nicht negativ sein.");
        }

        if (co2Value.stripTrailingZeros().scale() > 3) {
            throw new IllegalArgumentException(
                    "Der Emissionswert darf maximal drei Nachkommastellen besitzen.");
        }

        if (co2Value.compareTo(
                new BigDecimal("99999999999999999.999")) > 0) {

            throw new IllegalArgumentException(
                    "Der Emissionswert überschreitet den zulässigen Maximalwert.");
        }

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException(
                    "Bitte geben Sie eine Datenquelle an.");
        }

        if (source.strip().length() > 500) {
            throw new IllegalArgumentException(
                    "Die Datenquelle darf maximal 500 Zeichen enthalten.");
        }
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
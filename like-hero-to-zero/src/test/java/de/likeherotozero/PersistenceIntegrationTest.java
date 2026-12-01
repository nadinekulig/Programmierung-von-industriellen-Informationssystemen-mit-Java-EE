package de.likeherotozero;

import de.likeherotozero.model.Emission;
import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRepository;
import de.likeherotozero.repository.UserRepository;
import de.likeherotozero.service.EmissionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class PersistenceIntegrationTest {

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private EmissionRepository emissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired 
    private EmissionService emissionService;

    @Test
    void testCountryCount() {
        assertEquals(220L, countryRepository.count());
    }

    @Test
    void testEmissionCount() {
        assertEquals(24109L, emissionRepository.count());
    }

    @Test
    void testUserCount() {
        assertEquals(0L, userRepository.count());
    }

    @Test
    void testLatestEmissionsCount() {
        List<Emission> emissions =
                emissionService.getLatestEmissions();
        
        assertEquals(220, emissions.size());
    }

    @Test
    void testLatestEmissionsUniqueCountries() {
        List<Emission> emissions =
                emissionService.getLatestEmissions();
        
        long uniqueCountries = emissions.stream()
        .map(e -> e.getCountry().getId())
        .distinct()
        .count();

        assertEquals(emissions.size(), uniqueCountries);
    }

    @Test 
    void testLatestEmissionGermany() {
        Emission germany = emissionService.getLatestEmissions()
            .stream()
            .filter(e -> e.getCountry().getIsoCode().equals("DEU"))
            .findFirst()
            .orElseThrow();
        
        assertEquals(2025, germany.getYear());
        assertEquals(
            new BigDecimal("573465700.000"),
            germany.getCo2Value()
        );
    }

    @Test
    void testSearchLatestEmissions() {

    List<Emission> emissions =
            emissionService.searchLatestEmissions(
                    "germany", "country-asc");

    assertEquals(1, emissions.size());
    assertEquals("DEU",
            emissions.get(0).getCountry().getIsoCode());
    assertEquals(2025, emissions.get(0).getYear());
    }

    @Test
    void testFilterByYear() {

    List<Emission> emissions =
            emissionService.searchAllEmissions(
                    "Germany", 2024, "country-asc");

    assertEquals(1, emissions.size());
    assertEquals(2024, emissions.get(0).getYear());
    }

    @Test
    void testSortByEmissionsDescending() {

    List<Emission> emissions =
            emissionService.searchLatestEmissions(
                    "", "emissions-desc");

    assertEquals(220, emissions.size());

        for (int i = 1; i < emissions.size(); i++) {

            boolean correctlySorted =
                    emissions.get(i - 1).getCo2Value()
                            .compareTo(emissions.get(i).getCo2Value()) >= 0;

            assertEquals(true, correctlySorted);
    }
    }

    @Test
    void testSearchWithoutResults() {

    List<Emission> emissions =
            emissionService.searchLatestEmissions(
                    "xyz123", "country-asc");

    assertEquals(0, emissions.size());
    }

    @Test
    void testResetFilters() {

    List<Emission> emissions =
            emissionService.searchAllEmissions(
                    null, null, null);

    assertEquals(24109, emissions.size());
    }
}

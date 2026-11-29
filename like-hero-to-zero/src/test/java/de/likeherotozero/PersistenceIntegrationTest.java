package de.likeherotozero;

import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRepository;
import de.likeherotozero.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class PersistenceIntegrationTest {

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private EmissionRepository emissionRepository;

    @Autowired
    private UserRepository userRepository;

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
}

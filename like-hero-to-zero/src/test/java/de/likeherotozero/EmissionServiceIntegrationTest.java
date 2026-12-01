package de.likeherotozero;

import de.likeherotozero.model.Country;
import de.likeherotozero.model.Emission;
import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRepository;
import de.likeherotozero.service.EmissionService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EmissionServiceIntegrationTest {

    @Autowired
    private EmissionService emissionService;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private EmissionRepository emissionRepository;

    @Autowired
    private EntityManager entityManager;

    private Long germanyId;

    private final int testYear = 2026;

    private final BigDecimal testValue =
            new BigDecimal("123456.789");

    private final String testSource =
            "Integrationstest";

    @BeforeEach
    void setUp() {

        Country germany = countryRepository
                .findByIsoCode("DEU")
                .orElseThrow();

        germanyId = germany.getId();
    }

    // T-12: Gültigen Datensatz anlegen

    @Test
    void testCreateEmission() {

        Emission created = emissionService.createEmission(
                germanyId,
                testYear,
                testValue,
                testSource
        );

        entityManager.flush();
        entityManager.clear();

        Emission saved = emissionRepository
                .findById(created.getId())
                .orElseThrow();

        assertNotNull(saved.getId());
        assertEquals(germanyId, saved.getCountry().getId());
        assertEquals(testYear, saved.getYear());
        assertEquals(testValue, saved.getCo2Value());
        assertEquals(testSource, saved.getSource());
    }

    // T-13: Bestehenden Datensatz bearbeiten

    @Test
    void testUpdateEmission() {

        Emission existing = emissionRepository
                .findByCountryIdAndYear(germanyId, 2025)
                .orElseThrow();

        Long emissionId = existing.getId();

        BigDecimal updatedValue =
                new BigDecimal("500000000.000");

        emissionService.updateEmission(
                emissionId,
                germanyId,
                2025,
                updatedValue,
                "Aktualisierte Testquelle"
        );

        entityManager.flush();
        entityManager.clear();

        Emission updated = emissionRepository
                .findById(emissionId)
                .orElseThrow();

        assertEquals(emissionId, updated.getId());
        assertEquals(germanyId, updated.getCountry().getId());
        assertEquals(2025, updated.getYear());
        assertEquals(updatedValue, updated.getCo2Value());
        assertEquals(
                "Aktualisierte Testquelle",
                updated.getSource()
        );
    }

    // T-14: Duplikat anlegen

    @Test
    void testRejectDuplicateEmission() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        2025,
                        testValue,
                        testSource
                )
        );
    }

    // T-15: Duplikat durch Bearbeitung erzeugen

    @Test
    void testRejectDuplicateUpdate() {

        Emission existing = emissionRepository
                .findByCountryIdAndYear(germanyId, 2024)
                .orElseThrow();

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.updateEmission(
                        existing.getId(),
                        germanyId,
                        2025,
                        testValue,
                        testSource
                )
        );
    }

    // T-16: Nicht existierendes Land

    @Test
    void testRejectUnknownCountry() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        Long.MAX_VALUE,
                        testYear,
                        testValue,
                        testSource
                )
        );
    }

    // T-17: Negativer Emissionswert

    @Test
    void testRejectNegativeEmission() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        testYear,
                        new BigDecimal("-100"),
                        testSource
                )
        );
    }

    // T-18: Ungültiges Erhebungsjahr

    @Test
    void testRejectInvalidYear() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        1749,
                        testValue,
                        testSource
                )
        );
    }

    // T-19: Zukünftiges Erhebungsjahr

    @Test
    void testRejectFutureYear() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        Year.now().getValue() + 1,
                        testValue,
                        testSource
                )
        );
    }

    // T-20: Leere Datenquelle

    @Test
    void testRejectEmptySource() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        testYear,
                        testValue,
                        "   "
                )
        );
    }

    // T-21: Zu viele Nachkommastellen

    @Test
    void testRejectInvalidDecimalScale() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        testYear,
                        new BigDecimal("123.4567"),
                        testSource
                )
        );
    }

    // T-22: Zu großer Emissionswert

    @Test
    void testRejectExcessiveEmissionValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        testYear,
                        new BigDecimal("100000000000000000"),
                        testSource
                )
        );
    }

    // T-23: Zu lange Datenquelle

    @Test
    void testRejectExcessiveSourceLength() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        testYear,
                        testValue,
                        "a".repeat(501)
                )
        );
    }

    // T-24: Fehlender Emissionswert

    @Test
    void testRejectMissingEmissionValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        testYear,
                        null,
                        testSource
                )
        );
    }

    // T-25: Nicht existierender Emissionsdatensatz

    @Test
    void testRejectUnknownEmission() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.updateEmission(
                        Long.MAX_VALUE,
                        germanyId,
                        testYear,
                        testValue,
                        testSource
                )
        );
    }

    // T-26: Fehlendes Land

    @Test
    void testRejectMissingCountry() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        null,
                        testYear,
                        testValue,
                        testSource
                )
        );
    }

    // T-27: Fehlendes Erhebungsjahr

    @Test
    void testRejectMissingYear() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.createEmission(
                        germanyId,
                        null,
                        testValue,
                        testSource
                )
        );
    }

    // T-28: Ungültige Datensatz-ID

    @Test
    void testRejectInvalidEmissionId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> emissionService.updateEmission(
                        null,
                        germanyId,
                        testYear,
                        testValue,
                        testSource
                )
        );
    }
}
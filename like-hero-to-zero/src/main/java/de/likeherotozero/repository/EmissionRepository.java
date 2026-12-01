package de.likeherotozero.repository;

import de.likeherotozero.model.Emission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

public interface EmissionRepository extends JpaRepository<Emission, Long> {

    @Query("""
        SELECT e FROM Emission e
        JOIN FETCH e.country
        WHERE e.year = (
            SELECT MAX(e2.year)
            FROM Emission e2
            WHERE e2.country = e.country
        )
        ORDER BY e.country.name ASC
        """)
    List<Emission> findLatestEmissions();

    List<Emission> findByCountryIdOrderByYearDesc(Long countryId);

    Optional<Emission> findByCountryIdAndYear(Long countryId, Integer year);

    boolean existsByCountryIdAndYear(Long countryId, Integer year);

    @Query("SELECT DISTINCT e.year FROM Emission e ORDER BY e.year DESC")
    List<Integer> findDistinctYears();

    @Query("""
        SELECT e FROM Emission e
        JOIN FETCH e.country
        WHERE e.year = (
            SELECT MAX(e2.year)
            FROM Emission e2
            WHERE e2.country = e.country
        )
        AND LOWER(e.country.name) LIKE LOWER(CONCAT('%', :search, '%'))
        """)
    List<Emission> searchLatestEmissions(
            @Param("search") String search,
            Sort sort);
    
    @Query("""
        SELECT e FROM Emission e
        JOIN FETCH e.country
        WHERE LOWER(e.country.name) LIKE LOWER(CONCAT('%', :search, '%'))
        AND (:year IS NULL OR e.year = :year)
        """)
    List<Emission> searchAllEmissions(
            @Param("search") String search,
            @Param("year") Integer year,
            Sort sort);
    
    @Override
    @EntityGraph(attributePaths = "country")
    List<Emission> findAll();
}
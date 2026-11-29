package de.likeherotozero.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "emissions",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"country_id", "year"}
    )
)
public class Emission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false, precision = 20, scale = 3)
    private BigDecimal co2Value;

    @Column(nullable = false, length = 500)
    private String source;

    public Emission() {
    }

    public Long getId() {
        return id;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public BigDecimal getCo2Value() {
        return co2Value;
    }

    public void setCo2Value(BigDecimal co2Value) {
        this.co2Value = co2Value;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
package de.likeherotozero.dto;

import java.math.BigDecimal;

public class EmissionForm {

    private Long countryId;
    private Integer year;
    private BigDecimal co2Value;
    private String source;

    public EmissionForm() {
    }

    public Long getCountryId() {
        return countryId;
    }

    public void setCountryId(Long countryId) {
        this.countryId = countryId;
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
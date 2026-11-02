package ru.itmo.bookcreature.domain;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.ZonedDateTime;

@Entity
@Table(name = "magic_city")
public class MagicCity implements java.io.Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @NotBlank(message = "Имя обязательно")
    private String name;
    @Column(nullable = false)
    @Positive(message = "Значение должно быть больше нуля")
    private int area;
    @Column(nullable = false)
    @Positive(message = "Значение должно быть больше нуля")
    private long population;
    @Convert(converter = ZonedDateTimeConverter.class)
    @Column(name = "establishment_date")
    private ZonedDateTime establishmentDate;
    @Enumerated(EnumType.STRING)
    private BookCreatureType governor;
    @Column(nullable = false)
    private boolean capital;
    @Column(name = "population_density", nullable = false)
    @Positive(message = "Значение должно быть больше нуля")
    private Double populationDensity;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public int getArea() {
        return area;
    }

    public void setArea(int v) {
        area = v;
    }

    public long getPopulation() {
        return population;
    }

    public void setPopulation(long v) {
        population = v;
    }

    public ZonedDateTime getEstablishmentDate() {
        return establishmentDate;
    }

    public void setEstablishmentDate(ZonedDateTime v) {
        establishmentDate = v;
    }

    public BookCreatureType getGovernor() {
        return governor;
    }

    public void setGovernor(BookCreatureType v) {
        governor = v;
    }

    public boolean isCapital() {
        return capital;
    }

    public void setCapital(boolean v) {
        capital = v;
    }

    public Double getPopulationDensity() {
        return populationDensity;
    }

    public void setPopulationDensity(Double v) {
        populationDensity = v;
    }
}

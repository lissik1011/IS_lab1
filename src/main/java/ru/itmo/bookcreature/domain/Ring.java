package ru.itmo.bookcreature.domain;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "ring")
public class Ring implements java.io.Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @NotBlank(message = "Имя обязательно")
    private String name;
    @Positive(message = "Значение должно быть больше нуля")
    private Integer weight;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer v) {
        weight = v;
    }
}

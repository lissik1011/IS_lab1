package ru.itmo.bookcreature.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "coordinates", uniqueConstraints = @UniqueConstraint(columnNames = {"x", "y"}))
public class Coordinates implements java.io.Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(nullable = false)
    private Integer x;
    @Column(nullable = false)
    private int y;

    public Coordinates() {}

    public Coordinates(Integer x, int y) {
        this.x = x;
        this.y = y;
    }

    public Long getId() {
        return id;
    }

    public Integer getX() {
        return x;
    }

    public void setX(Integer v) {
        x = v;
    }

    public int getY() {
        return y;
    }

    public void setY(int v) {
        y = v;
    }
}

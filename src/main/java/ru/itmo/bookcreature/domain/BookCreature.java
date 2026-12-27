package ru.itmo.bookcreature.domain;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_creature")
public class BookCreature implements java.io.Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    @NotBlank(message = "Имя обязательно")
    private String name;
    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "coordinates_id", nullable = false)
    private Coordinates coordinates = new Coordinates();
    @Column(name = "creation_date", nullable = false, updatable = false)
    private LocalDateTime creationDate;
    @Positive(message = "Значение должно быть больше нуля")
    private Long age;
    @Enumerated(EnumType.STRING)
    @Column(name = "creature_type", nullable = false)
    @NotNull
    private BookCreatureType creatureType;
    @NotNull(message = "Город обязателен")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "city_id", nullable = false)
    private MagicCity creatureLocation;
    @Column(name = "attack_level", nullable = false)
    @Positive(message = "Значение должно быть больше нуля")
    private int attackLevel;
    @Positive(message = "Значение должно быть больше нуля")
    private Double defenseLevel;
    @NotNull(message = "Кольцо обязательно")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "ring_id", nullable = false)
    private Ring ring;
    @PrePersist
    void created() {
        if (creationDate == null)
            creationDate = LocalDateTime.now();
    }

    public void validate() {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Имя обязательно");
        if (coordinates == null || coordinates.getX() == null)
            throw new IllegalArgumentException("Координата X обязательна");
        if (age != null && age <= 0)
            throw new IllegalArgumentException("Возраст должен быть больше нуля");
        if (creatureLocation == null)
            throw new IllegalArgumentException("Город обязателен");
        if (ring == null)
            throw new IllegalArgumentException("Кольцо обязательно");
        if (creatureType == null)
            throw new IllegalArgumentException("Тип существа: выберите значение");
        if (attackLevel <= 0)
            throw new IllegalArgumentException("Уровень атаки должен быть больше нуля");
        if (defenseLevel != null && (!Double.isFinite(defenseLevel) || defenseLevel <= 0))
            throw new IllegalArgumentException("Защита должна быть больше нуля");
    }

    @Version
    private long revision;

    public long getRevision() {
        return revision;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates v) {
        coordinates = v;
    }

    public Integer getX() {
        return coordinates == null ? null : coordinates.getX();
    }

    public void setX(Integer v) {
        coordinates.setX(v);
    }

    public int getY() {
        return coordinates.getY();
    }

    public void setY(int v) {
        coordinates.setY(v);
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public String getCreationDateFormatted() {
        return creationDate == null
            ? "—"
            : creationDate.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH 'ч.'"));
    }

    public Long getAge() {
        return age;
    }

    public void setAge(Long v) {
        age = v;
    }

    public BookCreatureType getCreatureType() {
        return creatureType;
    }

    public void setCreatureType(BookCreatureType v) {
        creatureType = v;
    }

    public MagicCity getCreatureLocation() {
        return creatureLocation;
    }

    public void setCreatureLocation(MagicCity v) {
        creatureLocation = v;
    }

    public int getAttackLevel() {
        return attackLevel;
    }

    public void setAttackLevel(int v) {
        attackLevel = v;
    }

    public Double getDefenseLevel() {
        return defenseLevel;
    }

    public void setDefenseLevel(Double v) {
        defenseLevel = v;
    }

    public Ring getRing() {
        return ring;
    }

    public void setRing(Ring v) {
        ring = v;
    }

    public String getRingName() {
        return ring == null ? "Не указано" : ring.getName();
    }

    public Integer getRingWeight() {
        return ring == null ? null : ring.getWeight();
    }

    public String getLocationName() {
        return creatureLocation == null ? "Не указан" : creatureLocation.getName();
    }
}

package de.propio.property;

import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "unit")
public class Unit {

    public static final int UNIT_NUMBER_MAX_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "unit_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(name = "unit_number", nullable = false, length = UNIT_NUMBER_MAX_LENGTH)
    private String unitNumber = "";

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private UnitType type = UnitType.WOHNUNG;

    @Column(name = "area", precision = 10, scale = 2)
    @Nullable
    private BigDecimal area;

    @Column(name = "rooms")
    @Nullable
    private Integer rooms;

    @Column(name = "creation_date", nullable = false)
    private Instant creationDate;

    protected Unit() { // To keep Hibernate happy
    }

    public Unit(Building building, String unitNumber, UnitType type, Instant creationDate) {
        this.building = building;
        setUnitNumber(unitNumber);
        this.type = type;
        this.creationDate = creationDate;
    }

    public @Nullable Long getId() {
        return id;
    }

    public Building getBuilding() {
        return building;
    }

    public String getUnitNumber() {
        return unitNumber;
    }

    public void setUnitNumber(String unitNumber) {
        if (unitNumber.length() > UNIT_NUMBER_MAX_LENGTH) {
            throw new IllegalArgumentException("Unit number length exceeds " + UNIT_NUMBER_MAX_LENGTH);
        }
        this.unitNumber = unitNumber;
    }

    public UnitType getType() {
        return type;
    }

    public void setType(UnitType type) {
        this.type = type;
    }

    public @Nullable BigDecimal getArea() {
        return area;
    }

    public void setArea(@Nullable BigDecimal area) {
        this.area = area;
    }

    public @Nullable Integer getRooms() {
        return rooms;
    }

    public void setRooms(@Nullable Integer rooms) {
        this.rooms = rooms;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !getClass().isAssignableFrom(obj.getClass())) {
            return false;
        }
        if (obj == this) {
            return true;
        }

        Unit other = (Unit) obj;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

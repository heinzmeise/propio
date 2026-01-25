package de.propio.property;

import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

@Entity
@Table(name = "building")
public class Building {

    public static final int NAME_MAX_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "building_id")
    private Long id;

    @Column(name = "name", nullable = false, length = NAME_MAX_LENGTH)
    private String name = "";

    @Column(name = "street", nullable = false)
    private String street = "";

    @Column(name = "zip_code", nullable = false)
    private String zipCode = "";

    @Column(name = "city", nullable = false)
    private String city = "";

    @Column(name = "construction_year")
    @Nullable
    private Integer constructionYear;

    @Column(name = "creation_date", nullable = false)
    private Instant creationDate;

    protected Building() { // To keep Hibernate happy
    }

    public Building(String name, String street, String zipCode, String city, Instant creationDate) {
        setName(name);
        this.street = street;
        this.zipCode = zipCode;
        this.city = city;
        this.creationDate = creationDate;
    }

    public @Nullable Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name.length() > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException("Name length exceeds " + NAME_MAX_LENGTH);
        }
        this.name = name;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public @Nullable Integer getConstructionYear() {
        return constructionYear;
    }

    public void setConstructionYear(@Nullable Integer constructionYear) {
        this.constructionYear = constructionYear;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public String getAddress() {
        return street + ", " + zipCode + " " + city;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !getClass().isAssignableFrom(obj.getClass())) {
            return false;
        }
        if (obj == this) {
            return true;
        }

        Building other = (Building) obj;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

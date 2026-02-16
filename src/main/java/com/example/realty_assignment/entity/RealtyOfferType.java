package com.example.realty_assignment.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "REALTY_OFFER_TYPE")
public class RealtyOfferType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NAME", nullable = false)
    private String name;

    // No-args constructor
    public RealtyOfferType() {
    }

    // All-args constructor
    public RealtyOfferType(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return "RealtyOfferType{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}

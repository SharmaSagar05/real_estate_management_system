package com.example.realty_assignment.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "REALTY_TYPE")
public class RealtyType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NAME", nullable = false)
    private String name;

    // No-args constructor
    public RealtyType() {
    }

    // All-args constructor
    public RealtyType(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Optional: toString method for debugging
    @Override
    public String toString() {
        return "RealtyType{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}

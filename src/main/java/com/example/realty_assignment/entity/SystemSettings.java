package com.example.realty_assignment.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "SYSTEM_SETTINGS")
public class SystemSettings {

    @Id
    @Column(name = "CODE")
    private String code;

    @Column(name = "CAPTION")
    private String caption;

    @Column(name = "VALUE")
    private Double value;

    public SystemSettings() {
    }

    public SystemSettings(String code, String caption, Double value) {
        this.code = code;
        this.caption = caption;
        this.value = value;
    }

    // Getters and setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    @Override
    public String toString() {
        return "SystemSettings{" +
                "code='" + code + '\'' +
                ", caption='" + caption + '\'' +
                ", value=" + value +
                '}';
    }
}

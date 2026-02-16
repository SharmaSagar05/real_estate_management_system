package com.example.realty_assignment.entity;

import com.example.realty_assignment.entity.User;
import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "REALTY")
public class Realty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "TITLE", nullable = false)
    private String title;

    @Column(name = "PRICE_USD", nullable = false)
    private Double priceUsd;

    @Column(name = "AREA", nullable = false)
    private Double area;

    @ManyToOne
    @JoinColumn(name = "TYPE_ID", nullable = false)
    private RealtyType realtyType;  // renamed field

    @ManyToOne
    @JoinColumn(name = "OFFER_TYPE_ID", nullable = false)
    private RealtyOfferType realtyOfferType;  // renamed field

    @ManyToOne
    @JoinColumn(name = "SELLER_ID", referencedColumnName = "USER_ID")
    private User seller;

    @Column(name = "COMMENTS")
    private String comments;

    @Column(name = "COMMISSION_USD")
    private Double commissionUsd;

    @Column(name = "CREATED_ON")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdOn = new Date();

    public Realty() {
    }

    public Realty(Long id, String title, Double priceUsd, Double area,
                  RealtyType realtyType, RealtyOfferType realtyOfferType,
                  String comments, Double commissionUsd, Date createdOn) {
        this.id = id;
        this.title = title;
        this.priceUsd = priceUsd;
        this.area = area;
        this.realtyType = realtyType;
        this.realtyOfferType = realtyOfferType;
        this.comments = comments;
        this.commissionUsd = commissionUsd;
        this.createdOn = createdOn;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getPriceUsd() { return priceUsd; }
    public void setPriceUsd(Double priceUsd) { this.priceUsd = priceUsd; }

    public Double getArea() { return area; }
    public void setArea(Double area) { this.area = area; }

    public RealtyType getRealtyType() { return realtyType; }
    public void setRealtyType(RealtyType realtyType) { this.realtyType = realtyType; }

    public RealtyOfferType getRealtyOfferType() { return realtyOfferType; }
    public void setRealtyOfferType(RealtyOfferType realtyOfferType) { this.realtyOfferType = realtyOfferType; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public Double getCommissionUsd() { return commissionUsd; }
    public void setCommissionUsd(Double commissionUsd) { this.commissionUsd = commissionUsd; }

    public Date getCreatedOn() { return createdOn; }
    public void setCreatedOn(Date createdOn) { this.createdOn = createdOn; }

    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }

    @Override
    public String toString() {
        return "Realty{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", priceUsd=" + priceUsd +
                ", area=" + area +
                ", realtyType=" + realtyType +
                ", realtyOfferType=" + realtyOfferType +
                ", comments='" + comments + '\'' +
                ", commissionUsd=" + commissionUsd +
                ", createdOn=" + createdOn +
                '}';
    }
}


package com.example.realty_assignment.entity;

import jakarta.persistence.*;
import java.util.Date;

import com.example.realty_assignment.entity.Realty;

@Entity
@Table(name = "REALTY_VISITS")
public class RealtyVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "REALTY_ID", nullable = false)
    private Realty realty;

    @Column(name = "VISIT_DATE", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date visitDate;

    @Column(name = "POTENTIAL_CUSTOMER")
    private String potentialCustomer;

    @Column(name = "OWNER")
    private String owner;

    @Column(name = "COMMENTS")
    private String comments;

    public RealtyVisit() {
    }

    public RealtyVisit(Long id, Realty realty, Date visitDate, String potentialCustomer,
                       String owner, String comments) {
        this.id = id;
        this.realty = realty;
        this.visitDate = visitDate;
        this.potentialCustomer = potentialCustomer;
        this.owner = owner;
        this.comments = comments;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Realty getRealty() { return realty; }
    public void setRealty(Realty realty) { this.realty = realty; }

    public Date getVisitDate() { return visitDate; }
    public void setVisitDate(Date visitDate) { this.visitDate = visitDate; }

    public String getPotentialCustomer() { return potentialCustomer; }
    public void setPotentialCustomer(String potentialCustomer) { this.potentialCustomer = potentialCustomer; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    @Override
    public String toString() {
        return "RealtyVisit{" +
                "id=" + id +
                ", realty=" + realty +
                ", visitDate=" + visitDate +
                ", potentialCustomer='" + potentialCustomer + '\'' +
                ", owner='" + owner + '\'' +
                ", comments='" + comments + '\'' +
                '}';
    }
}

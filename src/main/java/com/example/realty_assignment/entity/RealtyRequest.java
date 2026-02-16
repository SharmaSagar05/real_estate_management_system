package com.example.realty_assignment.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "REALTY_REQUEST")
public class RealtyRequest {

    public enum RequestStatus {
        PENDING, APPROVED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "realty_request_seq_gen")
    @SequenceGenerator(name = "realty_request_seq_gen", sequenceName = "REALTY_REQUEST_SEQ", allocationSize = 1)
    @Column(name = "REQUEST_ID")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "REALTY_ID", referencedColumnName = "ID", nullable = false)
    private Realty realty;

    @ManyToOne
    @JoinColumn(name = "BUYER_ID", referencedColumnName = "USER_ID", nullable = false)
    private User buyer;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private RequestStatus status = RequestStatus.PENDING;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REQUEST_DATE", nullable = false)
    private Date requestDate = new Date();

    @Column(name = "REQUEST_TYPE")
    private String requestType;  // VISIT or PURCHASE

    @Column(name = "COMMENTS")
    private String comments;

    public RealtyRequest() {
    }

    public RealtyRequest(Realty realty, User buyer, String requestType, String comments) {
        this.realty = realty;
        this.buyer = buyer;
        this.requestType = requestType;
        this.comments = comments;
        this.status = RequestStatus.PENDING;
        this.requestDate = new Date();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Realty getRealty() {
        return realty;
    }
    public void setRealty(Realty realty) {
        this.realty = realty;
    }

    public User getBuyer() {
        return buyer;
    }
    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public RequestStatus getStatus() {
        return status;
    }
    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Date getRequestDate() {
        return requestDate;
    }
    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public String getRequestType() {
        return requestType;
    }
    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getComments() {
        return comments;
    }
    public void setComments(String comments) {
        this.comments = comments;
    }
}

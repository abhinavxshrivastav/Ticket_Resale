package com.example.ticketresale.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String eventName;
    @Column(nullable = false)
    private double originalPrice;
    @Column(nullable = false)
    private double sellingPrice;
    @Column(nullable = false)
    private String status;  // AVAILABLE, SOLD, CANCELLED
    private String proofFileName;
    private boolean proofVerified=false;

    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    // ---- getters & setters ----

    public Long getId() {
        return id;
    }
    public String getEventName() {
        return eventName;
    }
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    public double getOriginalPrice() {
        return originalPrice;
    }
    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }
    public double getSellingPrice() {
        return sellingPrice;
    }
    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String getProofFileName() {
        return proofFileName;
    }
    public void setProofFileName(String proofFileName) {
        this.proofFileName = proofFileName;
    }
    public boolean isProofVerified() {
        return proofVerified;
    }
    public void setProofVerified(boolean proofVerified) {
        this.proofVerified = proofVerified;
    }
    public User getSeller() {
        return seller;
    }
    public void setSeller(User seller) {
        this.seller = seller;
    }

}

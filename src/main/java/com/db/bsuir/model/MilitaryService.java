package com.db.bsuir.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "militaryservice" , schema = "military_schema")
public class MilitaryService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    private Date endDate;

    private String unitName;
    private String status;

    @OneToOne
    @JoinColumn(name = "conscriptid")
    private Conscript conscript;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Conscript getConscript() {
        return conscript;
    }

    public void setConscript(Conscript conscript) {
        this.conscript = conscript;
    }
}
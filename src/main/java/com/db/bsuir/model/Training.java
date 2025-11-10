package com.db.bsuir.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "training" , schema = "military_schema")
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long trainingid;

    private String courseName;

    @Temporal(TemporalType.DATE)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    private Date endDate;

    private String result;

    @ManyToOne
    @JoinColumn(name = "conscriptid")
    private Conscript conscript;

    // Getters and Setters
    public Long getTrainingid() {
        return trainingid;
    }

    public void setTrainingid(Long id) {
        this.trainingid = id;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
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

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public Conscript getConscript() {
        return conscript;
    }

    public void setConscript(Conscript conscript) {
        this.conscript = conscript;
    }
}
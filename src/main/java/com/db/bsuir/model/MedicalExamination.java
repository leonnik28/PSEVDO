package com.db.bsuir.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "medicalexamination" , schema = "military_schema")
public class MedicalExamination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date examinationDate;

    private String result;
    private String comments;
    private String status;
    private String doctorName;

    @ManyToOne
    @JoinColumn(name = "conscriptid")
    private Conscript conscript;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getExaminationDate() {
        return examinationDate;
    }

    public void setExaminationDate(Date examinationDate) {
        this.examinationDate = examinationDate;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Conscript getConscript() {
        return conscript;
    }

    public void setConscript(Conscript conscript) {
        this.conscript = conscript;
    }
}
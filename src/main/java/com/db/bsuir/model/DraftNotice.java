package com.db.bsuir.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "draftnotice" , schema = "military_schema")
public class DraftNotice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date sendingDate;

    @Temporal(TemporalType.DATE)
    private Date appearanceDate;

    private String status;
    private String comments;
    private String noticeType;

    @ManyToOne
    @JoinColumn(name = "issuingofficer")
    private MilitaryOfficer issuingOfficer;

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

    public Date getSendingDate() {
        return sendingDate;
    }

    public void setSendingDate(Date sendingDate) {
        this.sendingDate = sendingDate;
    }

    public Date getAppearanceDate() {
        return appearanceDate;
    }

    public void setAppearanceDate(Date appearanceDate) {
        this.appearanceDate = appearanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(String noticeType) {
        this.noticeType = noticeType;
    }

    public MilitaryOfficer getIssuingOfficer() {
        return issuingOfficer;
    }

    public void setIssuingOfficer(MilitaryOfficer issuingOfficer) {
        this.issuingOfficer = issuingOfficer;
    }

    public Conscript getConscript() {
        return conscript;
    }

    public void setConscript(Conscript conscript) {
        this.conscript = conscript;
    }
}
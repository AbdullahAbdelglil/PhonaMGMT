package com.example.PhonaBankTool.DeltaSynch.model;

import jakarta.persistence.*;

import java.sql.Date;
import java.time.LocalDateTime;

@Entity
@Table(name= "MW_AUTOMATICENROLLMENT")
public class AutomaticEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "auto_enrollment")
    @SequenceGenerator(name = "auto_enrollment", sequenceName = "mw_seq_automaticenrollment", allocationSize = 1)
    private Long id;

    @Column(name = "CLIENTID")
    private String clientId;

    @Column(name = "CLIENT_ID")
    private String client_Id;

    @Column(name = "ENROLLMENT_ACTION")
    private String enrollmentAction;

    @Column(name = "ENROLLMENT_STATUS")
    private String enrollmentStatus;

    @Column(name = "ENROLLMENT_DATE")
    private LocalDateTime enrollmentDate;

    @Column(name = "ENROLLMENT_REASON")
    private String enrollmentReason;

    @Column(name = "DELTA_USERID")
    private String deltaUserId;

    @Column(name = "DELTA_USERNAME")
    private String deltaUserName;

    public AutomaticEnrollment() {
    }

    public AutomaticEnrollment(Long id, String clientId, String client_Id, String enrollmentAction, String enrollmentStatus, LocalDateTime enrollmentDate, String enrollmentReason, String deltaUserId, String deltaUserName) {
        this.id = id;
        this.clientId = clientId;
        this.client_Id = client_Id;
        this.enrollmentAction = enrollmentAction;
        this.enrollmentStatus = enrollmentStatus;
        this.enrollmentDate = enrollmentDate;
        this.enrollmentReason = enrollmentReason;
        this.deltaUserId = deltaUserId;
        this.deltaUserName = deltaUserName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClient_Id() {
        return client_Id;
    }

    public void setClient_Id(String client_Id) {
        this.client_Id = client_Id;
    }

    public String getEnrollmentAction() {
        return enrollmentAction;
    }

    public void setEnrollmentAction(String enrollmentAction) {
        this.enrollmentAction = enrollmentAction;
    }

    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }

    public void setEnrollmentStatus(String enrollmentStatus) {
        this.enrollmentStatus = enrollmentStatus;
    }

    public LocalDateTime getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDateTime enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getEnrollmentReason() {
        return enrollmentReason;
    }

    public void setEnrollmentReason(String enrollmentReason) {
        this.enrollmentReason = enrollmentReason;
    }

    public String getDeltaUserId() {
        return deltaUserId;
    }

    public void setDeltaUserId(String deltaUserId) {
        this.deltaUserId = deltaUserId;
    }

    public String getDeltaUserName() {
        return deltaUserName;
    }

    public void setDeltaUserName(String deltaUserName) {
        this.deltaUserName = deltaUserName;
    }
}

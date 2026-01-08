package com.example.PhonaBankTool.Audit.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "MW_LOG")
public class MWLog {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_LOG")
    @SequenceGenerator(name = "SEQ_LOG", sequenceName = "mw_seq_log", allocationSize = 1)
    private Long id;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "LOG_DATE")
    private LocalDateTime logDate;

    @Column(name = "INPUTS")
    private String inputs;

    @Column(name = "OUTPUTS")
    private String outputs;

    @Column(name = "LOG_COMMENTS")
    private String comment;

    @Column(name = "FUNCTION_ID")
    private Integer functionId;

    @Column(name = "RESPONSE_CODE")
    private String responseCode;

    @Column(name = "CHANNEL_ID")
    private Integer channelId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDateTime logDate) {
        this.logDate = logDate;
    }

    public String getInputs() {
        return inputs;
    }

    public void setInputs(String inputs) {
        this.inputs = inputs;
    }

    public String getOutputs() {
        return outputs;
    }

    public void setOutputs(String outputs) {
        this.outputs = outputs;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Integer getFunctionId() {
        return functionId;
    }

    public void setFunctionId(Integer functionId) {
        this.functionId = functionId;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public Integer getChannelId() {
        return channelId;
    }

    public void setChannelId(Integer channelId) {
        this.channelId = channelId;
    }
}

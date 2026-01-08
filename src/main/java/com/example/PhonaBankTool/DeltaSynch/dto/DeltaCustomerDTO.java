package com.example.PhonaBankTool.DeltaSynch.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Date;

public class DeltaCustomerDTO {
    private final Logger log = LoggerFactory.getLogger(DeltaCustomerDTO.class);

    private String CustomerID;
    private String name;
    private String mobileNum;
    private String telephoneNum;
    private String email;
    private Boolean staffFlag;
    private Integer branchCode;
    private Date birthDate;
    private String type;
    private String subscriptionID;
    private String serviceID;
    private Boolean activated;
    private Boolean locked;
    private String action;
    private String isStaff;
    private String id;
    private boolean isFieldsHaveErrors = false;
    private String fieldsError;
    private String userID;
    private String userName;
    private String duplicatedMobile;


    public String getCustomerID() {
        return this.CustomerID == null ? "" : this.CustomerID;
    }

    public void setCustomerID(String custID) {
        custID = custID.replaceAll(" ", "");
        if (custID.matches("\\d{10}")) {
            this.CustomerID = custID;
        } else {
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",CustomerID");
            log.info("failed to validate customer ID : " + custID);
        }

    }

    public String getName() {
        return this.name == null ? "" : this.name;
    }

    public void setName(String name) {
        if (name == null) {
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",Name");
        }
        this.name = name;
    }

    public String getMobileNum() {
        return this.mobileNum == null ? "" : this.mobileNum;
    }

    public void setMobileNum(String mobile) {
        log.info("check mobile number integrity for customerID : " + this.CustomerID + "mobile : " + mobile);

        try {
            mobile = mobile.replaceAll("[^\\d]", "");
            if (mobile.length() == 11 && mobile.startsWith("01")) {
                log.info("mobile number is a valid mobile number");
            } else if (mobile.length() != 11) {
                log.info("mobile number should be 11 digits");
                this.setIsFieldsHaveErrors(true);
                this.setFieldsError(",MobileNum");
            } else {
                log.info("mobile number should starts with 01 ");
                this.setIsFieldsHaveErrors(true);
                this.setFieldsError(",MobileNum");
            }

            this.mobileNum = mobile;
        } catch (NullPointerException var3) {
            log.info("no mobile number for customer with customer id : " + this.CustomerID);
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",MobileNum");
        }

    }

    public String getTelephoneNum() {
        return this.telephoneNum == null ? "" : this.telephoneNum;
    }

    public void setTelephoneNum(String telephoneNum) {
        this.telephoneNum = telephoneNum;
    }

    public String getEmail() {
        return this.email == null ? "" : this.email;
    }

    public void setEmail(String email) {
        if (email == null) {
            this.email = "";
        } else {
            this.email = email;
        }

    }

    public Boolean getStaffFlag() {
        return this.staffFlag;
    }

    public void setStaffFlag(Boolean staffFlag) {
        this.staffFlag = staffFlag;
    }

    public Integer getBranchCode() {
        return this.branchCode;
    }

    public void setBranchCode(Integer branchCode) {
        if (branchCode == null) {
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",BranchCode");
        }

        this.branchCode = branchCode;
    }

    public Date getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(Date birthDate) {
        if (birthDate == null) {
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",DOB");
        }

        this.birthDate = birthDate;
    }

    public String getType() {
        return this.type == null ? "" : this.type;
    }

    public void setType(String type) {
        if (type == null) {
            this.type = "";
        } else {
            this.type = type;
        }

    }

    public String getSubscriptionID() {
        return this.subscriptionID == null ? "" : this.subscriptionID;
    }

    public void setSubscriptionID(String subscriptionID) {
        this.subscriptionID = subscriptionID;
    }

    public String getServiceID() {
        return this.serviceID == null ? "" : this.serviceID;
    }

    public void setServiceID(String serviceID) {
        this.serviceID = serviceID;
    }

    public Boolean getActivated() {
        return this.activated;
    }

    public void setActivated(Boolean activated) {
        this.activated = activated;
    }

    public Boolean getLocked() {
        return this.locked;
    }

    public void setLocked(Boolean locked) {
        this.locked = locked;
    }

    public String getAction() {
        return this.action == null ? "" : this.action;
    }

    public void setAction(String act) {
        if (!act.contentEquals(new StringBuffer("S")) && !act.contentEquals(new StringBuffer("U"))) {
            log.info("the action should be S for subscription or U for cancelation, but the current value is: " + act + " for the customerID : " + this.CustomerID);
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",Action");
        } else {
            this.action = act;
        }

    }

    public void isStaff(String isStaff) {
        try {
            if (isStaff.contentEquals(new StringBuffer("N"))) {
                this.isStaff = "0";
            }

            if (isStaff.contentEquals(new StringBuffer("Y"))) {
                this.isStaff = "1";
            }
        } catch (NullPointerException var3) {
            this.setIsFieldsHaveErrors(true);
            this.setFieldsError(",Staff");
        }

    }

    public String getIsStaff() {
        return this.isStaff == null ? "" : this.isStaff;
    }

    public void setID(String id) {
        this.id = id;
    }

    public String getID() {
        return this.id == null ? "" : this.id;
    }

    public void setIsFieldsHaveErrors(boolean b) {
        this.isFieldsHaveErrors = b;
    }

    public boolean getIsFieldsHaveErrors() {
        return this.isFieldsHaveErrors;
    }

    public void setFieldsError(String fieldsError) {
        this.fieldsError = this.fieldsError + fieldsError;
    }

    public String getFieldsError() {
        return this.fieldsError == null ? "" : this.fieldsError;
    }

    public String getUserID() {
        return this.userID == null ? "" : this.userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return this.userName == null ? "" : this.userName;
    }

    public void setDuplicatedMobile(String duplicatedMobile) {
        if (duplicatedMobile != null && duplicatedMobile.length() != 0) {
            this.duplicatedMobile = duplicatedMobile;
            this.fieldsError = this.fieldsError + "duplicate";
            this.isFieldsHaveErrors = true;
            log.info("User with ID :" + this.getCustomerID() + " have a duplicated mobile number");
        }
    }

    public String getDuplicatedMobile() {
        return this.duplicatedMobile == null ? "" : this.duplicatedMobile;
    }

}


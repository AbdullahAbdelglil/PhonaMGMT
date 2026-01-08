package com.example.PhonaBankTool.Common;

public class ApiResponse {
    private Object payload;
    private String message;
    private Integer statusCode;

    public ApiResponse(Object payload, String message, Integer statusCode) {
        this.payload = payload;
        this.message = message;
        this.statusCode = statusCode;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }
}

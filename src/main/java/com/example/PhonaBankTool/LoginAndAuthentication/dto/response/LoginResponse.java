package com.example.PhonaBankTool.LoginAndAuthentication.dto.response;

import com.example.PhonaBankTool.Common.ApiResponse;

public class LoginResponse extends ApiResponse {

    private String token;


    public LoginResponse(Object payload, String message, Integer statusCode) {
        super(payload, message, statusCode);
    }

    public LoginResponse(Object payload, String message, Integer statusCode, String token) {
        super(payload, message, statusCode);
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

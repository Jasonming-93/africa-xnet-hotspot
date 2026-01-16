package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class RegisterRequest {
    @NotNull
    private String userName;

    @NotNull
    private String phoneNumber;

    @NotNull
    private String password;

    @NotNull
    private String confirmPassword;

    @NotNull
    private String smsCode;

    private String inviteCode;
}

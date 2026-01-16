package com.et.hotspot.dto;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class ForgetPwdRequest {
    @NotNull
    private String uniName;

    @NotNull
    private String newPassword;

    @NotNull
    private String confirmPassword;

    @NotNull
    private String smsCode;
}

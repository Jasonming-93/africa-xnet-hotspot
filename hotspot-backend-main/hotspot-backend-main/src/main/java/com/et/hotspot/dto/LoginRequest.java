package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class LoginRequest {
    @NotNull
    private String uniName;

    @NotNull
    private String password;

    private String mac;

    private String ip;
}

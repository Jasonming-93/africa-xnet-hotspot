package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class AdminLoginRequest {
    @NotNull
    private String name;

    @NotNull
    private String password;
}

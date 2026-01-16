package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class ConnectRequest {
    @NotNull
    private String uniName;

    @NotNull
    private String mac;

    @NotNull
    private String ip;

    @NotNull
    private Integer subscriptionId;
}

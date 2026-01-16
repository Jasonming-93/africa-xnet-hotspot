package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@ToString
public class FreeTrialRequest {
    @NotNull
    private String uniName;

    private Integer productId;

    private String mac;

    private String ip;

}

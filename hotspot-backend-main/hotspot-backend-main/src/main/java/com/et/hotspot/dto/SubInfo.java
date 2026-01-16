package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class SubInfo {
    private Integer subscriptionId;

    private Integer productId;

    private String productTitle;

    private String mac;

    private String devices;

    private Date effectiveAt;

    private Date expireAt;
}

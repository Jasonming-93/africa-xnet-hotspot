package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@ToString
public class PayResponse implements Serializable {

    private String userName;

    private String mpesaCode;

    private String mpesaMsg;

    private Integer paymentId;

    private Integer point;

//    private Integer userId;

    private String uniName;

    private Integer freeTrialCount;
}

package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Getter
@Setter
@ToString
public class PayStatusRequest  implements Serializable {
//    private String uniName;

    private Integer paymentId;
}

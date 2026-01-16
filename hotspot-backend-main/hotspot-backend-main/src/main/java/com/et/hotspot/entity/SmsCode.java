package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class SmsCode {
    private Integer id;

    private Integer statusCode;

    private String phoneNumber;

    private String code;

    private String errorMsg;

    private Date expireAt;

    private Date createAt;
}

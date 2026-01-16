package com.et.hotspot.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@ToString
public class PayStatusResponse implements Serializable {

    private Integer status;

    private String msg;

    private Date effectiveAt;

    private Date expireAt;


}

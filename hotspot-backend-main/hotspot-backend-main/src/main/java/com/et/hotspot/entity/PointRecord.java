package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class PointRecord {
    private Integer id;

    private Integer userId;

    private Integer pointType;

    private Integer amount;

    private Date createAt;
}

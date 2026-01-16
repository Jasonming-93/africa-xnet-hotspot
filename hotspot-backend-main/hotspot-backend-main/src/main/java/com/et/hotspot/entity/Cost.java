package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class Cost {

    private Integer id;

    private Integer userId;

    private Integer amount;

    private Integer point;

    private Date createAt;

    private Date updateAt;
}

package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class Reward {
    private Integer id;

    private Integer userId;

    private Integer point;

    private Integer freeTrialCount;

    private Date createAt;
}

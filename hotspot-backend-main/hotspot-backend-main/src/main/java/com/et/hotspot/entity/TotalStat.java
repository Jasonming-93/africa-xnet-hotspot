package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class TotalStat {
    private Integer id;

    private Integer revenue;

    private Integer userCount;

    private Integer subPaidCount;

    private Date createAt;

    private Date updateAt;
}

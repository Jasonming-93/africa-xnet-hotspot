package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class SubStat {
    private Integer id;

    private Date statDate;

    private Integer productId;

    private String productTitle;

    private Integer productFee;

    private Integer revenue;

    private Integer totalCount;

    private Integer initCount;

    private Integer callSuccCount;

    private Integer callFailedCount;

    private Integer paySuccCount;

    private Integer payFailedCount;

    private Integer profileSyncMktFailedCount;

    private Integer loginSyncMktFailedCount;

    private Date createAt;
}

package com.et.hotspot.entity;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class DailyStat {
    private Integer id;

    private Date statDate;

    private Integer revenue = 0;

    private Integer newUserCount = 0;

    private Integer activeUserCountMin = 0;

    private Integer activeUserCountMax = 0;

    private Integer subTotalCount = 0;

    private Integer subInitCount = 0;

    private Integer subCallSuccCount = 0;

    private Integer subCallFailedCount = 0;

    private Integer subPaySuccCount = 0;

    private Integer subPayFailedCount = 0;

    private Integer profileSyncMktFailedCount = 0;

    private Integer loginSyncMktFailedCount = 0;

    private Long rxBitMin = Long.valueOf(0);

    private Long rxBitMax = Long.valueOf(0);

    private Long txBitMin = Long.valueOf(0);

    private Long txBitMax = Long.valueOf(0);

    private Date createAt;
}

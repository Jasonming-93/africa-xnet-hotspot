package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Date;

@Getter
@Setter
@ToString
public class RealtimeStat {
    private Long id;

    private Integer activeUserCount;

    private Long rxBit;

    private Long rxPacket;

    private Long txBit;

    private Long txPacket;

    private Long txQueueDrop;

    private Long fpRxBit;

    private Long fpRxPacket;

    private Long fpTxBit;

    private Long fpTxPacket;

    private Integer apiConnectCount;

    private Date createAt;
}

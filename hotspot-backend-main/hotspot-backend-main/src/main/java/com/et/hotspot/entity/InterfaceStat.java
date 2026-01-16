package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class InterfaceStat {

    private Long id;

    private String name;

    private Long rxByte;

    private Long rxPacket;

    private Long txByte;

    private Long txPacket;

    private Long fpRxByte;

    private Long fpRxPacket;

    private Long fpTxByte;

    private Long fpTxPacket;

    private Long txQueueDrop;

    private Integer running;

    private Date lastLinkUpTime;

    private Date lastLinkDownTime;

    private Integer linkDowns;

    private Integer disabled;

    private Date createAt;

}

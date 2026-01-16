package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SysConfig {
    private Integer id;

    private Integer inviteReward;

    private Integer smsCodeExpireTime;

    private Integer pointKshRate;

    private Double buyReward;

    private Integer useFreeRadius;
}

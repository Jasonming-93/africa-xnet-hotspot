package com.et.hotspot.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RealtimeFilterData {
    private Integer activeUserCountMax;

    private Integer activeUserCountMin;

    private Long rxBitMax;

    private Long rxBitMin;

    private Long txBitMax;

    private Long txBitMin;

}

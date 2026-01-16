package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * (pay_callback)实体类
 *
 * @author makejava
 * @since 2024-11-13 20:14:51
 */
@Getter
@Setter
@ToString
public class PayCallback implements Serializable {
    private static final long serialVersionUID = -80444150711586869L;

    private Integer id;

    private String merchantRequestId;

    private String checkoutRequestId;

    private Integer resultCode;

    private String callbackMetadata;

    private Date createAt;

}


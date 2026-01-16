package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * (Order)实体类
 *
 * @author makejava
 * @since 2024-11-13 20:15:23
 */
@Getter
@Setter
@ToString
public class Subscription implements Serializable {
    private static final long serialVersionUID = -83781138050945616L;

    private Integer id;

    private Integer userId;

    private Integer productId;

    private Integer paymentId;

    private String payPhoneNumber;

    private String mac;

    private String devices;

    private String ip;

    private String ap;

    private Integer status;

    private Integer profileSyncMkt;

    private String profileSyncMktError;

    private Integer profileSyncMktCount;

    private Integer loginSyncMkt;

    private String loginSyncMktError;

    private Integer loginSyncMktCount;

    private Date effectiveAt;

    private Date expireAt;

    private Date loginAt;

    private Date createAt;

    private Date updateAt;
}


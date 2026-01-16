package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.io.Serializable;

/**
 * (Payment)实体类
 *
 * @author makejava
 * @since 2024-11-13 20:16:12
 */
@Getter
@Setter
@ToString
public class Payment implements Serializable {
    private static final long serialVersionUID = 766435602999906592L;

    private Integer id;

    private Integer userId;

    private String phoneNumber;

    private Integer subscriptionId;

    private Integer productId;

    private String responseCode;

    private String errorMsg;

    private Integer amount;

    private Integer point;

    private String merchantRequestId;

    private String checkoutRequestId;

    private String mpesaReceiptNumber;

    private Date transactionDate;

    private Integer status;

    private Integer updateStatusMethod;

    private Integer cbResultCode;

    private String cbAmount;

    private String cbErrorMsg;

    private Date createAt;

    private Date updateAt;
}


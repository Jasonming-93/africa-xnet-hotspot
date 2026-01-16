package com.et.hotspot.dto;

import com.et.hotspot.entity.Subscription;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@ToString
public class UserInfoResponse {
    private Integer id;

    private Integer syncMkt;

    private String syncMktError;

    private Date createAt;

    private Date lastLoginAt;

    private String userName;

    private String inviteCode;

    private Integer point;

    private String phoneNumber;

    private Integer freeTrialCount;

    private String uniName;

    private String token;

    private Integer isRegister;

    private List<SubInfo> subInfoList;
}

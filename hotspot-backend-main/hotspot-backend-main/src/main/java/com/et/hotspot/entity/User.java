package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.io.Serializable;

/**
 * (User)实体类
 *
 * @author makejava
 * @since 2024-11-13 20:16:27
 */
@Getter
@Setter
@ToString
public class User implements Serializable {
    private static final long serialVersionUID = -33927342547061969L;

    private Integer id;

    private String uniName;

    private String userName;

    private String phoneNumber;

    private String password;

    private String email;

    private String address;

    private String inviteCode;

    private String mac;

    private String ip;

    private Integer syncMkt;

    private String syncMktError;

    private Integer syncMktCount;

    private Integer isRegister;

    private  Date lastLoginAt;

    private Date createAt;

    private Date updateAt;
}


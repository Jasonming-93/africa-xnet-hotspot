package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class AdminUser {
    private Integer id;

    private String name;

    private String phoneNumber;

    private Integer roleId;

    private String password;

    private String email;

    private String description;

    private Integer status;

    private Date lastLoginAt;

    private Date createAt;

    private Date updateAt;
}

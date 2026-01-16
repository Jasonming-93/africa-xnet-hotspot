package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@ToString
public class MktConnect  implements Serializable {

    private Integer id;

    private String errorMsg;

    private Date createAt;

}

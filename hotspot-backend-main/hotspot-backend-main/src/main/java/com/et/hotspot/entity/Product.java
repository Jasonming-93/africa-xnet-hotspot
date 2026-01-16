package com.et.hotspot.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.io.Serializable;

/**
 * (Package)实体类
 *
 * @author makejava
 * @since 2024-11-13 20:15:56
 */
@Getter
@Setter
@ToString
public class Product implements Serializable {
    private static final long serialVersionUID = 743526373998017862L;

    private Integer id;

    private String title;

    private String mktName;
    /**
     * 1:time,2:data
     */
    private Integer productType;

    private Integer deviceCount;

    private String quantity;
    /**
     * 1:hour,2:day,3:week,4:month
     */
    private Integer unit;

    private Integer fee;

    private Integer point;

    private Integer isFree;

    private String description;

    private Integer sort;

    /**
     * 1:normal，2:down
     */
    private Integer status;

    private Date createAt;

    private Date updateAt;

}


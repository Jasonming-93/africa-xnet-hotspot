package com.et.radius.entity;

import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author kang
 * @since 2025-02-14
 */
@Getter
@Setter
public class Radgroupreply implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String groupname;

    private String attribute;

    private String op;

    private String value;
}

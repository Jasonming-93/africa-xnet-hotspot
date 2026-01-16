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
public class Radreply implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String username;

    private String attribute;

    private String op;

    private String value;
}

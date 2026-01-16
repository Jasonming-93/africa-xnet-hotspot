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
public class Nas implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String nasname;

    private String shortname;

    private String type;

    private Integer ports;

    private String secret;

    private String server;

    private String community;

    private String description;
}

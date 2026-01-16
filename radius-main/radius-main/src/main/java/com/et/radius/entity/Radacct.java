package com.et.radius.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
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
public class Radacct implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long radacctid;

    private String acctsessionid;

    private String acctuniqueid;

    private String username;

    private String realm;

    private String nasipaddress;

    private String nasportid;

    private String nasporttype;

    private LocalDateTime acctstarttime;

    private LocalDateTime acctupdatetime;

    private LocalDateTime acctstoptime;

    private Integer acctinterval;

    private Integer acctsessiontime;

    private String acctauthentic;

    private String connectinfoStart;

    private String connectinfoStop;

    private Long acctinputoctets;

    private Long acctoutputoctets;

    private String calledstationid;

    private String callingstationid;

    private String acctterminatecause;

    private String servicetype;

    private String framedprotocol;

    private String framedipaddress;

    private String framedipv6address;

    private String framedipv6prefix;

    private String framedinterfaceid;

    private String delegatedipv6prefix;
}

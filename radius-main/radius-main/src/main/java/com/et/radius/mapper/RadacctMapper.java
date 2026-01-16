package com.et.radius.mapper;

import com.et.radius.entity.Radacct;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface RadacctMapper {
    List<Radacct> getByUserName(@Param("userName") String userName, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);
}


package com.et.hotspot.mapper;

import com.et.hotspot.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysConfigMapper {
    SysConfig getSysConfig();

}

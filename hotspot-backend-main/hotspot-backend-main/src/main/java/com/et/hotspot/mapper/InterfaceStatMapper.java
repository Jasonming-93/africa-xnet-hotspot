package com.et.hotspot.mapper;

import com.et.hotspot.entity.InterfaceStat;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InterfaceStatMapper {
    int insert(InterfaceStat interfaceStat);
}

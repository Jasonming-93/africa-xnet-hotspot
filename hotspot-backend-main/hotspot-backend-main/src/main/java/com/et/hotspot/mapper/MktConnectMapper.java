package com.et.hotspot.mapper;

import com.et.hotspot.entity.MktConnect;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MktConnectMapper {

        int insert(MktConnect mktConnect);


}

package com.et.hotspot.mapper;

import com.et.hotspot.entity.TotalStat;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TotalStatMapper {
     TotalStat getTotalStat();

     void updateTotalStat(TotalStat totalStat);
}

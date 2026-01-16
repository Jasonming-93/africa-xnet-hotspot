package com.et.hotspot.mapper;

import com.et.hotspot.dto.RealtimeFilterData;
import com.et.hotspot.entity.DailyStat;
import com.et.hotspot.entity.RealtimeStat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface RealtimeStatMapper {

    int insert(RealtimeStat realtimeStat);

    RealtimeFilterData filterRealtimeStat(@Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    List<RealtimeStat> getRealtimeStatList(@Param("beginAt") Date beginAt, @Param("endAt") Date endAt);
}

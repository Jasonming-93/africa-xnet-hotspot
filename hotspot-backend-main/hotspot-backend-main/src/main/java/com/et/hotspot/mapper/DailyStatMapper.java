package com.et.hotspot.mapper;

import com.et.hotspot.entity.DailyStat;
import com.et.hotspot.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface DailyStatMapper {
    int insert(DailyStat dailyStat);

    List<DailyStat> getDailyStatList(@Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    DailyStat getDailyStatByStatDate(Date statDate);

    void deleteByStatDate(Date statDate);
}

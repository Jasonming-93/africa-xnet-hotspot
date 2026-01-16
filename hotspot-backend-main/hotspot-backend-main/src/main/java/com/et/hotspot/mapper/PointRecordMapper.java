package com.et.hotspot.mapper;

import com.et.hotspot.entity.PointRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointRecordMapper {
    int insert(PointRecord pointRecord);
}

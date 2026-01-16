package com.et.hotspot.mapper;

import com.et.hotspot.entity.SubStat;
import com.et.hotspot.entity.Subscription;
import org.apache.ibatis.annotations.Mapper;

import java.util.Date;

@Mapper
public interface SubStatMapper {

    int insert(SubStat subStat);

    void deleteByStatDate(Date statDate);
}

package com.et.hotspot.mapper;

import com.et.hotspot.entity.Cost;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CostMapper {
    int insert(Cost cost);

    void update(Cost cost);

    Cost getCostByUserId(Integer userId);
}

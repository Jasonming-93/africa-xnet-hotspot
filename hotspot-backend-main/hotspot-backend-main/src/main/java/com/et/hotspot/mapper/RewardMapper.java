package com.et.hotspot.mapper;

import com.et.hotspot.entity.Reward;
import com.et.hotspot.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RewardMapper {
    int insert(Reward reward);

    Reward getRewardByUserId(Integer userId);

    void update(Reward reward);
}

package com.et.hotspot.mapper;

import com.et.hotspot.entity.InviteRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InviteRecordMapper {
    int insert(InviteRecord inviteRecord);
}

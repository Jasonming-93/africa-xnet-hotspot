package com.et.radius.mapper;

import com.et.radius.entity.Radreply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RadreplyMapper {
    void deleteRadReply(@Param("userName") String userName, @Param("attribute") String attribute);

    int insert(Radreply radreply);
}

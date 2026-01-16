package com.et.radius.mapper;

import com.et.radius.entity.Radusergroup;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author kang
 * @since 2025-02-14
 */
@Mapper
public interface RadusergroupMapper {
    int insert(Radusergroup radusergroup);

    void deleteRadUserGroup(String userName);
}

package com.et.radius.mapper;

import com.et.radius.entity.Radcheck;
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
public interface RadcheckMapper {
    int insert(Radcheck radcheck);

    Radcheck getByUserName(String userName);
}

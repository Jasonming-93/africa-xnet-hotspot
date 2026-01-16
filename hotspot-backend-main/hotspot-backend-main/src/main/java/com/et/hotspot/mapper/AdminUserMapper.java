package com.et.hotspot.mapper;

import com.et.hotspot.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface AdminUserMapper {
    AdminUser getAdminUserByName(String name);

    AdminUser getByNameAndPassword(@Param("name") String name, @Param("password") String password);

}

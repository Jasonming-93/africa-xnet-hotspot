package com.et.hotspot.mapper;

import com.et.hotspot.entity.SmsCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

@Mapper
public interface SmsCodeMapper {
    SmsCode getByCode(@Param("code") String code, @Param("createAt") Date createAt);

    int insert(SmsCode smsCode);
}

package com.et.hotspot.mapper;

import com.et.hotspot.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface UserMapper {
//    @Select("SELECT * FROM USER WHERE ID = 1")
    User getUserById(Integer id);

    User getUserByUniName(String uniName);

    User getUserByInviteCode(String inviteCode);

    User getByUniNameAndPwd(@Param("uniName") String uniName, @Param("password") String password);

    int insert(User user);

    int insertSelective(User user);

    void updateSyncMkt(User user);

    void update(User user);

    List<User> getSyncMktFailed(Date create);

    int getNewUserCount(@Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    List<User> getUserList(@Param("userName") String userName, @Param("phoneNumber") String phoneNumber, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);
}

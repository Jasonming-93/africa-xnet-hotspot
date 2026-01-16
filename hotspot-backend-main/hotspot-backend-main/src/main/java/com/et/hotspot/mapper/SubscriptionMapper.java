package com.et.hotspot.mapper;

import com.et.hotspot.entity.Subscription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface SubscriptionMapper {
    int insert(Subscription subscription);

    int insertSelective(Subscription subscription);

    void updateAfterPay(Subscription subscription);

    void updateMacAndIp(Subscription subscription);

    Subscription getSubscriptionById(Integer id);

    List<Subscription> getEffectiveSubByUserId(@Param("userId") Integer userId, @Param("expireAt") Date expireAt);

    List<Subscription> getProfileSyncMktFailed(Date createAt);

    List<Subscription> getLoginSyncMktFailed(Date createAt);

    int countSubscriptionByCond(@Param("productId") Integer productId, @Param("status") Integer status, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    int countProfileSyncFailed(@Param("productId") Integer productId, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    int countLoginSyncFailed(@Param("productId") Integer productId, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    List<Subscription> getProfileNoSyncMkt(Date createAt, Date updateAt);

    List<Subscription> getLoginNoSyncMkt(Date createAt, Date updateAt);

    List<Subscription> getExpireSubList(@Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    List<Subscription> getSyncMktErrorByCond(@Param("receiptNumber") String receiptNumber, @Param("productId") Integer productId, @Param("phoneNumber") String phoneNumber, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);
}

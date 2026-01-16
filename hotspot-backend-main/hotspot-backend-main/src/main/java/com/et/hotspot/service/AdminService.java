package com.et.hotspot.service;

import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.*;
import com.et.hotspot.entity.*;
import com.github.pagehelper.PageInfo;

public interface AdminService {

    PageInfo dailyStatList(DailyStatListRequest request);

    PageInfo realtimeStatList(RealtimeStatListRequest request);

    AdminLoginResponse login(AdminLoginRequest request) throws HotspotException;

    TotalStat totalStat();

    PageInfo paymentList(PaymentListRequest request);

    PageInfo userList(UserListRequest request);

    PaymentExtInfoResponse paymentExtInfo(PaymentExtInfoRequest request);

    void updateFreeTrial(UpdateFreeTrailRequest request) throws HotspotException;

    PageInfo syncMktErrorList(SyncMktErrorListRequest request);

    SubscriptionExtInfoResponse subscriptionExtInfo(SubscriptionExtInfoRequest request);
}

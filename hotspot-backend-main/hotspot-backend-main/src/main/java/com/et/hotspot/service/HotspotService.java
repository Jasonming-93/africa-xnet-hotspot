package com.et.hotspot.service;

import com.alibaba.fastjson.JSONObject;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.*;
import com.et.hotspot.entity.Product;
import me.legrange.mikrotik.ApiConnectionException;
import me.legrange.mikrotik.MikrotikApiException;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

public interface HotspotService {

    List<Product> getPackageList();

    PayResponse pay(PayRequest request) throws HotspotException, IOException, ApiConnectionException;

    void payCallBack(String request) throws ParseException, HotspotException, MikrotikApiException;

    PayStatusResponse payStatus(PayStatusRequest request);

    JSONObject mpesaQuery(String checkoutRequestId) throws IOException, HotspotException;

    List<Map<String, String>> mikrotikCmd(String command) throws HotspotException, ApiConnectionException;

    void sendSmsCode(SendSmsCodeRequest request) throws HotspotException, IOException;

    void forgetPassword(ForgetPwdRequest request) throws HotspotException;

    UserInfoResponse login(LoginRequest request) throws HotspotException;

    UserInfoResponse refreshUserInfo(RefreshUserInfoRequest request) throws HotspotException;

    UserInfoResponse register(RegisterRequest request) throws HotspotException;

    FreeTrialResponse freeTrial(FreeTrialRequest request) throws HotspotException, ApiConnectionException;

    void delMktExpireUser(DelMktExpireUserRequest request) throws HotspotException, ApiConnectionException;

    void connect(ConnectRequest request) throws HotspotException, ApiConnectionException;

}

package com.et.hotspot.service.impl;

import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.*;
import com.et.hotspot.entity.*;
import com.et.hotspot.mapper.*;
import com.et.hotspot.service.AdminService;
import com.et.hotspot.utils.JwtUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.mysql.cj.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {
    private static final Logger log = LoggerFactory.getLogger(AdminServiceImpl.class);

    //    1.获取每日统计接口，根据时间参数
//    2.获取实时数据接口，根据时间参数
//    3.获取用户列表
//    4.获取支付列表，根据号码，receipt code查询，根据payment查询订购表里同步mkt的情况
//    5.到Mpesa查询是否支付成功
//    6.获取总用户，收入接口
//    7.管理员登录
    @Autowired
    private DailyStatMapper dailyStatMapper;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private TotalStatMapper totalStatMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private RealtimeStatMapper realtimeStatMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RewardMapper rewardMapper;

    @Override
    public PaymentExtInfoResponse paymentExtInfo(PaymentExtInfoRequest request) {
        PaymentExtInfoResponse paymentExtInfoResponse = new PaymentExtInfoResponse();
        Payment payment = paymentMapper.getPaymentById(request.getPaymentId());
        Subscription subscription = subscriptionMapper.getSubscriptionById(payment.getSubscriptionId());
        paymentExtInfoResponse.setUser(userMapper.getUserById(subscription.getUserId()));
        paymentExtInfoResponse.setProduct(productMapper.getProductById(subscription.getProductId()));
        paymentExtInfoResponse.setSubscription(subscription);

        return paymentExtInfoResponse;
    }

    @Override
    public PageInfo userList(UserListRequest request) {
        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<User> userList = userMapper.getUserList(request.getUserName(), request.getPhoneNumber(), request.getBeginAt(), request.getEndAt());
        PageInfo pageInfo = new PageInfo<>(userList);

        List<UserInfoResponse> userInfoResponseList = new ArrayList<>();
        for (User user : userList) {
            UserInfoResponse userInfoResponse = new UserInfoResponse();
            Reward reward = rewardMapper.getRewardByUserId(user.getId());
            userInfoResponse.setId(user.getId());
            userInfoResponse.setUserName(user.getUserName());
            userInfoResponse.setUniName(user.getUniName());
            userInfoResponse.setPhoneNumber(user.getPhoneNumber());
            userInfoResponse.setInviteCode(user.getInviteCode());
            userInfoResponse.setIsRegister(user.getIsRegister());
            userInfoResponse.setSyncMkt(user.getSyncMkt());
            userInfoResponse.setSyncMktError(user.getSyncMktError());
            userInfoResponse.setLastLoginAt(user.getLastLoginAt());
            userInfoResponse.setCreateAt(user.getCreateAt());
            if (null != reward){
                userInfoResponse.setPoint(reward.getPoint());
                userInfoResponse.setFreeTrialCount(reward.getFreeTrialCount());
            }
            userInfoResponseList.add(userInfoResponse);
        }
        pageInfo.setList(userInfoResponseList);
//        PageInfo<UserInfoResponse> pageInfo = new PageInfo<UserInfoResponse>(userInfoResponseList);
        return pageInfo;
    }


    @Override
    public PageInfo paymentList(PaymentListRequest request) {
        if (!StringUtils.isNullOrEmpty(request.getPhoneNumber())) {
            String phoneNumber = request.getPhoneNumber();
            phoneNumber = "254" + phoneNumber.substring(1);
            request.setPhoneNumber(phoneNumber);
        }
        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<Payment> paymentList = paymentMapper.getPaymentByCond(request.getReceiptNumber(), request.getProductId(), request.getStatus(), request.getPhoneNumber(), request.getBeginAt(), request.getEndAt());
        PageInfo<Payment> pageInfo = new PageInfo<Payment>(paymentList);
        log.debug("pageInfo:{}", pageInfo);
        return pageInfo;
    }

    @Override
    public PageInfo dailyStatList(DailyStatListRequest request) {
//        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<DailyStat> dailyStatList = dailyStatMapper.getDailyStatList(request.getBeginAt(), request.getEndAt());
        PageInfo<DailyStat> pageInfo = new PageInfo<DailyStat>(dailyStatList);
        return pageInfo;
    }

    @Override
    public PageInfo realtimeStatList(RealtimeStatListRequest request) {
//        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<RealtimeStat> realtimeStatList = realtimeStatMapper.getRealtimeStatList(request.getBeginAt(), request.getEndAt());
        PageInfo<RealtimeStat> pageInfo = new PageInfo<RealtimeStat>(realtimeStatList);
        return pageInfo;
    }

    @Override
    public AdminLoginResponse login(AdminLoginRequest request) throws HotspotException {
        log.debug("admin login request:{}", request);
        AdminUser adminUser = adminUserMapper.getByNameAndPassword(request.getName(), request.getPassword());
        AdminLoginResponse adminLoginResponse = new AdminLoginResponse();

        if (null == adminUser) {
            throw new HotspotException(ErrorCode.USERNAME_OR_PASSWORD_IS_INCORRECT);
        } else {
            adminLoginResponse.setToken(JwtUtils.genToken(adminUser.getName(), Constants.ADMIN_TOKEN_EXPIRE_TIME));
            adminLoginResponse.setExpiration(14400);//4 hours
            adminLoginResponse.setName(adminUser.getName());
        }
        log.debug("adminLoginResponse:{}", adminLoginResponse);
        return adminLoginResponse;
    }

    @Override
    public TotalStat totalStat() {
        return totalStatMapper.getTotalStat();
    }

    @Override
    public void updateFreeTrial(UpdateFreeTrailRequest request) throws HotspotException {
        Reward reward = rewardMapper.getRewardByUserId(request.getUserId());
        if (null == reward){
            throw new HotspotException(ErrorCode.NO_REWARD_RECORD);
        }
        reward.setFreeTrialCount(request.getFreeTrialCount());
        rewardMapper.update(reward);
    }

    @Override
    public PageInfo syncMktErrorList(SyncMktErrorListRequest request) {
        if (!StringUtils.isNullOrEmpty(request.getPhoneNumber())) {
            String phoneNumber = request.getPhoneNumber();
            phoneNumber = "254" + phoneNumber.substring(1);
            request.setPhoneNumber(phoneNumber);
        }
        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<Subscription> subscriptionList = subscriptionMapper.getSyncMktErrorByCond(request.getReceiptNumber(), request.getProductId(), request.getPhoneNumber(), request.getBeginAt(), request.getEndAt());
        PageInfo<Subscription> pageInfo = new PageInfo<Subscription>(subscriptionList);
        log.debug("pageInfo:{}", pageInfo);
        return pageInfo;
    }

    @Override
    public SubscriptionExtInfoResponse subscriptionExtInfo(SubscriptionExtInfoRequest request) {
        SubscriptionExtInfoResponse subscriptionExtInfoResponse = new SubscriptionExtInfoResponse();
        Subscription subscription = subscriptionMapper.getSubscriptionById(request.getSubscriptionId());
        subscriptionExtInfoResponse.setUser(userMapper.getUserById(subscription.getUserId()));
        subscriptionExtInfoResponse.setProduct(productMapper.getProductById(subscription.getProductId()));
        return subscriptionExtInfoResponse;
    }

}

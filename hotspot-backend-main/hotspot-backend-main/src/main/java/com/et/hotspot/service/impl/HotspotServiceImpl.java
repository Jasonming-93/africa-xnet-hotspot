package com.et.hotspot.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.common.Utils;
import com.et.hotspot.dto.*;
import com.et.hotspot.entity.*;
import com.et.hotspot.mapper.*;
import com.et.hotspot.service.HotspotService;
import com.et.hotspot.service.MikrotikService;
import com.et.hotspot.service.RadiusService;
import com.et.hotspot.utils.JwtUtils;
import com.mysql.cj.util.StringUtils;
import io.jsonwebtoken.Claims;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.ApiConnectionException;
import me.legrange.mikrotik.MikrotikApiException;
import okhttp3.*;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

@Service
public class HotspotServiceImpl implements HotspotService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private PayCallbackMapper payCallbackMapper;

    @Autowired
    private CostMapper costMapper;

    @Autowired
    private MktConnectMapper mktConnectMapper;

    @Autowired
    private MikrotikService mikrotikService;

    @Autowired
    private RewardMapper rewardMapper;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Autowired
    private PointRecordMapper pointRecordMapper;

    @Autowired
    private SmsCodeMapper smsCodeMapper;

    @Autowired
    private InviteRecordMapper inviteRecordMapper;

    @Autowired
    private Environment env;

    @Autowired
    private RadiusService radiusService;

    private static final Logger log = LoggerFactory.getLogger(HotspotServiceImpl.class);

    @Override
    public void connect(ConnectRequest request) throws HotspotException, ApiConnectionException {
        log.debug("connect begin");
        User user = userMapper.getUserByUniName(request.getUniName());
        if (null == user) {
            throw new HotspotException(ErrorCode.USER_NOT_EXIST);
        }
        List<Subscription> subscriptionList = subscriptionMapper.getEffectiveSubByUserId(user.getId(), new Date());
        Subscription existSubscription = null;
        for (Subscription subscription : subscriptionList){
            if (request.getSubscriptionId().equals(subscription.getId())){
                existSubscription = subscription;
                break;
            }
        }
        if (null != existSubscription){
            ApiConnection con = null;
            Product product = productMapper.getProductById(existSubscription.getProductId());
            try {
                con = mikrotikService.getApiConnection();
                SysConfig sysConfig = sysConfigMapper.getSysConfig();
                if (Constants.YES.equals(sysConfig.getUseFreeRadius())) {
                    if (!Constants.YES.equals(user.getSyncMkt())){
                        radiusService.syncUser2Radius(user);
                    }
                    if (!Constants.YES.equals(existSubscription.getProfileSyncMkt())){
                        radiusService.syncUserProduct2Radius(user, product, existSubscription);
                    }
                } else {
                    if (!Constants.YES.equals(user.getSyncMkt())){
                        mikrotikService.syncUser2Mkt(user, con);
                    }
                    if (!Constants.YES.equals(existSubscription.getProfileSyncMkt())){
                        mikrotikService.syncUserProfile2Mkt(user, product, con, existSubscription);
                    }
                }
                mikrotikService.syncUserLogin2Mkt(user, existSubscription, request.getMac(), request.getIp(), con);
            } catch (HotspotException hotspotException) {
                log.error("hotspot exception:{}", hotspotException);
                throw hotspotException;
            } finally {
                subscriptionMapper.updateAfterPay(existSubscription);
                if (null != con) {
                    con.close();
                }
            }
        }
        else  {
            throw new HotspotException(ErrorCode.PACKAGE_NOT_EXIST);
        }
        log.debug("connect end");
    }

    @Override
    public FreeTrialResponse freeTrial(FreeTrialRequest request) throws HotspotException, ApiConnectionException {
        Product product = productMapper.getProductById(request.getProductId());
        User user = null;
        if (!StringUtils.isNullOrEmpty(request.getUniName())) {
            user = userMapper.getUserByUniName(request.getUniName());
        }
        if (null == user) {
            throw new HotspotException(ErrorCode.USER_NOT_EXIST);
        }
        FreeTrialResponse freeTrialResponse = new FreeTrialResponse();
        Subscription subscription;
        Reward reward = rewardMapper.getRewardByUserId(user.getId());
        if (Constants.NUMBER_ZERO.equals(product.getFee())) {
            log.debug("product fee is 0");
            if (null != reward && reward.getFreeTrialCount() > Constants.NUMBER_ZERO) {
                reward.setFreeTrialCount(reward.getFreeTrialCount() - 1);
                rewardMapper.update(reward);
                freeTrialResponse.setFreeTrialCount(reward.getFreeTrialCount());
                subscription = genSubscription(user.getId(), request, Constants.SUBSCRIPTION_STATUS_SUCC);
                genPayment(user.getId(), "", subscription.getId(), product.getId(), Constants.NUMBER_ZERO, Constants.NUMBER_ZERO, Constants.MPESA_PAY_STATUS_PAY_SUCC);
            } else {
                throw new HotspotException(ErrorCode.NO_FREE_TRIAL);
            }
        } else {
            throw new HotspotException(ErrorCode.PLEASE_SELECT_FREE_PACKAGE);
        }
        syncMkt(user, product, subscription);
        return freeTrialResponse;
    }

    @Override
    public void sendSmsCode(SendSmsCodeRequest request) throws HotspotException, IOException {
        String code = genSmsCode();
        String message = "Your verification code is " + code + ".Valid for 10 minutes. ";
        List<NameValuePair> params = new ArrayList<NameValuePair>();
        params.add(new BasicNameValuePair("apiClientID", "1127"));
        params.add(new BasicNameValuePair("key", "mRFLt5d5BzkaO1l"));
        params.add(new BasicNameValuePair("secret", "WK5dhiQwq9jvIQ3ZccKCwmI5BJI1er"));
        params.add(new BasicNameValuePair("txtMessage", message));
        params.add(new BasicNameValuePair("MSISDN", request.getPhoneNumber()));
        params.add(new BasicNameValuePair("serviceID", "5850"));
        String url = "http://167.172.14.50:4002/v1/send-sms";
        HttpPost httppost = new HttpPost(url);
        httppost.setHeader("Content-Type", "application/x-www-form-urlencoded;");
        HttpResponse response = null;
        String result = "";
        try {
            httppost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
            HttpClient httpClient = HttpClientBuilder.create().build();
            response = httpClient.execute(httppost);
            HttpEntity httpEntity = response.getEntity();
            result = EntityUtils.toString(httpEntity);
        } catch (IOException e) {
            throw new HotspotException(ErrorCode.SEND_SMSCODE_FAILED);
        }
        JSONObject resultJson = JSON.parseObject(result);
        SysConfig sysConfig = sysConfigMapper.getSysConfig();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireAt = now.plusMinutes(sysConfig.getSmsCodeExpireTime());
        ZoneId zoneId = ZoneId.systemDefault();
        Date expireAtDate = Date.from(expireAt.atZone(zoneId).toInstant());

        SmsCode smsCode = new SmsCode();
        smsCode.setStatusCode(Integer.valueOf(resultJson.getString("status")));
        smsCode.setPhoneNumber(request.getPhoneNumber());
        smsCode.setCode(code);
        smsCode.setErrorMsg(resultJson.getString("error"));
        smsCode.setExpireAt(expireAtDate);
        smsCode.setCreateAt(new Date());
        smsCodeMapper.insert(smsCode);
    }

//    public void sendSmsCode(SendSmsCodeRequest request) throws HotspotException {
//        AfricasTalking.initialize(Constants.AFRICAS_TALKING_USERNAME, Constants.AFRICAS_TALKING_APIKEY);
//        SmsService sms = AfricasTalking.getService(AfricasTalking.SERVICE_SMS);
//        String code = genSmsCode();
//        String message = "Your verification code is " + code + ".Valid for 10 minutes. ";
//        List<Recipient> response = null;
//        String[] recipients = {"+254" + request.getPhoneNumber().substring(1)};
//        try {
//            response = sms.send(message, Constants.AFRICAS_TALKING_SENDER, recipients, true);
//        } catch (IOException e) {
//            throw new HotspotException(ErrorCode.SEND_SMSCODE_FAILED);
//        }
//        SysConfig sysConfig = sysConfigMapper.getSysConfig();
//        LocalDateTime now = LocalDateTime.now();
//        LocalDateTime expireAt = now.plusMinutes(sysConfig.getSmsCodeExpireTime());
//        ZoneId zoneId = ZoneId.systemDefault();
//        Date expireAtDate = Date.from(expireAt.atZone(zoneId).toInstant());
//
//        for (Recipient recipient : response) {
//            SmsCode smsCode = new SmsCode();
//            smsCode.setStatusCode(recipient.statusCode);
//            smsCode.setPhoneNumber(recipient.number);
//            smsCode.setCode(code);
//            smsCode.setExpireAt(expireAtDate);
//            smsCode.setCreateAt(new Date());
//            smsCodeMapper.insert(smsCode);
//        }
//
//    }

    @Override
    public void forgetPassword(ForgetPwdRequest request) throws HotspotException {
        User user = userMapper.getUserByUniName(request.getUniName());
        if (null == user) {
            throw new HotspotException(ErrorCode.USER_NOT_EXIST);
        }
        checkForgetPwdParams(request);
        user.setPassword(DigestUtils.md5Hex(request.getNewPassword()));
        userMapper.update(user);
    }

    private void checkForgetPwdParams(ForgetPwdRequest request) throws HotspotException {
        checkPassword(request.getNewPassword(), request.getConfirmPassword());
        checkSmsCode(request.getSmsCode());
    }

    private String genSmsCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    @Override
    public UserInfoResponse login(LoginRequest request) throws HotspotException {
        User user = userMapper.getByUniNameAndPwd(request.getUniName(), DigestUtils.md5Hex(request.getPassword()));
        if (null == user) {
            throw new HotspotException(ErrorCode.PHONE_NUMBER_OR_PASSWORD_IS_INCORRECT);
        }
//        Subscription subscription = subscriptionMapper.getEffectiveSubByUserId(user.getId(), new Date());
//        if (null != subscription) {
//            if (!StringUtils.isNullOrEmpty(request.getMac()) && !request.getMac().equals(subscription.getMac())) {
//                subscription.setMac(request.getMac());
//            }
//            if (!StringUtils.isNullOrEmpty(request.getIp()) && !request.getIp().equals(subscription.getIp())) {
//                subscription.setIp(request.getIp());
//            }
//            subscriptionMapper.updateMacAndIp(subscription);
//            ApiConnection con = mikrotikService.getApiConnection();
//            mikrotikService.syncUserLogin2Mkt(user, subscription, con);
//        }
        Reward reward = rewardMapper.getRewardByUserId(user.getId());

        String token = JwtUtils.genToken(user.getUniName(), Constants.USER_TOKEN_EXPIRE_TIME);

        List<Subscription> subscriptionList =  subscriptionMapper.getEffectiveSubByUserId(user.getId(), new Date());
        List<SubInfo> subInfoList = convert2SubInfoList(subscriptionList);
        return buildUserInfoResponse(user, reward, token, subInfoList);
    }

    private @NotNull List<SubInfo> convert2SubInfoList(List<Subscription> subscriptionList) {
        List<SubInfo> subInfoList = new ArrayList<>();
        for (Subscription subscription : subscriptionList) {
            SubInfo subInfo = new SubInfo();
            subInfo.setSubscriptionId(subscription.getId());
            subInfo.setMac(subscription.getMac());
            subInfo.setDevices(subscription.getDevices());
            subInfo.setEffectiveAt(subscription.getEffectiveAt());
            subInfo.setExpireAt(subscription.getExpireAt());
            Product product = productMapper.getProductById(subscription.getProductId());
            if (null != product){
                subInfo.setProductId(product.getId());
                subInfo.setProductTitle(product.getTitle());
            }
            subInfoList.add(subInfo);
        }
        return subInfoList;
    }

    public UserInfoResponse refreshUserInfo(RefreshUserInfoRequest request) throws HotspotException {
        Claims claims = JwtUtils.parseToken(request.getToken());
        User user = userMapper.getUserByUniName(claims.getSubject());
        if (null == user || JwtUtils.isTokenExpired(claims)) {
            throw new HotspotException(ErrorCode.INVALID_TOKEN);
        }
        Reward reward = rewardMapper.getRewardByUserId(user.getId());
        String token = JwtUtils.genToken(user.getUniName(), Constants.USER_TOKEN_EXPIRE_TIME);
        List<Subscription> subscriptionList =  subscriptionMapper.getEffectiveSubByUserId(user.getId(), new Date());
        List<SubInfo> subInfoList = convert2SubInfoList(subscriptionList);
        return buildUserInfoResponse(user, reward, token, subInfoList);
    }

    private UserInfoResponse buildUserInfoResponse(User user, Reward reward, String token, List<SubInfo> subscriptionList) {
        UserInfoResponse userInfoResponse = new UserInfoResponse();
        userInfoResponse.setUniName(user.getUniName());
        userInfoResponse.setUserName(user.getUserName());
        userInfoResponse.setPhoneNumber(user.getPhoneNumber());
        userInfoResponse.setInviteCode(user.getInviteCode());
        userInfoResponse.setPoint(reward.getPoint());
        userInfoResponse.setFreeTrialCount(reward.getFreeTrialCount());
        userInfoResponse.setToken(token);
        userInfoResponse.setIsRegister(user.getIsRegister());
        userInfoResponse.setSubInfoList(subscriptionList);
        return userInfoResponse;
    }

    @Transactional
    public UserInfoResponse register(RegisterRequest request) throws HotspotException {
        checkRegisterParams(request);
        String inviteCode = getInviteCode();
        User user = genUser(request, inviteCode);
        Reward reward = genReward(user);
        if (!StringUtils.isNullOrEmpty(request.getInviteCode())) {
            User rewardUser = userMapper.getUserByInviteCode(request.getInviteCode());
            SysConfig sysConfig = sysConfigMapper.getSysConfig();
            Reward inviterReward = rewardMapper.getRewardByUserId(rewardUser.getId());
            inviterReward.setPoint(inviterReward.getPoint() + sysConfig.getInviteReward());
            rewardMapper.update(inviterReward);
            insertPointRecord(rewardUser.getId(), Constants.POINT_TYPE_INVITE, sysConfig.getInviteReward());
            insertInviteRecord(rewardUser, user);
        }
        String token = JwtUtils.genToken(user.getUniName(), Constants.USER_TOKEN_EXPIRE_TIME);
        return buildUserInfoResponse(user, reward, token, null);
    }

    private void insertInviteRecord(User rewardUser, User user) {
        InviteRecord inviteRecord = new InviteRecord();
        inviteRecord.setUserId(rewardUser.getId());
        inviteRecord.setInviteUserId(user.getId());
        inviteRecord.setCreateAt(new Date());
        inviteRecordMapper.insert(inviteRecord);
    }

    private void checkRegisterParams(RegisterRequest request) throws HotspotException {
        User userAlready = userMapper.getUserByUniName(request.getPhoneNumber());
        if (null != userAlready) {
            throw new HotspotException(ErrorCode.USER_ALREADY_EXIST);
        }
        checkPassword(request.getPassword(), request.getConfirmPassword());
        checkSmsCode(request.getSmsCode());
        checkInviteCode(request);
    }

    private void checkInviteCode(RegisterRequest request) throws HotspotException {
        if (!StringUtils.isNullOrEmpty(request.getInviteCode())) {
            User rewardUser = userMapper.getUserByInviteCode(request.getInviteCode());
            if (null == rewardUser) {
                throw new HotspotException(ErrorCode.INVITE_CODE_IS_ERROR);
            }
        }
    }

    private void checkSmsCode(String code) throws HotspotException {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneDayBefore = now.minusDays(1);
        ZoneId zoneId = ZoneId.systemDefault();
        Date oneDayBeforeDate = Date.from(oneDayBefore.atZone(zoneId).toInstant());
        SmsCode smsCode = smsCodeMapper.getByCode(code, oneDayBeforeDate);

        if (null == smsCode) {
            throw new HotspotException(ErrorCode.SMS_CODE_ERROR);
        } else if (smsCode.getExpireAt().before(new Date())) {
            throw new HotspotException(ErrorCode.SMS_CODE_EXPIRE);
        }
    }

    private static void checkPassword(String password, String confirmPassword) throws HotspotException {
        if (StringUtils.isNullOrEmpty(password) || !password.equals(confirmPassword)) {
            throw new HotspotException(ErrorCode.PASSWORD_NOT_MATCH);
        }
    }

    private String getInviteCode() {
        User userAlready;
        String inviteCode;
        while (true) {
            inviteCode = genInviteCode();
            userAlready = userMapper.getUserByInviteCode(inviteCode);
            if (null == userAlready) {
                break;
            }
        }
        return inviteCode;
    }

    private Reward genReward(User user) {
        Reward reward = new Reward();
        reward.setUserId(user.getId());
        reward.setPoint(Constants.NUMBER_ZERO);
        reward.setFreeTrialCount(Constants.USER_FREE_TRIAL_COUNT);
        reward.setCreateAt(new Date());
        rewardMapper.insert(reward);
        return reward;
    }

    private User genUser(RegisterRequest request, String inviteCode) {
        User user = new User();
        user.setUserName(request.getUserName());
        user.setUniName(request.getPhoneNumber());
        user.setPassword(DigestUtils.md5Hex(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setInviteCode(inviteCode);
        user.setIsRegister(Constants.USER_IS_REGISTER_YES);
        user.setCreateAt(new Date());
        userMapper.insertSelective(user);
        return user;
    }

    private String genInviteCode() {
        StringBuilder inviteCode = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 6; i++) {
            int index = random.nextInt(Constants.CHARS.length());
            inviteCode.append(Constants.CHARS.charAt(index));
        }

        return inviteCode.toString();
    }


    @Override
    public List<Product> getPackageList() {
        return productMapper.getDisplayProduct();
    }


    //  用户使用积分
//  积分不够，则积分和钱一起付，积分要在Mpesa回调函数中扣除，并增加赠送积分
//  积分够用，则只需直接扣积分，不需要到mpesa，也不需要callback，直接同步Mkt
//  如果是免费体验的package，则也不用到Mpesa，前端界面显示扣除积分按钮置灰
    @Override
    public PayResponse pay(PayRequest request) throws HotspotException, IOException, ApiConnectionException {
        Product product = productMapper.getProductById(request.getProductId());
        User user = getUser(request);
        String payPhoneNumber = "";
        if (!StringUtils.isNullOrEmpty(request.getPhoneNumber())) {
            payPhoneNumber = Constants.COUNTRY_CODE + request.getPhoneNumber().substring(1);
        }
        PayResponse payResponse = new PayResponse();
        Subscription subscription;
        Payment payment;
        Boolean syncMktDirectly = false;
        Reward reward = rewardMapper.getRewardByUserId(user.getId());
        if (Constants.NUMBER_ZERO.equals(product.getFee())) {
            log.debug("product fee is 0");
            if (null != reward && reward.getFreeTrialCount() > Constants.NUMBER_ZERO) {
                reward.setFreeTrialCount(reward.getFreeTrialCount() - 1);
                rewardMapper.update(reward);
                payResponse.setFreeTrialCount(reward.getFreeTrialCount());
                subscription = genSubscription(user.getId(), request, Constants.SUBSCRIPTION_STATUS_SUCC);
                payment = genPayment(user.getId(), payPhoneNumber, subscription.getId(), product.getId(), Constants.NUMBER_ZERO, Constants.NUMBER_ZERO, Constants.MPESA_PAY_STATUS_PAY_SUCC);
                syncMktDirectly = true;
            } else {
                throw new HotspotException(ErrorCode.NO_FREE_TRIAL);
            }
        } else {
            SysConfig sysConfig = sysConfigMapper.getSysConfig();
            if (null == request.getIsUsePoint() || Constants.NUMBER_ZERO.equals(request.getIsUsePoint()) || null == reward) {
                log.debug("normal pay without point");
                //正常支付流程
                subscription = genSubscription(user.getId(), request, Constants.SUBSCRIPTION_STATUS_INIT);
                payment = genPayment(user.getId(), payPhoneNumber, subscription.getId(), product.getId(), product.getFee(), Constants.NUMBER_ZERO, Constants.MPESA_PAY_STATUS_INIT);
                JSONObject mpesaResponse = mpesaRequest(payPhoneNumber, product.getFee(), product.getTitle());
                //需要调用Mpesa的是在Mpesa回调中更新用户的消费cost表，和reward表
                updateAfterMpesaPayment(mpesaResponse, payment, payResponse);
            } else {
                Integer pointMoney = Integer.valueOf((int) Math.floorDiv(reward.getPoint(), sysConfig.getPointKshRate()));
                if (pointMoney >= product.getFee()) {
                    log.debug("pay with point");
                    Integer costPoint = product.getFee() * sysConfig.getPointKshRate();
                    reward.setPoint(reward.getPoint() - costPoint);
                    rewardMapper.update(reward);
                    payResponse.setPoint(reward.getPoint());
                    insertPointRecord(reward.getUserId(), Constants.POINT_TYPE_CONSUME, costPoint);
                    subscription = genSubscription(user.getId(), request, Constants.SUBSCRIPTION_STATUS_SUCC);
                    payment = genPayment(user.getId(), payPhoneNumber, subscription.getId(), product.getId(), Constants.NUMBER_ZERO, costPoint, Constants.MPESA_PAY_STATUS_PAY_SUCC);
                    updateCost(payment);
                    syncMktDirectly = true;
                } else {
                    log.debug("pay with point and money");
                    //计算新的金额走付款流程
                    Integer amount = product.getFee() - pointMoney;
                    Integer costPoint = pointMoney * sysConfig.getPointKshRate();
                    subscription = genSubscription(user.getId(), request, Constants.SUBSCRIPTION_STATUS_INIT);
                    payment = genPayment(user.getId(), payPhoneNumber, subscription.getId(), product.getId(), amount, costPoint, Constants.MPESA_PAY_STATUS_INIT);
                    JSONObject mpesaResponse = mpesaRequest(payPhoneNumber, amount, product.getTitle());
                    updateAfterMpesaPayment(mpesaResponse, payment, payResponse);
                    //涉及到Mpesa支付的，积分和cost在回调中处理
                }
            }
        }
        if (syncMktDirectly) {
            syncMkt(user, product, subscription);
        }
        payResponse.setUserName(user.getUserName());
        payResponse.setUniName(user.getUniName());
        payResponse.setPaymentId(payment.getId());
        return payResponse;
    }

    private void insertPointRecord(Integer userId, Integer pointType, Integer amount) {
        PointRecord pointRecord = new PointRecord();
        pointRecord.setUserId(userId);
        pointRecord.setPointType(pointType);
        pointRecord.setAmount(amount);
        pointRecord.setCreateAt(new Date());
        pointRecordMapper.insert(pointRecord);
    }

    private User getUser(PayRequest request) {
        User user = null;
        if (!StringUtils.isNullOrEmpty(request.getUniName())) {
            user = userMapper.getUserByUniName(request.getUniName());
        }
        if (null == user) {
            user = autoRegisterUser(request);
        } else {
            updateUserMacAndIp(request, user);
        }
        return user;
    }

    private void syncMkt(User user, Product product, Subscription subscription) throws HotspotException, ApiConnectionException {
        ApiConnection con = null;
        try {
            con = mikrotikService.getApiConnection();
            SysConfig sysConfig = sysConfigMapper.getSysConfig();
            if (Constants.YES.equals(sysConfig.getUseFreeRadius())) {
                radiusService.syncUser2Radius(user);
                radiusService.syncUserProduct2Radius(user, product, subscription);
            } else {
                mikrotikService.syncUser2Mkt(user, con);
                mikrotikService.syncUserProfile2Mkt(user, product, con, subscription);
            }
            mikrotikService.syncUserLogin2Mkt(user, subscription, null, null, con);
        } catch (HotspotException hotspotException) {
            log.error("hotspot exception:{}", hotspotException);
            throw hotspotException;
        } finally {
            subscriptionMapper.updateAfterPay(subscription);
            if (null != con) {
                con.close();
            }
        }
    }

    private void updateUserMacAndIp(PayRequest request, User user) {
        log.debug("updateUserMacAndIp begin ");
        if (!StringUtils.isNullOrEmpty(request.getMac())) {
            if (!request.getMac().equals(user.getMac())) {
                user.setMac(request.getMac());
            }
        }
        if (!StringUtils.isNullOrEmpty(request.getIp())) {
            if (!request.getIp().equals(user.getIp())) {
                user.setIp(request.getIp());
            }
        }
        user.setLastLoginAt(new Date());
        userMapper.update(user);
        log.debug("updateUserMacAndIp end ");
    }

    private void updateAfterMpesaPayment(JSONObject mpesaResponse, Payment payment, PayResponse payResponse) {
        log.debug("update payment begin.");
        log.debug("Mpesa response:{}", mpesaResponse);
        if (null != mpesaResponse.get(Constants.MPESA_RETURN_RESPONSE_CODE)) {
            payment.setResponseCode(mpesaResponse.getString(Constants.MPESA_RETURN_RESPONSE_CODE));
            if (Constants.MPESA_RETURN_CODE_SUCC.equals(mpesaResponse.getInteger(Constants.MPESA_RETURN_RESPONSE_CODE))) {
                payment.setStatus(Constants.MPESA_PAY_STATUS_CALL_SUCC);
            } else {
                payment.setStatus(Constants.MPESA_PAY_STATUS_CALL_FAIL);
            }
            payResponse.setMpesaCode((mpesaResponse.getString(Constants.MPESA_RETURN_RESPONSE_CODE)));
            payResponse.setMpesaMsg(mpesaResponse.getString(Constants.MPESA_RETURN_RESPONSE_DESC));
        } else {
            payment.setResponseCode(mpesaResponse.getString(Constants.MPESA_RETURN_ERROR_CODE));
            payment.setStatus(Constants.MPESA_PAY_STATUS_CALL_FAIL);
            payment.setErrorMsg(Utils.subString(mpesaResponse.getString(Constants.MPESA_RETURN_ERROR_MSG), Constants.MYSQL_VARCHAR_SIZE_250));
            payResponse.setMpesaCode(mpesaResponse.getString(Constants.MPESA_RETURN_ERROR_CODE));
            payResponse.setMpesaMsg(mpesaResponse.getString(Constants.MPESA_RETURN_ERROR_MSG));
        }
        if (null != mpesaResponse.get(Constants.MPESA_RETURN_MERCHANT_REQUEST_ID)) {
            payment.setMerchantRequestId(mpesaResponse.get(Constants.MPESA_RETURN_MERCHANT_REQUEST_ID).toString());
        }
        if (null != mpesaResponse.get(Constants.MPESA_RETURN_CHECKOUT_REQUEST_ID)) {
            payment.setCheckoutRequestId(mpesaResponse.get(Constants.MPESA_RETURN_CHECKOUT_REQUEST_ID).toString());
        }
        paymentMapper.updateAfterPay(payment);
        log.debug("update payment end.");
    }

    private User autoRegisterUser(PayRequest request) {
        log.debug("user register begin");
        User user = new User();
        String uniName = DigestUtils.md5Hex(request.getPhoneNumber() + new Date());
        user.setUniName(uniName);
        Random random = new Random();
        int randomUserName = 100000 + random.nextInt(900000);
        user.setUserName("ETNET" + String.valueOf(randomUserName));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(DigestUtils.md5Hex(request.getPhoneNumber()));
//        user.setToken(token);
        user.setSyncMkt(Constants.USER_SYNCMKT_NO);
        user.setMac(request.getMac());
        user.setIp(request.getIp());
        user.setSyncMktCount(Constants.NUMBER_ZERO);
        user.setIsRegister(Constants.USER_IS_REGISTER_NO);
        user.setCreateAt(new Date());
        userMapper.insertSelective(user);
        log.debug("user register end");
        return user;
    }

    private Subscription genSubscription(Integer userId, FreeTrialRequest request, Integer status) {
        log.debug("gen subscription begin");
        Subscription subscription = new Subscription();
        subscription.setUserId(userId);
        subscription.setProductId(request.getProductId());
        subscription.setMac(request.getMac());
        subscription.setIp(request.getIp());
        subscription.setStatus(status);
        subscription.setProfileSyncMktCount(Constants.NUMBER_ZERO);
        subscription.setLoginSyncMktCount(Constants.NUMBER_ZERO);
        subscription.setCreateAt(new Date());
        subscriptionMapper.insertSelective(subscription);
        log.debug("gen subscription end");
        return subscription;
    }

    private Subscription genSubscription(Integer userId, PayRequest request, Integer status) {
        log.debug("gen subscription begin");
        Subscription subscription = new Subscription();
        subscription.setUserId(userId);
        subscription.setProductId(request.getProductId());
        subscription.setPayPhoneNumber(request.getPhoneNumber());
        subscription.setMac(request.getMac());
        subscription.setIp(request.getIp());
        subscription.setStatus(status);
        subscription.setProfileSyncMktCount(Constants.NUMBER_ZERO);
        subscription.setLoginSyncMktCount(Constants.NUMBER_ZERO);
//        subscription.setSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_INIT);
        subscription.setCreateAt(new Date());
        subscriptionMapper.insertSelective(subscription);
        log.debug("gen subscription end");
        return subscription;
    }


    private JSONObject mpesaRequest(String phoneNumber, Integer amount, String productTitle) throws HotspotException, IOException {
        log.debug("mpesa request begin");
        if (StringUtils.isNullOrEmpty(phoneNumber)) {
            throw new HotspotException(ErrorCode.PLEASE_INPUT_PHONE_NUMBER);
        }
        RequestBody body = buildPaymentRequestBody(amount, phoneNumber, productTitle);
        Request request_post = new Request.Builder()
                .url(env.getProperty("mpesa.host") + Constants.MPESA_PAY_REQUEST_URL)
                .method(Constants.HTTP_METHOD_POST, body)
                .addHeader(Constants.HTTP_HEADER_CONTENTTYPE, Constants.HTTP_HEADER_CONTENTTYPE_JSON)
                .addHeader(Constants.HTTP_HEADER_AUTHORIZATION, Constants.HTTP_HEADER_AUTH_MPESA_PAY_REQUEST + getMpesaAccessToken())
                .build();
        log.debug("mpesa pay request params:{}", request_post);
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        Response paymentResponse = null;
        try {
            paymentResponse = client.newCall(request_post).execute();
        } catch (IOException e) {
            throw new HotspotException(ErrorCode.MPESA_PAY_REQUEST_FAILED, e);
        }
        JSONObject mpesaResponse = JSONObject.parseObject(paymentResponse.body().string());
        log.debug("mpesa request end", mpesaResponse.toString());
        return mpesaResponse;
    }

    private Payment genPayment(Integer userId, String phoneNumber, Integer subscriptionId, Integer productId, Integer amount, Integer point, Integer status) {
        log.debug("gen payment begin");
        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setPhoneNumber(phoneNumber);
        payment.setSubscriptionId(subscriptionId);
        payment.setProductId(productId);
        payment.setAmount(amount);
        payment.setPoint(point);
        payment.setStatus(status);
        payment.setCreateAt(new Date());
        paymentMapper.insertSelective(payment);
        log.debug("gen payment end");
        return payment;
    }

    //phoneNumber::: "254798789709"
    private RequestBody buildPaymentRequestBody(Integer amount, String phoneNumber, String productTitle) {
        log.debug("build payment request body begin");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMssHHmmss");
        String timeStamp = sdf.format(new Date());
        String password = env.getProperty("mpesa.shortcode") + env.getProperty("mpesa.pass.key") + timeStamp;
        log.debug("password before encode:{}", password);
        String passwordEncode = Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8));
        log.debug("password encode:{}", passwordEncode);
        JSONObject requestJson = new JSONObject();
        requestJson.put("BusinessShortCode", env.getProperty("mpesa.shortcode"));
        requestJson.put("Password", passwordEncode);
        requestJson.put("Timestamp", timeStamp);
        requestJson.put("TransactionType", Constants.MPESA_TRANSACTION_TYPE);
        requestJson.put("Amount", String.valueOf(amount));
        requestJson.put("PartyA", phoneNumber);
        requestJson.put("PartyB", env.getProperty("mpesa.shortcode"));
        requestJson.put("PhoneNumber", phoneNumber);
        requestJson.put("CallBackURL", env.getProperty("mpesa.callback.url"));
        requestJson.put("AccountReference", Constants.MPESA_ACCOUNT_REFERENCE);
        requestJson.put("TransactionDesc", productTitle);
        log.debug("payment request body:{}", requestJson);
        RequestBody requestBody = RequestBody.create(MediaType.parse(Constants.HTTP_HEADER_CONTENTTYPE_JSON), requestJson.toString());
        return requestBody;
    }

    private String getMpesaAccessToken() throws HotspotException, IOException {
        log.debug("get mpesa access token begin");
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        String auth = env.getProperty("mpesa.consumer.key") + ":" + env.getProperty("mpesa.consumer.secret");
        String auth_encode = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        log.debug("auth encode:{}", auth_encode);
        Request request = new Request.Builder()
                .url(env.getProperty("mpesa.host") + Constants.MPESA_TOKEN_RUL)
                .method(Constants.HTTP_METHOD_GET, null)
                .addHeader(Constants.HTTP_HEADER_AUTHORIZATION, Constants.HTTP_HEADER_AUTH_MPESA_ACCESSTOKEN + auth_encode)
                .build();
        log.debug("get mpesa access token request params:{}", request);
        Response accessTokenRsponse = null;
        try {
            accessTokenRsponse = client.newCall(request).execute();
        } catch (IOException e) {
            throw new HotspotException(ErrorCode.GET_MPESA_ACCESSTOKEN_FAILED, e);
        }
        JSONObject responseJson = JSONObject.parseObject(accessTokenRsponse.body().string());
        log.debug("mpesa responseJson:{}", responseJson.toString());
        String accessToken = responseJson.get("access_token").toString();
        log.debug("mpesa access token:{}", accessToken);
        return accessToken;
    }

    @Override
    public void payCallBack(String request) throws ParseException, HotspotException, MikrotikApiException {
        log.debug("mpesa callback begin");
        log.debug("request:{}", request);
        JSONObject stkJson = JSONObject.parseObject(request).getJSONObject("Body").getJSONObject(Constants.MPESA_CALLBACK_STK);
        Integer alreadyCount = payCallbackMapper.countByCheckoutRequestId(stkJson.getString(Constants.MPESA_CALLBACK_CHECKOUT_REQUEST_ID));
        log.debug("already have payCallback count:{}", alreadyCount);
        if (alreadyCount > 0) {
            return;
        }
        genPayCallback(stkJson);
        Payment payment = paymentMapper.getPaymentByCheckoutRequestId(stkJson.getString(Constants.MPESA_CALLBACK_CHECKOUT_REQUEST_ID));
        log.debug("query payment:{}", payment);
        if (null != payment) {
            if (Constants.PAYMENT_UPDATE_STATUS_METHOD_INIT.equals(payment.getUpdateStatusMethod())) {
                User user = userMapper.getUserById(payment.getUserId());
                log.debug("user:{}", user);
                Subscription subscription = subscriptionMapper.getSubscriptionById(payment.getSubscriptionId());
                updatePayment4Callback(payment, stkJson, subscription);
                if (Constants.MPESA_PAY_STATUS_PAY_SUCC.equals(payment.getStatus())) {
                    Product product = productMapper.getProductById(payment.getProductId());
                    syncMkt(user, product, subscription);
                }

            } else if (Constants.PAYMENT_UPDATE_STATUS_METHOD_MPESA_QUERY.equals(payment.getUpdateStatusMethod())) {
//                User user = userMapper.getUserById(payment.getUserId());
//                log.debug("user:{}", user);
//                Subscription subscription = subscriptionMapper.getSubscriptionById(payment.getSubscriptionId());
//                updatePayment4Callback(payment, stkJson, subscription);
//                ApiConnection con = getApiConnection(subscription);
//                syncUser2Mkt(user, con, subscription);
//                Product product = productMapper.getProductById(payment.getProductId());
//                syncUserProfile2Mkt(user, product, con, subscription);
//                syncUserLogin2Mkt(user, subscription, con);
//                updateSubscription4Callback(subscription, product);
            }

        }
        log.debug("mpesa callback end");
    }


    private void updatePayment4Callback(Payment payment, JSONObject stkJson, Subscription subscription) throws ParseException {
        log.debug("updatePayment4Callback begin");
        payment.setCbResultCode(stkJson.getInteger(Constants.MPESA_CALLBACK_RESULT_CODE));
        if (Constants.MPESA_RETURN_CODE_SUCC.equals(stkJson.getInteger(Constants.MPESA_CALLBACK_RESULT_CODE))) {
            updateCost(payment);
            updateReward(payment);
            payment.setStatus(Constants.MPESA_PAY_STATUS_PAY_SUCC);
            subscription.setStatus(Constants.SUBSCRIPTION_STATUS_SUCC);
            JSONArray itemArray = stkJson.getJSONObject(Constants.MPESA_CALLBACK_METADATA).getJSONArray("Item");
            log.debug("itemArray:{}", itemArray);
            for (Object item : itemArray) {
                JSONObject itemJson = (JSONObject) item;
                if (Constants.MPESA_CALLBACK_AMOUNT.equals(itemJson.getString("Name"))) {
                    payment.setCbAmount(itemJson.getString("Value"));
                }
                if (Constants.MPESA_CALLBACK_RECEIPTNUMBER.equals(itemJson.getString("Name"))) {
                    payment.setMpesaReceiptNumber(itemJson.getString("Value"));
                }
                if (Constants.MPESA_CALLBACK_TRANSACTIONDATE.equals(itemJson.getString("Name"))) {
                    SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT_YYYYMMDDHHMMSS);
                    payment.setTransactionDate(sdf.parse(itemJson.getString("Value")));
                }
            }
        } else {
            payment.setStatus(Constants.MPESA_PAY_STATUS_PAY_FAIL);
            payment.setCbErrorMsg(Utils.subString(stkJson.getString(Constants.MPESA_CALLBACK_RESULT_DESC), Constants.MYSQL_VARCHAR_SIZE_250));
            subscription.setStatus(Constants.SUBSCRIPTION_STATUS_FAIL);
        }
        payment.setUpdateStatusMethod(Constants.PAYMENT_UPDATE_STATUS_METHOD_CALLBACK);
        log.debug("payment:{}", payment);
        paymentMapper.updateCallback(payment);
        log.debug("updatePayment4Callback end");
    }

    private void updateReward(Payment payment) {
        Reward reward = rewardMapper.getRewardByUserId(payment.getUserId());
        if (null != reward) {
            //积分规则：付先令了则累积积分，消费了积分则要扣除
            SysConfig sysConfig = sysConfigMapper.getSysConfig();
            Integer pointReward = (int) Math.ceil(payment.getAmount() * sysConfig.getBuyReward());
            reward.setPoint(reward.getPoint() + pointReward - payment.getPoint());
            rewardMapper.update(reward);

            if (payment.getAmount() > Constants.NUMBER_ZERO) {
                insertPointRecord(payment.getUserId(), Constants.POINT_TYPE_BUY_REWARD, pointReward);
            }
            if (payment.getPoint() > Constants.NUMBER_ZERO) {
                insertPointRecord(payment.getUserId(), Constants.POINT_TYPE_CONSUME, payment.getPoint());
            }
        }
    }

    private void updateCost(Payment payment) {
        Cost cost = costMapper.getCostByUserId(payment.getUserId());
        if (null == cost) {
            cost = new Cost();
            cost.setUserId(payment.getUserId());
            cost.setAmount(payment.getAmount());
            cost.setPoint(payment.getPoint());
            cost.setCreateAt(new Date());
            costMapper.insert(cost);
        } else {
            cost.setAmount(cost.getAmount() + payment.getAmount());
            cost.setPoint(cost.getPoint() + payment.getPoint());
            costMapper.update(cost);
        }
    }

    private void genPayCallback(JSONObject stkJson) {
        PayCallback payCallback = new PayCallback();
        payCallback.setMerchantRequestId(stkJson.getString(Constants.MPESA_CALLBACK_MERCHANT_REQUEST_ID));
        payCallback.setCheckoutRequestId(stkJson.getString(Constants.MPESA_CALLBACK_CHECKOUT_REQUEST_ID));
        payCallback.setResultCode(stkJson.getInteger(Constants.MPESA_CALLBACK_RESULT_CODE));
        payCallback.setCallbackMetadata(Utils.subString(stkJson.getString(Constants.MPESA_CALLBACK_METADATA), Constants.MYSQL_VARCHAR_SIZE_990));
        payCallback.setCreateAt(new Date());
        payCallbackMapper.insert(payCallback);
    }

    @Override
    public PayStatusResponse payStatus(PayStatusRequest request) {
        log.debug("payStatus begin.");
        PayStatusResponse payStatusResponse = new PayStatusResponse();
        Payment payment = paymentMapper.getPaymentById(request.getPaymentId());
        if (Constants.MPESA_PAY_STATUS_PAY_SUCC.equals(payment.getStatus())) {
            Subscription subscription = subscriptionMapper.getSubscriptionById(payment.getSubscriptionId());
            if (null != subscription) {
                if (Constants.SUBSCRIPTION_SYNCMKT_SUCC.equals(subscription.getProfileSyncMkt()) && Constants.SUBSCRIPTION_SYNCMKT_SUCC.equals(subscription.getLoginSyncMkt())) {
                    payStatusResponse.setStatus(Constants.API_PAYSTATUS_ALL_SUCC);
                } else {
                    payStatusResponse.setStatus(Constants.API_PAYSTATUS_SYNCMKT_FAIL);
                    payStatusResponse.setMsg(Constants.API_PAYSTATUS_SYNCMKT_FAIL_MSG);
                }
                payStatusResponse.setEffectiveAt(subscription.getEffectiveAt());
                payStatusResponse.setExpireAt(subscription.getExpireAt());
            } else {
                payStatusResponse.setStatus(Constants.API_PAYSTATUS_PAY_SUCC_NO_SUBDATA);
                payStatusResponse.setMsg(Constants.API_PAYSTATUS_PAY_SUCC_NO_SUBDATA_MSG);
            }

        } else if (Constants.MPESA_PAY_STATUS_PAY_FAIL.equals(payment.getStatus())) {
            payStatusResponse.setStatus(Constants.API_PAYSTATUS_PAY_FAIL);
            payStatusResponse.setMsg(payment.getCbErrorMsg());
        } else {
            payStatusResponse.setStatus(Constants.API_PAYSTATUS_NO_CALLBACK);
            payStatusResponse.setMsg(Constants.API_PAYSTATUS_NO_CALLBACK_MSG);
        }
        log.debug("payStatusResponse:{}", payStatusResponse);
        log.debug("payStatus end.");
        return payStatusResponse;
    }


    @Override
    public JSONObject mpesaQuery(String checkoutRequestId) throws IOException, HotspotException {

        RequestBody body = buildQueryRequestBody(checkoutRequestId);
        log.debug("mpesa query request:{}", body);
        Request request_post = new Request.Builder()
                .url(env.getProperty("mpesa.host") + Constants.MPESA_QUERY_URL)
                .method(Constants.HTTP_METHOD_POST, body)
                .addHeader(Constants.HTTP_HEADER_CONTENTTYPE, Constants.HTTP_HEADER_CONTENTTYPE_JSON)
                .addHeader(Constants.HTTP_HEADER_AUTHORIZATION, Constants.HTTP_HEADER_AUTH_MPESA_PAY_REQUEST + getMpesaAccessToken())
                .build();
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        Response queryResponse = null;
        try {
            queryResponse = client.newCall(request_post).execute();
        } catch (IOException e) {
            log.error("call Mpesa error:{}", queryResponse.toString());
            throw new HotspotException(ErrorCode.MPESA_PAY_REQUEST_FAILED, e);
        }
//        log.debug("mpesaQuery queryResponse：{}", queryResponse);
//        JSONObject mpesaResponse = JSONObject.parseObject(queryResponse.toString());
//        log.debug("mpesaQuery mpesaResponse：{}", mpesaResponse);
        JSONObject mpesaResponse = JSONObject.parseObject(queryResponse.body().string());
        log.debug("mpesaQuery mpesaResponse：{}", mpesaResponse);
        log.debug("mpesaQuery end");
        return mpesaResponse;
    }

    private RequestBody buildQueryRequestBody(String checkoutRequestId) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMssHHmmss");
        String timeStamp = sdf.format(new Date());
        String password = env.getProperty("mpesa.shortcode") + env.getProperty("mpesa.pass.key") + timeStamp;
        String passwordEncode = Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8));
        log.debug("password encode:{}", passwordEncode);
        JSONObject requestJson = new JSONObject();
        requestJson.put("BusinessShortCode", URLEncoder.encode(env.getProperty("mpesa.shortcode"), StandardCharsets.UTF_8));
        requestJson.put("Password", URLEncoder.encode(passwordEncode, StandardCharsets.UTF_8));
        requestJson.put("Timestamp", URLEncoder.encode(timeStamp, StandardCharsets.UTF_8));
        requestJson.put("CheckoutRequestID", checkoutRequestId);
        log.debug("mpesa query request body:{}", requestJson);
        RequestBody requestBody = RequestBody.create(MediaType.parse(Constants.HTTP_HEADER_CONTENTTYPE_JSON), requestJson.toString());

        return requestBody;
    }

    @Override
    public List<Map<String, String>> mikrotikCmd(String command) throws HotspotException, ApiConnectionException {
        log.debug("mikrotikCmd begin");
        ApiConnection con = mikrotikService.getApiConnection();
        List<Map<String, String>> mktResponse = null;
        try {
            mktResponse = con.execute(command);
            log.debug("mikrotik response:{}", mktResponse);
        } catch (MikrotikApiException e) {
            log.error("mkt exception:{}", e);
            throw new HotspotException(ErrorCode.MKT_ADD_USER_FAILED, e);
        } finally {
            if (null != con) {
                con.close();
            }
        }
        if (null != mktResponse) {
            for (Map<String, String> map : mktResponse) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
//                    System.out.println("Key:" + entry.getKey() + "===Value:" + entry.getValue());
                    log.debug("mikrotik response entry:{}", entry);
                }
            }
        }
        log.debug("mikrotikCmd end");
        return mktResponse;
    }

    @Override
    public void delMktExpireUser(DelMktExpireUserRequest request) throws HotspotException, ApiConnectionException {
        log.debug("begin delMktExpireUser");
        Date beginAt = null;
        Date endAt = null;
        if (null != request) {
            beginAt = request.getBeginAt();
            endAt = request.getEndAt();
        } else {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime twentyMinsBefore = now.minusMinutes(10);
            ZoneId zoneId = ZoneId.systemDefault();
            beginAt = Date.from(twentyMinsBefore.atZone(zoneId).toInstant());
            endAt = Date.from(now.atZone(zoneId).toInstant());
        }

        List<Subscription> expireSubList = subscriptionMapper.getExpireSubList(beginAt, endAt);
        ApiConnection con = mikrotikService.getApiConnection();
        User user = null;
        try {
            for (Subscription subscription : expireSubList) {
                user = userMapper.getUserById(subscription.getUserId());
                log.debug("user:{}", user.toString());
                List<Map<String, String>> activeResults = con.execute("/ip/hotspot/active/print where user=" + user.getUniName());

                if (!activeResults.isEmpty()) {
                    // 获取用户的 .id
                    String userId = activeResults.get(0).get(".id");
                    // 第二步: 删除指定 ID 的用户
                    String removeActiveCmd = "/ip/hotspot/active/remove .id=" + userId;
                    con.execute(removeActiveCmd);
                    log.debug("delete active user {} success.", user.getUniName());
                }
                // 查找指定用户的 Cookie ID
                List<Map<String, String>> cookieResults = con.execute("/ip/hotspot/cookie/print where user=" + user.getUniName());

                if (!cookieResults.isEmpty()) {
                    String cookieId = cookieResults.get(0).get(".id");
                    String removeCookieCmd = "/ip/hotspot/cookie/remove .id=" + cookieId;
                    // 删除指定 Cookie
                    con.execute(removeCookieCmd);
                    log.debug("delete cookie {} success.", user.getUniName());
                }
            }
        } catch (MikrotikApiException e) {
            log.error("mkt exception:{}", e);
            throw new HotspotException(ErrorCode.MKT_DEL_USER_FAILED, e);
        } finally {
            if (null != con) {
                con.close();
            }
        }

        log.debug("end delMktExpireUser");
    }
}

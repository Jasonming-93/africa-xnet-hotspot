package com.et.hotspot.service.impl;

import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.common.Utils;
import com.et.hotspot.entity.MktConnect;
import com.et.hotspot.entity.Product;
import com.et.hotspot.entity.Subscription;
import com.et.hotspot.entity.User;
import com.et.hotspot.mapper.*;
import com.et.hotspot.service.MikrotikService;
import com.mysql.cj.util.StringUtils;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.MikrotikApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class MikrotikServiceImpl implements MikrotikService {

    private static final Logger log = LoggerFactory.getLogger(MikrotikServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private MktConnectMapper mktConnectMapper;

    @Autowired
    private Environment env;


    @Override
    public void syncUserLogin2Mkt(User user, Subscription subscription, String mac, String ip, ApiConnection con) throws HotspotException {
        log.debug("syncUserLogin2Mkt begin");

        String connect_mac;
        String connect_ip;
        if (!StringUtils.isNullOrEmpty(mac)) {
            connect_mac = mac;
        } else {
            connect_mac = subscription.getMac();
        }
        if (!StringUtils.isNullOrEmpty(ip)) {
            connect_ip = ip;
        } else {
            connect_ip = subscription.getIp();
        }
        String userLoginCommand = Constants.MKT_USER_LOGIN_URL + " user=" + user.getUniName() + " password=" + env.getProperty("mkt.user.password");
        if (!StringUtils.isNullOrEmpty(connect_mac)) {
            userLoginCommand = userLoginCommand + " mac-address=" + connect_mac;
        }
        if (!StringUtils.isNullOrEmpty(connect_ip)) {
            userLoginCommand = userLoginCommand + " ip=" + connect_ip;
        }
        List<Map<String, String>> userLoginResponse = null;
        try {
            userLoginResponse = con.execute(userLoginCommand);
            log.debug("user login response :{}", userLoginResponse);
        } catch (MikrotikApiException e) {
            subscription.setLoginSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_FAIL);
            subscription.setLoginSyncMktError(Utils.subString(e.getMessage(), Constants.MYSQL_VARCHAR_SIZE_250));
            subscription.setLoginSyncMktCount(subscription.getLoginSyncMktCount() + 1);
            log.error("sync login 2 mkt exception:{}", e);
            throw new HotspotException(ErrorCode.MKT_USER_LOGIN_FAILED, e);
        }
        subscription.setLoginSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_SUCC);
        subscription.setLoginAt(new Date());
        log.debug("syncUserLogin2Mkt end");
    }

    @Override
    public void syncUserProfile2Mkt(User user, Product product, ApiConnection con, Subscription subscription) throws HotspotException {
        log.debug("syncUserProfile2Mkt begin");
        String addUserProfileCommand = Constants.MKT_ADD_USER_PROFILE_URL + " user=" + user.getUniName() + " profile=" + product.getMktName();

        List<Map<String, String>> setProfileResponse = null; //php
        try {
            setProfileResponse = con.execute(addUserProfileCommand);
            log.debug("add user profile response :{}", setProfileResponse);
        } catch (MikrotikApiException e) {
            subscription.setProfileSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_FAIL);
            subscription.setProfileSyncMktError(Utils.subString(e.getMessage(), Constants.MYSQL_VARCHAR_SIZE_250));
            subscription.setProfileSyncMktCount(subscription.getProfileSyncMktCount() + 1);
            log.error("sync user profile 2 mkt exception:{}", e);
            throw new HotspotException(ErrorCode.MKT_ADD_USER_PROFILE_FAILED, e);
        }
        subscription.setProfileSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_SUCC);
        if (Constants.PRODUCT_TYPE_TIME.equals(product.getProductType())) {
            LocalDateTime effectiveAt = LocalDateTime.now(); // 获取当前日期
            LocalDateTime expireAt = null;
            if (Constants.PRODUCT_TIMEUNIT_HOUR.equals(product.getUnit())) {
                expireAt = effectiveAt.plusHours(Long.valueOf(product.getQuantity()));
            } else if (Constants.PRODUCT_TIMEUNIT_DAY.equals(product.getUnit())) {
                expireAt = effectiveAt.plusDays(Long.valueOf(product.getQuantity()));
            } else if (Constants.PRODUCT_TIMEUNIT_WEEK.equals(product.getUnit())) {
                expireAt = effectiveAt.plusWeeks(Long.valueOf(product.getQuantity()));
            } else if (Constants.PRODUCT_TIMEUNIT_MONTH.equals(product.getUnit())) {
                expireAt = effectiveAt.plusMonths(Long.valueOf(product.getQuantity()));
            }
            ZoneId zoneId = ZoneId.systemDefault();
            subscription.setEffectiveAt(Date.from(effectiveAt.atZone(zoneId).toInstant()));
            subscription.setExpireAt(Date.from(expireAt.atZone(zoneId).toInstant()));
        }
        log.debug("syncUserProfile2Mkt end");
    }

    @Override
    public void syncUser2Mkt(User user, ApiConnection con) throws HotspotException {
        log.debug("syncUser2Mkt begin");
        log.debug("user info:{}", user);
        if (Constants.USER_SYNCMKT_NO.equals(user.getSyncMkt())) {
            String addUserCommand = Constants.MKT_ADD_USER_URL + " name=" + user.getUniName() + " disabled=no" + " password=" + env.getProperty("mkt.user.password") + " shared-users=1";
            List<Map<String, String>> addUserResponse = null;
            try {
                addUserResponse = con.execute(addUserCommand);
                user.setSyncMkt(Constants.USER_SYNCMKT_SUCC);
                userMapper.updateSyncMkt(user);
                log.debug("mikrotik add user response:{}", addUserResponse);
            } catch (MikrotikApiException e) {
                log.error("sync user to mkt exception:{}", e);
                if ("failure: username already exists".equals(e.getMessage())) {
                    user.setSyncMkt(Constants.USER_SYNCMKT_SUCC);
                    userMapper.updateSyncMkt(user);
                } else {
                    user.setSyncMkt(Constants.USER_SYNCMKT_ERROR);
                    user.setSyncMktError(Utils.subString(e.getMessage(), Constants.MYSQL_VARCHAR_SIZE_250));
                    user.setSyncMktCount(user.getSyncMktCount() + 1);
                    userMapper.updateSyncMkt(user);
                    throw new HotspotException(ErrorCode.MKT_ADD_USER_FAILED, e);
                }
            }
            log.debug("add user response :{}", addUserResponse);
//            if (null != addUserResponse){
//                for (Map<String,String> map : addUserResponse) {
//                    for (Map.Entry<String, String> entry : map.entrySet()){
//                        System.out.println("Key:" + entry.getKey() + "===Value:" + entry.getValue());
//                        log.debug("add user response entry:{}", entry);
//                    }
//                }
//            }
        } else {
            log.debug("user had sync to mikrotik ");
        }
        log.debug("syncUser2Mkt end");
    }

    @Override
    public ApiConnection getApiConnection() throws HotspotException {
        log.debug("ApiConnection begin");
        ApiConnection con = null;
        try {
            con = ApiConnection.connect(env.getProperty("mkt.host"));
            con.login(env.getProperty("mkt.username"), env.getProperty("mkt.password"));
        } catch (MikrotikApiException e) {
            log.error("ApiConnection exception:{}", e);
            MktConnect mktConnect = new MktConnect();
            mktConnect.setErrorMsg(e.getMessage());
            mktConnect.setCreateAt(new Date());
            mktConnectMapper.insert(mktConnect);
            throw new HotspotException(ErrorCode.MKT_CONNECT_FAILED, e);
        }
        log.debug("ApiConnection end");
        return con;
    }
}

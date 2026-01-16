package com.et.hotspot.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.common.Utils;
import com.et.hotspot.entity.Product;
import com.et.hotspot.entity.Subscription;
import com.et.hotspot.entity.User;
import com.et.hotspot.mapper.ProductMapper;
import com.et.hotspot.mapper.SubscriptionMapper;
import com.et.hotspot.mapper.UserMapper;
import com.et.hotspot.service.RadiusService;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.MikrotikApiException;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class RadiusServiceImpl implements RadiusService {
    private static final Logger log = LoggerFactory.getLogger(RadiusServiceImpl.class);

    @Autowired
    private Environment env;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    private JSONObject addUser(String userName) throws HotspotException {
        log.debug("radius addUser begin");

        JSONObject requestJson = new JSONObject();
        requestJson.put("userName", userName);
        log.debug("radius request body:{}", requestJson);
        RequestBody requestBody = RequestBody.create(MediaType.parse(Constants.HTTP_HEADER_CONTENTTYPE_JSON), requestJson.toString());

        Request request_post = new Request.Builder()
                .url(env.getProperty("radius.host") + Constants.RADIUS_ADD_USER)
                .method(Constants.HTTP_METHOD_POST, requestBody)
                .addHeader(Constants.HTTP_HEADER_CONTENTTYPE, Constants.HTTP_HEADER_CONTENTTYPE_JSON)
//                .addHeader(Constants.HTTP_HEADER_AUTHORIZATION, "")
                .build();
        log.debug("radius request params:{}", request_post);
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        JSONObject radiusResponseJson = null;
        try {
            Response radiusResponse = client.newCall(request_post).execute();
            radiusResponseJson = JSONObject.parseObject(radiusResponse.body().string());
        } catch (IOException e) {
            throw new HotspotException(ErrorCode.RADIUS_ADD_USER_FAILED, e);
        }
        log.debug("radius addUser end:{}", radiusResponseJson.toString());
        return radiusResponseJson;
    }

    private JSONObject addProduct(String userName, String groupName, String expiration) throws HotspotException {
        log.debug("radius addProduct begin");

        JSONObject requestJson = new JSONObject();
        requestJson.put("userName", userName);
        requestJson.put("groupName", groupName);
        requestJson.put("expiration", expiration);

        log.debug("radius request body:{}", requestJson);
        RequestBody requestBody = RequestBody.create(MediaType.parse(Constants.HTTP_HEADER_CONTENTTYPE_JSON), requestJson.toString());

        Request request_post = new Request.Builder()
                .url(env.getProperty("radius.host") + Constants.RADIUS_ADD_PRODUCT)
                .method(Constants.HTTP_METHOD_POST, requestBody)
                .addHeader(Constants.HTTP_HEADER_CONTENTTYPE, Constants.HTTP_HEADER_CONTENTTYPE_JSON)
//                .addHeader(Constants.HTTP_HEADER_AUTHORIZATION, "")
                .build();
        log.debug("radius request params:{}", request_post);
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        JSONObject radiusResponseJson = null;
        try {
            Response radiusResponse = client.newCall(request_post).execute();
            radiusResponseJson = JSONObject.parseObject(radiusResponse.body().string());
        } catch (IOException e) {
            throw new HotspotException(ErrorCode.RADIUS_ADD_USER_FAILED, e);
        }
        log.debug("radius addProduct end:{}", radiusResponseJson.toString());
        return radiusResponseJson;
    }


    public void syncUserProduct2Radius(User user, Product product, Subscription subscription) throws HotspotException {
        log.debug("syncUserProduct2Radius begin");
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
        } else if (Constants.PRODUCT_TIMEUNIT_MINUTE.equals(product.getUnit())){
            expireAt = effectiveAt.plusMinutes(Long.valueOf(product.getQuantity()));
        }
        ZoneId zoneId = ZoneId.systemDefault();

//        log.debug("expireAt:{}", expireAt);
        // 格式化成 "YYYY-MM-DD HH:MM:SS"
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS);
        String expiration = expireAt.atZone(zoneId).format(formatter);
//        log.debug("expiration:{}", expiration);
        try {
             JSONObject radiusResponse = addProduct(user.getUniName(), product.getMktName(), expiration);
             if (Constants.NUMBER_ZERO.equals(radiusResponse.getInteger("code"))){
                 subscription.setProfileSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_SUCC);
                 if (Constants.PRODUCT_TYPE_TIME.equals(product.getProductType())) {
                     subscription.setEffectiveAt(Date.from(effectiveAt.atZone(zoneId).toInstant()));
                     subscription.setExpireAt(Date.from(expireAt.atZone(zoneId).toInstant()));
                 }
             }else {
                 subscription.setProfileSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_FAIL);
                 subscription.setProfileSyncMktError(Utils.subString(radiusResponse.getString("message"), Constants.MYSQL_VARCHAR_SIZE_250));
                 subscription.setProfileSyncMktCount(subscription.getProfileSyncMktCount() + 1);
             }
        } catch (HotspotException e) {
            log.error("sync user product 2 radius exception:{}", e);
            subscription.setProfileSyncMkt(Constants.SUBSCRIPTION_SYNCMKT_FAIL);
            subscription.setProfileSyncMktError(Utils.subString(e.getMessage(), Constants.MYSQL_VARCHAR_SIZE_250));
            subscription.setProfileSyncMktCount(subscription.getProfileSyncMktCount() + 1);
            throw new HotspotException(ErrorCode.MKT_ADD_USER_PROFILE_FAILED, e);
        }

        log.debug("syncUserProduct2Radius end");
    }

    @Override
    public void syncUser2Radius(User user) throws HotspotException {
        log.debug("syncUser2Radius begin");
        log.debug("user info:{}", user);
        if (Constants.USER_SYNCMKT_NO.equals(user.getSyncMkt())) {
            try {
                JSONObject radiusResponseJson = addUser(user.getUniName());

                if (Constants.NUMBER_ZERO.equals(radiusResponseJson.getInteger("code")) || Constants.RADIUS_USER_ALREADY_EXIST.equals(radiusResponseJson.getInteger("code"))) {
                    user.setSyncMkt(Constants.USER_SYNCMKT_SUCC);
                    userMapper.updateSyncMkt(user);
                } else {
                    user.setSyncMkt(Constants.USER_SYNCMKT_ERROR);
                    user.setSyncMktError(Utils.subString(radiusResponseJson.getString("message"), Constants.MYSQL_VARCHAR_SIZE_250));
                    user.setSyncMktCount(user.getSyncMktCount() + 1);
                    userMapper.updateSyncMkt(user);
                }
            } catch (HotspotException hotspotException) {
                user.setSyncMkt(Constants.USER_SYNCMKT_ERROR);
                user.setSyncMktError(Utils.subString(hotspotException.getMessage(), Constants.MYSQL_VARCHAR_SIZE_250));
                user.setSyncMktCount(user.getSyncMktCount() + 1);
                userMapper.updateSyncMkt(user);
                throw hotspotException;
            }
        } else {
            log.debug("user had sync to radius ");
        }
        log.debug("syncUser2Radius end");
    }
}

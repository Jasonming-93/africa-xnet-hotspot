package com.et.hotspot.task;

import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.entity.*;
import com.et.hotspot.mapper.*;
import com.et.hotspot.service.HotspotService;
import com.et.hotspot.service.MikrotikService;
import com.et.hotspot.service.RadiusService;
import com.et.hotspot.service.StatisticsService;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.ApiConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Component
public class Task {

    private static final Logger log = LoggerFactory.getLogger(Task.class);

    @Autowired
    SubscriptionMapper subscriptionMapper;

    @Autowired
    UserMapper userMapper;

    @Autowired
    ProductMapper productMapper;

    @Autowired
    StatisticsService statisticsService;

    @Autowired
    MikrotikService mikrotikService;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Autowired
    private RadiusService radiusService;

    @Autowired
    private HotspotService hotspotService;

    //    @Scheduled(fixedDelay = 5000)
    public void test() throws HotspotException {
        log.debug("synMktTask begin");
        DailyStat dailyStat = new DailyStat();

//        System.out.println(statistics.());
//        System.out.println(statistics.getNewUserCount());
////        System.out.println(statistics.getNewUserCount()+1);
//        statistics.setNewUserCount(statistics.getNewUserCount()+1);
//        System.out.println(statistics.getNewUserCount());
        log.debug("synMktTask end");
    }


    //上次结束到下次开始执行时间间隔5分钟，先查询同步profile失败的记录，并且同步失败次数小于3，创建时间在半小时以内，付款成功的
    //再查询同步login失败的记录
    //再查询未同步的记录，未同步的可能跟回调的操作存在处理同一条记录
    @Scheduled(fixedDelay = 300000)
    public void synMktTask() throws HotspotException, ApiConnectionException {
        log.debug("synMktTask begin");
        LocalDateTime now = LocalDateTime.now(); // 获取当前日期
        LocalDateTime createAtLocal = now.minusMinutes(30);
        ZoneId zoneId = ZoneId.systemDefault();
        Date createAt = Date.from(createAtLocal.atZone(zoneId).toInstant());
        List<Subscription> profileSyncMktFailedList = subscriptionMapper.getProfileSyncMktFailed(createAt);
        List<Subscription> loginSyncMktFailedList = subscriptionMapper.getLoginSyncMktFailed(createAt);
        ApiConnection con = null;
        try {
            if (!profileSyncMktFailedList.isEmpty() || !loginSyncMktFailedList.isEmpty()) {
                con = mikrotikService.getApiConnection();
                syncMkt(profileSyncMktFailedList, con);
                syncMkt(loginSyncMktFailedList, con);
            }
        } catch (Exception e) {
            log.error("exception:{}", e);
            throw e;
        } finally {
            if (null != con) {
                con.close();
            }
        }
        log.debug("synMktTask end");
    }

    //each day 4am execute
    @Scheduled(cron = "0 0 4 * * ?")
    public void dailyStat() throws HotspotException, ApiConnectionException {
        log.debug("dailyStat begin");
        statisticsService.dailyStat(null);
        log.debug("dailyStat end");
    }

    //each 5 min one time
    @Scheduled(fixedDelay = 300000)
    public void realtimeStat() throws HotspotException, ApiConnectionException {
        log.debug("realtimeStat begin");
        statisticsService.realTimeStat();
        log.debug("realtimeStat end");
    }

    //each 5 min
    @Scheduled(cron = "0 */5 * * * ?")
    public void delMktExpireUser() throws HotspotException, ApiConnectionException {
        log.debug("delMktExpireUser begin");
        hotspotService.delMktExpireUser(null);
        log.debug("delMktExpireUser end");
    }

    private void syncMkt(List<Subscription> subscriptionList, ApiConnection con) throws HotspotException {
        log.debug("syncMkt begin, {}", subscriptionList);
        SysConfig sysConfig = sysConfigMapper.getSysConfig();
        for (Subscription subscription : subscriptionList) {
            User user = userMapper.getUserById(subscription.getUserId());
            if (null != user && !Constants.USER_SYNCMKT_SUCC.equals(user.getSyncMkt())) {
                if (user.getSyncMktCount() >= Constants.SYNC_MKT_MAX_TIMES) {
                    subscription.setProfileSyncMktCount(Constants.SYNC_MKT_MAX_TIMES);
                    subscription.setLoginSyncMktCount(Constants.SYNC_MKT_MAX_TIMES);
                    subscription.setProfileSyncMktError(ErrorCode.USER_SYNC_MKT_THREE_TIMES.getMessage());
                    subscription.setLoginSyncMktError(ErrorCode.PROFILE_SYNC_MKT_THREE_TIMES.getMessage());
                } else {
                    if (Constants.YES.equals(sysConfig.getUseFreeRadius())){
                        radiusService.syncUser2Radius(user);
                    }else {
                        mikrotikService.syncUser2Mkt(user, con);
                    }
                }
            }
            try {
                Product product = productMapper.getProductById(subscription.getProductId());
                if (!Constants.SUBSCRIPTION_SYNCMKT_SUCC.equals(subscription.getProfileSyncMkt())) {
                    if (subscription.getProfileSyncMktCount() >= Constants.SYNC_MKT_MAX_TIMES) {
                        subscription.setLoginSyncMktCount(Constants.SYNC_MKT_MAX_TIMES);
                        subscription.setLoginSyncMktError(ErrorCode.PROFILE_SYNC_MKT_THREE_TIMES.getMessage());
                    } else {
                        if (Constants.YES.equals(sysConfig.getUseFreeRadius())){
                            radiusService.syncUserProduct2Radius(user, product, subscription);
                        }else {
                            mikrotikService.syncUserProfile2Mkt(user, product, con, subscription);
                        }
                    }
                }
                if (!Constants.SUBSCRIPTION_SYNCMKT_SUCC.equals(subscription.getLoginSyncMkt()) && subscription.getLoginSyncMktCount() < Constants.SYNC_MKT_MAX_TIMES) {
                    mikrotikService.syncUserLogin2Mkt(user, subscription, null, null, con);
                }
            } catch (HotspotException hotspotException) {
                log.error("hotspot exception:{}", hotspotException);
                throw hotspotException;
            } finally {
                subscriptionMapper.updateAfterPay(subscription);
            }
        }
        log.debug("syncMkt end");
    }

//    //第一次延迟6秒后执行，然后每2s循环执行
//    @Scheduled(initialDelay = 6000,fixedDelay = 2000)
//    public void initialDelayTask() {
//        log.debug("initialDelayTask");
//    }
//    //使用corn表达式每5s执行一次
//    @Scheduled(cron = "0/5 * * * * ?")
//    public void cron() {
//        log.debug("cronTask执行");
//    }
    //上一次开始执行时间和下次开始时间间隔5s
//    @Scheduled(fixedRate = 5000)
//    public void fixedRateTask() {
//        log.debug("fixedRateTask");
//    }
}

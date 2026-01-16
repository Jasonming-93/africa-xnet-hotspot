package com.et.hotspot.service.impl;


import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.DailyStatRequest;
import com.et.hotspot.dto.RealtimeFilterData;
import com.et.hotspot.entity.*;
import com.et.hotspot.mapper.*;
import com.et.hotspot.service.MikrotikService;
import com.et.hotspot.service.StatisticsService;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.ApiConnectionException;
import me.legrange.mikrotik.MikrotikApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;


@Service
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private SubStatMapper subStatMapper;

    @Autowired
    private DailyStatMapper dailyStatMapper;

    @Autowired
    private MikrotikService mikrotikService;

    @Autowired
    private RealtimeStatMapper realtimeStatMapper;

    @Autowired
    private TotalStatMapper totalStatMapper;

    @Override
    public void dailyStat(DailyStatRequest request) throws HotspotException {
        log.debug("dailyStat begin");
        List<Product> productList = productMapper.getAllProduct();
        DailyStat dailyStat = new DailyStat();
        TotalStat totalStat = totalStatMapper.getTotalStat();
        Date statDate = null;
        Date beginAt = null;
        Date endAt = null;
        if (null == request || null == request.getStatDate()) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime yesterday = now.minusDays(1);
            ZoneId zoneId = ZoneId.systemDefault();
            statDate = Date.from(LocalDateTime.of(yesterday.toLocalDate(), LocalTime.MIN).atZone(zoneId).toInstant());
            beginAt = Date.from(LocalDateTime.of(yesterday.toLocalDate(), LocalTime.MIN).atZone(zoneId).toInstant());
            endAt = Date.from(LocalDateTime.of(now.toLocalDate(), LocalTime.MIN).atZone(zoneId).toInstant());
        } else {
            statDate = request.getStatDate();
            beginAt = statDate;
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(statDate);
            calendar.add(Calendar.DATE, 1); // 给日期加上一天
            endAt = calendar.getTime();
        }
        processWhenExistDailyStat(statDate, totalStat);
        for (Product product : productList) {
            if (Constants.NUMBER_ZERO.equals(product.getIsFree())){
                SubStat subStat = genSubStat(product, statDate, beginAt, endAt);
                updateDailyStatSubData(dailyStat, subStat);
            }
        }
        dailyStat.setStatDate(statDate);
        dailyStat.setNewUserCount(userMapper.getNewUserCount(beginAt, endAt));
        dailyStat.setCreateAt(new Date());
        updateDailyStatRealtimeData(beginAt, endAt, dailyStat);
        dailyStatMapper.insert(dailyStat);
        updateTotalStat(totalStat, dailyStat);
        log.debug("dailyStat end");
    }

    private void processWhenExistDailyStat(Date statDate, TotalStat totalStat) {
        DailyStat dailyStatExist = dailyStatMapper.getDailyStatByStatDate(statDate);
        if (null != dailyStatExist){
            totalStat.setRevenue(totalStat.getRevenue() - dailyStatExist.getRevenue());
            totalStat.setUserCount(totalStat.getUserCount() - dailyStatExist.getNewUserCount());
            totalStat.setSubPaidCount(totalStat.getSubPaidCount() - dailyStatExist.getSubPaySuccCount());
        }
        dailyStatMapper.deleteByStatDate(statDate);
        subStatMapper.deleteByStatDate(statDate);
    }


    private void updateTotalStat(TotalStat totalStat, DailyStat dailyStat) {
        totalStat.setRevenue(totalStat.getRevenue() + dailyStat.getRevenue());
        totalStat.setUserCount(totalStat.getUserCount() + dailyStat.getNewUserCount());
        totalStat.setSubPaidCount(totalStat.getSubPaidCount() + dailyStat.getSubPaySuccCount());
        totalStatMapper.updateTotalStat(totalStat);
    }

    private void updateDailyStatRealtimeData(Date beginAt, Date endAt, DailyStat dailyStat) {
        RealtimeFilterData realtimeFilterData = realtimeStatMapper.filterRealtimeStat(beginAt, endAt);
        if (null != realtimeFilterData)
        {
            dailyStat.setActiveUserCountMax(realtimeFilterData.getActiveUserCountMax());
            dailyStat.setActiveUserCountMin(realtimeFilterData.getActiveUserCountMin());
            dailyStat.setRxBitMax(realtimeFilterData.getRxBitMax());
            dailyStat.setRxBitMin(realtimeFilterData.getRxBitMin());
            dailyStat.setTxBitMax(realtimeFilterData.getTxBitMax());
            dailyStat.setTxBitMin(realtimeFilterData.getTxBitMin());
        }

    }

    private void updateDailyStatSubData(DailyStat dailyStat, SubStat subStat) {
        dailyStat.setRevenue(dailyStat.getRevenue() + subStat.getRevenue());
        dailyStat.setSubTotalCount(dailyStat.getSubTotalCount() + subStat.getTotalCount());
        dailyStat.setSubInitCount(dailyStat.getSubInitCount() + subStat.getInitCount());
        dailyStat.setSubCallSuccCount(dailyStat.getSubCallSuccCount() + subStat.getCallSuccCount());
        dailyStat.setSubCallFailedCount(dailyStat.getSubCallFailedCount() + subStat.getCallFailedCount());
        dailyStat.setSubPaySuccCount(dailyStat.getSubPaySuccCount() + subStat.getPaySuccCount());
        dailyStat.setSubPayFailedCount(dailyStat.getSubPayFailedCount() + subStat.getPayFailedCount());
        dailyStat.setProfileSyncMktFailedCount(dailyStat.getProfileSyncMktFailedCount() + subStat.getProfileSyncMktFailedCount());
        dailyStat.setLoginSyncMktFailedCount(dailyStat.getLoginSyncMktFailedCount() + subStat.getLoginSyncMktFailedCount());
    }

    private SubStat genSubStat(Product product, Date statDate, Date beginAt, Date endAt) {

        SubStat subStat = new SubStat();
        Integer initCount = paymentMapper.countPaymentByCond(product.getId(), Constants.MPESA_PAY_STATUS_INIT, beginAt, endAt);
        Integer callSuccCount = paymentMapper.countPaymentByCond(product.getId(), Constants.MPESA_PAY_STATUS_CALL_SUCC, beginAt, endAt);
        Integer callFailedCount = paymentMapper.countPaymentByCond(product.getId(), Constants.MPESA_PAY_STATUS_CALL_FAIL, beginAt, endAt);
        Integer paySuccCount = paymentMapper.countPaymentByCond(product.getId(), Constants.MPESA_PAY_STATUS_PAY_SUCC, beginAt, endAt);
        Integer payFailedCount = paymentMapper.countPaymentByCond(product.getId(), Constants.MPESA_PAY_STATUS_PAY_FAIL, beginAt, endAt);
        Integer profileSyncMktFailedCount = subscriptionMapper.countProfileSyncFailed(product.getId(), beginAt, endAt);
        Integer loginSyncMktFailedCount = subscriptionMapper.countLoginSyncFailed(product.getId(), beginAt, endAt);
        subStat.setStatDate(statDate);
        subStat.setProductId(product.getId());
        subStat.setProductTitle(product.getTitle());
        subStat.setProductFee(product.getFee());
        Integer revenue = paymentMapper.calRevenueByCond(product.getId(), Constants.MPESA_PAY_STATUS_PAY_SUCC, beginAt, endAt);
        if (null == revenue){
            revenue = Integer.valueOf(0);
        }
        subStat.setRevenue(revenue);
        subStat.setTotalCount(initCount + callSuccCount + callFailedCount + paySuccCount + payFailedCount);
        subStat.setInitCount(initCount);
        subStat.setCallSuccCount(callSuccCount);
        subStat.setCallFailedCount(callFailedCount);
        subStat.setPaySuccCount(paySuccCount);
        subStat.setPayFailedCount(payFailedCount);
        subStat.setProfileSyncMktFailedCount(profileSyncMktFailedCount);
        subStat.setLoginSyncMktFailedCount(loginSyncMktFailedCount);
        subStat.setCreateAt(new Date());
        subStatMapper.insert(subStat);
        return subStat;
    }

    @Override
    public void realTimeStat() throws HotspotException, ApiConnectionException {
        ApiConnection con = mikrotikService.getApiConnection();
        String monitorTrafficCommand = Constants.MKT_MONITOR_TRAFFIC_URL;
        String apiConnectCountCommand = Constants.MKT_API_CONNECT_COUNT_URL;
        String activeUserCountCommand = Constants.MKT_ACTIVE_USER_COUNT_URL;
        try {
            RealtimeStat realtimeStat = new RealtimeStat();
            List<Map<String, String>> realtimeStatResponse = con.execute(monitorTrafficCommand);
            log.debug("interface stats:{}", realtimeStatResponse);
            for (Map<String, String> eachMap : realtimeStatResponse) {
//                log.debug("eachMap:{}", eachMap);
                for (Map.Entry<String, String> entry : eachMap.entrySet()) {
                    if ("rx-bits-per-second".equals(entry.getKey())) {
                        realtimeStat.setRxBit(Long.valueOf(entry.getValue()));
                    }
                    if ("rx-packets-per-second".equals(entry.getKey())) {
                        realtimeStat.setRxPacket(Long.valueOf(entry.getValue()));
                    }
                    if ("tx-bits-per-second".equals(entry.getKey())) {
                        realtimeStat.setTxBit(Long.valueOf(entry.getValue()));
                    }
                    if ("tx-packets-per-second".equals(entry.getKey())) {
                        realtimeStat.setTxPacket(Long.valueOf(entry.getValue()));
                    }
                    if ("fp-rx-bits-per-second".equals(entry.getKey())) {
                        realtimeStat.setFpRxBit(Long.valueOf(entry.getValue()));
                    }
                    if ("fp-rx-packets-per-second".equals(entry.getKey())) {
                        realtimeStat.setFpRxPacket(Long.valueOf(entry.getValue()));
                    }
                    if ("fp-tx-bits-per-second".equals(entry.getKey())) {
                        realtimeStat.setFpTxBit(Long.valueOf(entry.getValue()));
                    }
                    if ("fp-tx-packets-per-second".equals(entry.getKey())) {
                        realtimeStat.setFpTxPacket(Long.valueOf(entry.getValue()));
                    }
                    if ("tx-queue-drops-per-second".equals(entry.getKey())) {
                        realtimeStat.setTxQueueDrop(Long.valueOf(entry.getValue()));
                    }
                }
            }
            List<Map<String, String>> activeUserCountResponse = con.execute(activeUserCountCommand);
            log.debug("activeUserCountResponse:{}", activeUserCountResponse);

            for (Map<String, String> eachMap : activeUserCountResponse) {
//                log.debug("eachMap:{}", eachMap);
                for (Map.Entry<String, String> entry : eachMap.entrySet()) {
                    if ("ret".equals(entry.getKey())) {
                        realtimeStat.setActiveUserCount(Integer.valueOf(entry.getValue()));
                    }
                }
            }

            List<Map<String, String>> apiConnectCountResponse = con.execute(apiConnectCountCommand);

            log.debug("apiConnectCountResponse:{}", apiConnectCountResponse);
            for (Map<String, String> eachMap : apiConnectCountResponse) {
//                log.debug("eachMap:{}", eachMap);
                for (Map.Entry<String, String> entry : eachMap.entrySet()) {
                    if ("ret".equals(entry.getKey())) {
                        realtimeStat.setApiConnectCount(Integer.valueOf(entry.getValue()));
                    }
                }
            }
            realtimeStat.setCreateAt(new Date());
            realtimeStatMapper.insert(realtimeStat);
        } catch (MikrotikApiException e) {
            throw new HotspotException(ErrorCode.MKT_REALTIME_STAT_FAILED, e);
        } finally {
            if (null != con) {
                con.close();
            }
        }
    }

}

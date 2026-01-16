package com.et.hotspot.service;

import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.DailyStatRequest;
import me.legrange.mikrotik.ApiConnectionException;
import org.springframework.stereotype.Service;


public interface StatisticsService {

    void dailyStat(DailyStatRequest request) throws HotspotException;

    void realTimeStat() throws HotspotException, ApiConnectionException;
}

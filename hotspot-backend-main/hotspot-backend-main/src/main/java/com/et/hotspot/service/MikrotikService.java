package com.et.hotspot.service;

import com.et.hotspot.common.HotspotException;
import com.et.hotspot.entity.Product;
import com.et.hotspot.entity.Subscription;
import com.et.hotspot.entity.User;
import me.legrange.mikrotik.ApiConnection;

public interface MikrotikService {

    ApiConnection getApiConnection() throws HotspotException;

    void syncUser2Mkt(User user, ApiConnection con) throws HotspotException;

    void syncUserProfile2Mkt(User user, Product product, ApiConnection con, Subscription subscription) throws HotspotException;

    void syncUserLogin2Mkt(User user, Subscription subscription, String mac, String ip, ApiConnection con) throws HotspotException;
}

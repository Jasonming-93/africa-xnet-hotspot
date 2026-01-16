package com.et.hotspot.service;

import com.et.hotspot.common.HotspotException;
import com.et.hotspot.entity.Product;
import com.et.hotspot.entity.Subscription;
import com.et.hotspot.entity.User;

import java.io.IOException;

public interface RadiusService {

    void syncUserProduct2Radius(User user, Product product, Subscription subscription) throws HotspotException;

    void syncUser2Radius(User user) throws HotspotException;
}

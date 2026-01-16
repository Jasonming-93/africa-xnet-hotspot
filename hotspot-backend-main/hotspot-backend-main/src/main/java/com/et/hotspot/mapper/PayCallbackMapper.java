package com.et.hotspot.mapper;

import com.et.hotspot.entity.PayCallback;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PayCallbackMapper {
    int insert(PayCallback payCallback);

    PayCallback getPayCallbackByCheckoutRequestId(String checkoutRequestId);

    Integer countByCheckoutRequestId(String checkoutRequestId);
}

package com.et.hotspot.mapper;

import com.et.hotspot.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface PaymentMapper {
    int insert(Payment payment);

    int insertSelective(Payment payment);

    void updateAfterPay(Payment payment);

    void updateCallback(Payment payment);

    Payment getPaymentByCheckoutRequestId(String checkoutRequestId);

    Payment getPaymentById(Integer id);

    int countPaymentByCond(@Param("productId") Integer productId, @Param("status") Integer status, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    Integer calRevenueByCond(@Param("productId") Integer productId, @Param("status") Integer status, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

    List<Payment> getPaymentByCond(@Param("receiptNumber") String receiptNumber, @Param("productId") Integer productId, @Param("status") Integer status, @Param("phoneNumber") String phoneNumber, @Param("beginAt") Date beginAt, @Param("endAt") Date endAt);

}

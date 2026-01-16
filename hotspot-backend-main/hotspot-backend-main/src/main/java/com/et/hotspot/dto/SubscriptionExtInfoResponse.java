package com.et.hotspot.dto;

import com.et.hotspot.entity.Product;
import com.et.hotspot.entity.User;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SubscriptionExtInfoResponse {
    private User user;

    private Product product;
}

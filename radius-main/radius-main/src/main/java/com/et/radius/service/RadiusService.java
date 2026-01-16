package com.et.radius.service;

import com.et.radius.common.HotspotException;
import com.et.radius.dto.AddProductRequest;
import com.et.radius.dto.AddUserRequest;
import com.et.radius.dto.RadAcctListRequest;
import com.github.pagehelper.PageInfo;

public interface RadiusService {
    void addUser(AddUserRequest request) throws HotspotException;

    void addProduct(AddProductRequest request) throws HotspotException;

    PageInfo radAcctList(RadAcctListRequest request);
}

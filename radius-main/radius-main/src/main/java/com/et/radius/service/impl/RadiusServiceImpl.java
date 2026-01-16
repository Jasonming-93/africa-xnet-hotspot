package com.et.radius.service.impl;

import com.et.radius.common.Constants;
import com.et.radius.common.ErrorCode;
import com.et.radius.common.HotspotException;
import com.et.radius.dto.AddProductRequest;
import com.et.radius.dto.AddUserRequest;
import com.et.radius.dto.RadAcctListRequest;
import com.et.radius.entity.Radacct;
import com.et.radius.entity.Radcheck;
import com.et.radius.entity.Radreply;
import com.et.radius.entity.Radusergroup;
import com.et.radius.mapper.RadacctMapper;
import com.et.radius.mapper.RadcheckMapper;
import com.et.radius.mapper.RadreplyMapper;
import com.et.radius.mapper.RadusergroupMapper;
import com.et.radius.service.RadiusService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RadiusServiceImpl implements RadiusService {
    @Autowired
    private RadcheckMapper radcheckMapper;

    @Autowired
    private RadusergroupMapper radusergroupMapper;

    @Autowired
    private RadreplyMapper radreplyMapper;

    @Autowired
    private RadacctMapper radacctMapper;

    @Override
    public void addUser(AddUserRequest request) throws HotspotException {
        Radcheck alreadyExist = radcheckMapper.getByUserName(request.getUserName());
        if (null != alreadyExist){
            throw new HotspotException(ErrorCode.RADIUS_USER_ALREADY_EXIST);
        }
        Radcheck radcheckUser = new Radcheck();
        radcheckUser.setUsername(request.getUserName());
        radcheckUser.setAttribute(Constants.ATTIBUTE_PASSWORD);
        radcheckUser.setOp(Constants.OP_EQUAL);
        radcheckUser.setValue(Constants.RADIUS_USER_DEFAULT_PASSWORD);
        radcheckMapper.insert(radcheckUser);
    }

//    -- 1. 删除旧套餐
//    DELETE FROM radusergroup WHERE username = 'user1';
//
//-- 2. 添加新套餐
//    INSERT INTO radusergroup (username, groupname, priority)
//    VALUES ('user1', 'NewPackage', 1);
//
//-- 3. 确保 `radreply` 里 `Expiration` 只有一条记录
//    DELETE FROM radreply WHERE username = 'user1' AND attribute = 'Expiration';
//
//-- 4. 添加 `Expiration`（从当前时间开始倒计时 1 小时）
//    INSERT INTO radreply (username, attribute, op, value)
//    VALUES ('user1', 'Expiration', ':=', DATE_ADD(NOW(), INTERVAL 1 HOUR));
    @Override
    @Transactional
    public void addProduct(AddProductRequest request) throws HotspotException {
        Radcheck alreadyExist = radcheckMapper.getByUserName(request.getUserName());
        if (null == alreadyExist){
            throw new HotspotException(ErrorCode.RADIUS_USER_NOT_EXIST);
        }
        radusergroupMapper.deleteRadUserGroup(request.getUserName());
        Radusergroup radusergroup = new Radusergroup();
        radusergroup.setUsername(request.getUserName());
        radusergroup.setGroupname(request.getGroupName());
        radusergroup.setPriority(Constants.PRIORITY_ONE);
        radusergroupMapper.insert(radusergroup);
        radreplyMapper.deleteRadReply(request.getUserName(), Constants.ATTRIBUTE_EXPIRATION);
        Radreply radreply = new Radreply();
        radreply.setUsername(request.getUserName());
        radreply.setAttribute(Constants.ATTRIBUTE_EXPIRATION);
        radreply.setOp(Constants.OP_EQUAL);
        radreply.setValue(request.getExpiration());
        radreplyMapper.insert(radreply);
    }

    @Override
    public PageInfo radAcctList(RadAcctListRequest request) {

        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<Radacct> radAcctList =  radacctMapper.getByUserName(request.getUserName(),request.getBeginAt(), request.getEndAt());

        PageInfo<Radacct> pageInfo = new PageInfo<Radacct>(radAcctList);
        return pageInfo;
    }
}

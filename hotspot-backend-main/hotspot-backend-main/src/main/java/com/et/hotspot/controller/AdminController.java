package com.et.hotspot.controller;

import com.et.hotspot.common.CommonResult;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.*;
import com.et.hotspot.service.AdminService;
import com.et.hotspot.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
//@CrossOrigin
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private StatisticsService statisticsService;

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    @ResponseBody
    public Object login(@RequestBody AdminLoginRequest request) throws HotspotException {
        return CommonResult.success(adminService.login(request));
    }
    @RequestMapping(value = "/dailyStatList", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object dailyStatList(@RequestBody DailyStatListRequest request) {
        return CommonResult.success(adminService.dailyStatList(request));
    }

    @RequestMapping(value = "/realtimeStatList", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object realtimeStatList(@RequestBody RealtimeStatListRequest request) {
        return CommonResult.success(adminService.realtimeStatList(request));
    }

    @RequestMapping(value = "/paymentList", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object paymentList(@RequestBody PaymentListRequest request) {
        return CommonResult.success(adminService.paymentList(request));
    }

    @RequestMapping(value = "/userList", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object userList(@RequestBody UserListRequest request) {
        return CommonResult.success(adminService.userList(request));
    }

    @RequestMapping(value = "/totalStat", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object totalStat() {
        return CommonResult.success(adminService.totalStat());
    }

    @RequestMapping(value = "/paymentExtInfo", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object paymentExtInfo(@RequestBody PaymentExtInfoRequest request) {
        return CommonResult.success(adminService.paymentExtInfo(request));
    }

    @RequestMapping(value = "/dailyStat", method = RequestMethod.POST)
    @ResponseBody
    public Object dailyStat(@RequestBody DailyStatRequest request) throws HotspotException {
        statisticsService.dailyStat(request);
        return CommonResult.success();
    }

    @RequestMapping(value = "/updateFreeTrial", method = RequestMethod.POST)
    @ResponseBody
    public Object updateFreeTrial(@RequestBody UpdateFreeTrailRequest request) throws HotspotException {
        adminService.updateFreeTrial(request);
        return CommonResult.success();
    }

    @RequestMapping(value = "/syncMktErrorList", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object syncMktErrorList(@RequestBody SyncMktErrorListRequest request) {
        return CommonResult.success(adminService.syncMktErrorList(request));
    }

    @RequestMapping(value = "/subscriptionExtInfo", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object subscriptionExtInfo(@RequestBody SubscriptionExtInfoRequest request) {
        return CommonResult.success(adminService.subscriptionExtInfo(request));
    }

}

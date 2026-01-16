package com.et.hotspot.controller;

import com.alibaba.fastjson.JSONObject;
import com.et.hotspot.common.CommonResult;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.dto.*;
import com.et.hotspot.service.HotspotService;
import me.legrange.mikrotik.ApiConnectionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/hotspot")
@CrossOrigin
public class HotspotController {
    @Autowired
    private HotspotService hotspotService;

    @RequestMapping(value = "/freeTrial", method = RequestMethod.POST)
    @ResponseBody
    public Object freeTrial(@RequestBody FreeTrialRequest request) throws HotspotException, ApiConnectionException {
        FreeTrialResponse freeTrialResponse = hotspotService.freeTrial(request);
        return CommonResult.success(freeTrialResponse);
    }

    @RequestMapping(value = "/sendSmsCode", method = RequestMethod.POST)
    @ResponseBody
    public Object sendSmsCode(@RequestBody SendSmsCodeRequest request) throws HotspotException, IOException {
        hotspotService.sendSmsCode(request);
        return CommonResult.success(null);
    }

    @RequestMapping(value = "/forgetPassword", method = RequestMethod.POST)
    @ResponseBody
    public Object forgetPassword(@RequestBody ForgetPwdRequest request) throws HotspotException {
        hotspotService.forgetPassword(request);
        return CommonResult.success(null);
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    @ResponseBody
    public Object login(@RequestBody LoginRequest request) throws HotspotException {
        UserInfoResponse returnResponse = hotspotService.login(request);
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/refreshUserInfo", method = RequestMethod.POST)
    @ResponseBody
    public Object refreshUserInfo(@RequestBody RefreshUserInfoRequest request) throws HotspotException {
        UserInfoResponse returnResponse = hotspotService.refreshUserInfo(request);
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/register", method = RequestMethod.POST)
    @ResponseBody
    public Object register(@RequestBody RegisterRequest request) throws HotspotException {
        UserInfoResponse returnResponse = hotspotService.register(request);
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/pay", method = RequestMethod.POST)
    @ResponseBody
    public Object pay(@Validated @RequestBody PayRequest request) throws IOException, HotspotException, ApiConnectionException {
        PayResponse returnResponse = hotspotService.pay(request);
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/productList", method = RequestMethod.GET)
    @ResponseBody
    public Object productList() {
        return CommonResult.success(hotspotService.getPackageList());
    }

    @RequestMapping(value = "/payCallback", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public Object payCallback(@RequestBody String requestBody) {
        try {
            hotspotService.payCallBack(requestBody);
            return CommonResult.success(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return CommonResult.failed();
    }

    @RequestMapping(value = "/payStatus", method = RequestMethod.POST)
    @ResponseBody
    public Object payStatus(@RequestBody PayStatusRequest request) {
        PayStatusResponse returnResponse = hotspotService.payStatus(request);
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/mpesaQuery", method = RequestMethod.GET)
    @ResponseBody
    public Object mpesaQuery(@RequestParam("checkoutRequestId") String checkoutRequestId) throws IOException, HotspotException {
        JSONObject returnResponse = hotspotService.mpesaQuery(checkoutRequestId);
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/mikrotikCmd", method = RequestMethod.POST)
    @ResponseBody
    public Object mikrotikCmd(@RequestBody String request) throws IOException, HotspotException {
        String command = JSONObject.parseObject(request).getString("command");
        List<Map<String, String>> returnResponse = null;
        try {
            returnResponse = hotspotService.mikrotikCmd(command);
        } catch (Exception e) {

            return CommonResult.failed(e.getMessage());
        }
        return CommonResult.success(returnResponse);
    }

    @RequestMapping(value = "/delMktExpireUser", method = RequestMethod.POST)
    @ResponseBody
    public Object delMktExpireUser(@RequestBody DelMktExpireUserRequest request) throws IOException, HotspotException {
        try {
            hotspotService.delMktExpireUser(request);
        } catch (Exception e) {

            return CommonResult.failed(e.getMessage());
        }
        return CommonResult.success(null);
    }

    @RequestMapping(value = "/connect", method = RequestMethod.POST)
    @ResponseBody
    public Object connect(@RequestBody ConnectRequest request) throws ApiConnectionException, HotspotException {
        hotspotService.connect(request);
        return CommonResult.success(null);
    }
}

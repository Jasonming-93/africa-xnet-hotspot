package com.et.radius.controller;

import com.et.radius.common.CommonResult;
import com.et.radius.common.HotspotException;
import com.et.radius.dto.AddProductRequest;
import com.et.radius.dto.AddUserRequest;
import com.et.radius.dto.RadAcctListRequest;
import com.et.radius.service.RadiusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/radius")
@CrossOrigin
public class RadiusController {

    @Autowired
    RadiusService radiusService;

    @RequestMapping(value = "/addUser", method = RequestMethod.POST)
    @ResponseBody
    public Object addUser(@RequestBody AddUserRequest request) throws HotspotException {
        radiusService.addUser(request);
        return CommonResult.success(null);
    }

    @RequestMapping(value = "/addProduct", method = RequestMethod.POST)
    @ResponseBody
    public Object addProduct(@RequestBody AddProductRequest request) throws HotspotException {
        radiusService.addProduct(request);
        return CommonResult.success(null);
    }

    @RequestMapping(value = "/radAcctList", method = RequestMethod.POST)
    @ResponseBody
    public Object radAcctList(@RequestBody RadAcctListRequest request) {
        return CommonResult.success(radiusService.radAcctList(request));
    }
}

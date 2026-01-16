package com.et.hotspot.common;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
@ResponseBody
public class ExceptionAdvice {

    @ExceptionHandler
    public CommonResult handler(HotspotException hotspotException) {
        if (null != hotspotException.getErrorCode()) {
            return CommonResult.failed(hotspotException.getErrorCode());
        }
        return CommonResult.failed(hotspotException.getMessage());
    }

    @ExceptionHandler
    public CommonResult handler(Exception exception) {
        return CommonResult.failed(exception.getMessage());
    }
}

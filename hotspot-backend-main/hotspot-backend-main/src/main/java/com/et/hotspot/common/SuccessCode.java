package com.et.hotspot.common;

public enum SuccessCode implements IReturnCode{
    SUCCESS(0, "success");

    private Integer code;

    private String message;

    private SuccessCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    public Integer getCode() {
        return this.code;
    }

    public String getMessage() {
        return this.message;
    }
}

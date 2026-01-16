package com.et.radius.common;

public enum ErrorCode implements IReturnCode {
    SUCCESS(0, "success"),
    FAILED(3000, "Process failed."),
    RADIUS_USER_ALREADY_EXIST(3001, "User already exist."),
    INVALID_TOKEN(3002, "Invalid token."),
    RADIUS_USER_NOT_EXIST(3003, "User not exist."),
    ;

    private Integer code;

    private String message;

    private ErrorCode(Integer code, String message) {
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

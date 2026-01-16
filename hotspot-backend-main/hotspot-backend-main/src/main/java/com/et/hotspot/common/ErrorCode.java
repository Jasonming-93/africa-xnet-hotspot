package com.et.hotspot.common;

public enum ErrorCode implements IReturnCode {
//    SUCCESS(0, "success"),
    FAILED(1000, "Process failed."),
    GET_MPESA_ACCESSTOKEN_FAILED(1001, "Get Mpesa access token failed."),
    MPESA_PAY_REQUEST_FAILED(1002, "Mpesa pay request failed."),
    MKT_CONNECT_FAILED(1003, "Connect mkt failed."),
    MKT_ADD_USER_FAILED(1004, "Mkt add user failed."),
    MKT_ADD_USER_PROFILE_FAILED(1005, "Mkt add user profile failed, if no internet please contact customer service."),
    MKT_USER_LOGIN_FAILED(1006, "Mkt user login failed, if no internet please contact customer service."),
    MKT_ACTIVE_USER_COUNT_FAILED(1007, "Get active user count failed."),
    MKT_INTERFACE_STATS_FAILED(1008, "Get interface stats failed."),
    DATE_FORMAT_FAILED(1009, "Date format failed."),
    MKT_REALTIME_STAT_FAILED(1010, "Date format failed."),
    INVALID_TOKEN(1011, "Invalid token."),
    USERNAME_OR_PASSWORD_IS_INCORRECT(1012, "Username or password is incorrect."),
    USER_ALREADY_EXIST(1013, "User already exist."),
    PASSWORD_NOT_MATCH(1014, "The passwords do not match."),
    PHONE_NUMBER_OR_PASSWORD_IS_INCORRECT(1015, "Your phone number or password is incorrect."),
    SMS_CODE_ERROR(1016, "SMS code is incorrect."),
    SMS_CODE_EXPIRE(1017, "SMS code is expired."),
    USER_NOT_EXIST(1018, "User does not exist."),
    SEND_SMSCODE_FAILED(1019, "Failed to send the verification code. Please try again."),
    NO_FREE_TRIAL(1020, "Your have no free trail."),
    INVITE_CODE_IS_ERROR(1021, "Your invite code is incorrect."),
    USER_SYNC_MKT_THREE_TIMES(1022, "User already sync mkt 3 times."),
    PROFILE_SYNC_MKT_THREE_TIMES(1023, "Profile already sync mkt 3 times."),
    PLEASE_INPUT_PHONE_NUMBER(1024, "Please input phone number."),
    PLEASE_SELECT_FREE_PACKAGE(1025, "Please select free trial package."),
    RADIUS_ADD_USER_FAILED(1026, "Radius add user failed."),
    RADIUS_ADD_USER_PRODUCT_FAILED(1027, "Radius add user package failed."),
    NO_REWARD_RECORD(1028, "This user has no reward record."),
    MKT_DEL_USER_FAILED(1029, "Mkt delete user failed."),
    PACKAGE_NOT_EXIST(1018, "Package does not exist."),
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

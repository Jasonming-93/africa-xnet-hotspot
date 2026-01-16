package com.et.hotspot.common;

import me.legrange.mikrotik.MikrotikApiException;

import java.io.IOException;

public class HotspotException extends Exception {
    private IReturnCode errorCode;

    public HotspotException(ErrorCode errorCode, IOException e) {
        super(errorCode.getMessage(), e);
        this.errorCode = errorCode;
    }

    public HotspotException(ErrorCode errorCode, Throwable e) {
        super(errorCode.getMessage(), e);
        this.errorCode = errorCode;
    }

    public HotspotException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public HotspotException(ErrorCode errorCode, MikrotikApiException mikrotikApiException) {
        super(errorCode.getMessage(), mikrotikApiException);
        this.errorCode = errorCode;
    }

    public IReturnCode getErrorCode() {
        return errorCode;
    }
}

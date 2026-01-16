package com.et.hotspot.common;

public class Constants {
    private Constants() {}

    //Mpesa pay status
    public static final Integer SUBSCRIPTION_STATUS_INIT = 0;

    public static final Integer SUBSCRIPTION_STATUS_SUCC = 1;

    public static final Integer SUBSCRIPTION_STATUS_FAIL = 2;

    public static final Integer MPESA_PAY_STATUS_INIT = Integer.valueOf(0);

    //call Mpesa api success
    public static final Integer MPESA_PAY_STATUS_CALL_SUCC = Integer.valueOf(1);

    //call Mpesa api fail
    public static final Integer MPESA_PAY_STATUS_CALL_FAIL = Integer.valueOf(2);

    //Mpesa callback pay success
    public static final Integer MPESA_PAY_STATUS_PAY_SUCC = Integer.valueOf(3);

    //Mpesa callback pay fail
    public static final Integer MPESA_PAY_STATUS_PAY_FAIL = Integer.valueOf(4);


    public static final Integer MPESA_RETURN_CODE_SUCC = Integer.valueOf(0);

    //Sync mikotik status
    public static final Integer SUBSCRIPTION_SYNCMKT_INIT = Integer.valueOf(0);

    public static final Integer SUBSCRIPTION_SYNCMKT_SUCC = Integer.valueOf(1);

    public static final Integer SUBSCRIPTION_SYNCMKT_FAIL = Integer.valueOf(2);

    public static final Integer USER_SYNCMKT_NO = Integer.valueOf(0);

    public static final Integer USER_SYNCMKT_SUCC = Integer.valueOf(1);

    public static final Integer USER_SYNCMKT_ERROR = Integer.valueOf(2);

    public static final Integer PRODUCT_TYPE_TIME = Integer.valueOf(1);

    public static final Integer PRODUCT_TYPE_DATA = Integer.valueOf(2);

    public static final Integer PRODUCT_TIMEUNIT_MINUTE = Integer.valueOf(0);

    public static final Integer PRODUCT_TIMEUNIT_HOUR = Integer.valueOf(1);

    public static final Integer PRODUCT_TIMEUNIT_DAY = Integer.valueOf(2);

    public static final Integer PRODUCT_TIMEUNIT_WEEK = Integer.valueOf(3);

    public static final Integer PRODUCT_TIMEUNIT_MONTH = Integer.valueOf(4);

//    public static final String MKT_HOST = "105.27.125.18";
//
//    public static final String MKT_USERNAME = "admin";
//
//    public static final String MKT_PASSWORD = "2O24_3TN!2E";

    public static final String MKT_ADD_USER_URL = "/user-manager/user/add";

    public static final String MKT_ADD_USER_PROFILE_URL = "/user-manager/user-profile/add";

    public static final String MKT_USER_LOGIN_URL = "/ip/hotspot/active/login";

    public static final String MKT_ACTIVE_USER_COUNT_URL = "/ip/hotspot/active/print count-only";

    public static final String MKT_INTERFACE_STATS_URL = "/interface/print stats";

    public static final String MKT_MONITOR_TRAFFIC_URL = "/interface/monitor-traffic interface=sfp-1-UPLINK once";

    public static final String MKT_API_CONNECT_COUNT_URL = "/ip/firewall/connection/print count-only where dst-port=8728";

    public static final Integer MKT_CONNECT_TIMEOUT = 5000;

    public static final String HTTP_METHOD_GET = "GET";

    public static final String HTTP_METHOD_POST = "POST";

    public static final String HTTP_HEADER_AUTHORIZATION = "Authorization";

    public static final String HTTP_HEADER_CONTENTTYPE = "content-type";

    public static final String HTTP_HEADER_CONTENTTYPE_JSON = "application/json";

    public static final String HTTP_HEADER_AUTH_MPESA_ACCESSTOKEN = "Basic ";

    public static final String HTTP_HEADER_AUTH_MPESA_PAY_REQUEST = "Bearer ";

    public static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//    //Test
//    public static final String MPESA_CONSUMER_KEY="AIEEelrVGQ2RPTi9uCNOBC6iSlIX4zuSPOUpEAEh0cQiBYS8";
//
//    //Test
//    public static final String MPESA_CONSUMER_SECRET="gs1xYoSkxuTSMF0x6AODQuwN9lLza66ZGGWqQKAD8R2vP64OldLYN9LyIceq5Vsj";
//
//    //Test
//    public static final String MPESA_SHORTCODE="174379";
//
//    //Test
//    public static final String MPESA_PASS_KEY="bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919";
//
//    //Test
//    public static final String MPESA_HOST="https://sandbox.safaricom.co.ke";

//    //prod
//    public static final String MPESA_CONSUMER_KEY="DOgdjF3p3PWwkWqwoGQOgMIkKoJc6h8XA7krnAG3lWZIH9Hs";
//
//    //prod
//    public static final String MPESA_CONSUMER_SECRET="32h0MhSlB7lU0ZLtYNbjgAODHCybjLGneJJeD2noJtde3CRUEakZT3AcTxNIVloA";
//
//    //prod
//    public static final String MPESA_SHORTCODE="4904196";//4120093家宽
//
//    //prod
//    public static final String MPESA_PASS_KEY="648f7585d4cfb48677b0cb470b6257a1b9a648f94120a7717a5ca5ef909d3a4b";
//
//    //prod
//    public static final String MPESA_HOST="https://api.safaricom.co.ke";


//    consumer
//
//        key
//
    ///4904196

    public static final String MPESA_TRANSACTION_TYPE = "CustomerPayBillOnline";

    public static final String MPESA_TOKEN_RUL = "/oauth/v1/generate?grant_type=client_credentials";

    public static final String MPESA_PAY_REQUEST_URL="/mpesa/stkpush/v1/processrequest";

    public static final String MPESA_CALLBACK_URL = "https://api.hotspot.etnet.co.ke/hotspot/payCallback";

    public static final String MPESA_QUERY_URL = "/mpesa/stkpushquery/v1/query";

    public static final String MPESA_ACCOUNT_REFERENCE = "ET NET";

    public static final String MPESA_RETURN_MERCHANT_REQUEST_ID = "MerchantRequestID";

    public static final String MPESA_RETURN_CHECKOUT_REQUEST_ID = "CheckoutRequestID";

    public static final String MPESA_RETURN_RESPONSE_CODE="ResponseCode";

    public static final String MPESA_RETURN_ERROR_CODE="errorCode";

    public static final String MPESA_RETURN_ERROR_MSG="errorMessage";

    public static final String MPESA_RETURN_RESPONSE_DESC = "ResponseDescription";

    public static final String MPESA_RETURN_CUSTOMER_MSG = "CustomerMessage";

    public static final Integer NUMBER_ZERO = Integer.valueOf(0);

    public static final Integer USER_FREE_TRIAL_COUNT = Integer.valueOf(1);

    public static final String MPESA_CALLBACK_MERCHANT_REQUEST_ID = "MerchantRequestID";

    public static final String MPESA_CALLBACK_CHECKOUT_REQUEST_ID = "CheckoutRequestID";

    public static final String MPESA_CALLBACK_RESULT_CODE="ResultCode";

    public static final String MPESA_CALLBACK_RESULT_DESC="ResultDesc";

    public static final String MPESA_CALLBACK_METADATA = "CallbackMetadata";

    public static final String MPESA_CALLBACK_RECEIPTNUMBER = "MpesaReceiptNumber";

    public static final String MPESA_CALLBACK_AMOUNT = "Amount";

    public static final String MPESA_CALLBACK_TRANSACTIONDATE = "TransactionDate";

    public static final String MPESA_CALLBACK_STK = "stkCallback";

    public static final String DATE_FORMAT_YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

    public static final String COUNTRY_CODE = "254";

    public static final Integer API_PAYSTATUS_ALL_SUCC = Integer.valueOf(0);

    public static final Integer API_PAYSTATUS_PAY_FAIL = Integer.valueOf(1);

    public static final Integer API_PAYSTATUS_SYNCMKT_FAIL = Integer.valueOf(2);

    public static final Integer API_PAYSTATUS_NO_CALLBACK = Integer.valueOf(3);

    public static final Integer API_PAYSTATUS_PAY_SUCC_NO_SUBDATA = Integer.valueOf(4);

    public static final String API_PAYSTATUS_PAY_FAIL_MSG = "Pay failed. Please try again.";

    public static final String API_PAYSTATUS_SYNCMKT_FAIL_MSG = "Pay successful. If you can't use the internet, please contact customer service.";

    public static final String API_PAYSTATUS_NO_CALLBACK_MSG = "Waiting Mpesa confirm.";

    public static final String API_PAYSTATUS_PAY_SUCC_NO_SUBDATA_MSG = "Pay successful. If you can't use the internet, please contact customer service.";

    public static final Integer PAYMENT_UPDATE_STATUS_METHOD_INIT = Integer.valueOf(0);

    public static final Integer PAYMENT_UPDATE_STATUS_METHOD_MPESA_QUERY = Integer.valueOf(2);

    public static final Integer PAYMENT_UPDATE_STATUS_METHOD_CALLBACK = Integer.valueOf(1);

    public static final String DATE_FORMAT_YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    public static final String DATE_FORMAT_YYYY_MM_DD = "yyyy-MM-dd";

    public static final Integer MYSQL_VARCHAR_SIZE_250 = 250;

    public static final Integer MYSQL_VARCHAR_SIZE_990 = 990;

    public static final Integer POINT_TYPE_INVITE = Integer.valueOf(1);

    public static final Integer POINT_TYPE_BUY_REWARD = Integer.valueOf(2);

    public static final Integer POINT_TYPE_CONSUME = Integer.valueOf(3);

    public static final String AFRICAS_TALKING_USERNAME = "ETSMS";

    public static final String AFRICAS_TALKING_SENDER = "ETNET";

    public static final String AFRICAS_TALKING_APIKEY = "770ca64803deec2cd7885a40b7f36d0f33ab5156a65d181f5e60abcc46e471ac";

    public static final Integer USER_IS_REGISTER_YES = Integer.valueOf(1);

    public static final Integer USER_IS_REGISTER_NO = Integer.valueOf(0);

    public static final Integer ADMIN_TOKEN_EXPIRE_TIME = 4 * 60 * 60 * 1000;

    public static final Integer USER_TOKEN_EXPIRE_TIME = 20 * 24 * 60 * 60 * 1000;

    public static final Integer SYNC_MKT_MAX_TIMES = Integer.valueOf(3);

    public static final String RADIUS_ADD_USER="/radius/addUser";

    public static final String RADIUS_ADD_PRODUCT ="/radius/addProduct";

    public static final Integer RADIUS_USER_ALREADY_EXIST = Integer.valueOf(3001);

    public static final Integer YES = Integer.valueOf(1);

    public static final Integer NO = Integer.valueOf(0);

}

package com.et.hotspot.controller;

import com.africastalking.AfricasTalking;
import com.africastalking.SmsService;
import com.africastalking.sms.Recipient;
import com.alibaba.fastjson.JSONObject;
import com.et.hotspot.common.*;
import com.et.hotspot.dto.PageResponse;
import com.et.hotspot.dto.RealtimeFilterData;
import com.et.hotspot.dto.SendSmsCodeRequest;
import com.et.hotspot.entity.Payment;
import com.et.hotspot.entity.RealtimeStat;
import com.et.hotspot.mapper.PaymentMapper;
import com.et.hotspot.mapper.RealtimeStatMapper;
import com.et.hotspot.mapper.UserMapper;
import com.et.hotspot.service.AdminService;
import com.et.hotspot.service.HotspotService;
import com.et.hotspot.service.MikrotikService;
import com.et.hotspot.utils.JwtUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.mysql.cj.util.StringUtils;
import io.jsonwebtoken.Claims;
import me.legrange.mikrotik.ApiConnectionException;
import me.legrange.mikrotik.MikrotikApiException;
import okhttp3.*;

//import okhttp3.Address;
import org.apache.http.client.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import me.legrange.mikrotik.ApiConnection;
import org.tinyradius.packet.AccessRequest;
import org.tinyradius.packet.RadiusPacket;
import org.tinyradius.util.RadiusClient;

import javax.net.SocketFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

//查询套餐
//付费
//付费回调
//断开无线再连接，查询是否已购买，并且套餐仍然有效
//到路由添加用户，添加套餐，用户登录
//购买套餐（添加用户，记录mac，ip）
//cookies中token生成逻辑：手机号：付费金额：套餐id：时间
//


@Controller
//@Api(tags = "OmsCompanyAddressController", description = "收货地址管理")
@RequestMapping("/test")
public class TestController {
    private static final Logger log = LoggerFactory.getLogger(TestController.class);
    @Autowired
    private UserMapper userMapper;

    private static String HOST = "10.23.101.2";

    private String USERNAME = "admin";

    private String PASSWORD = "pass";

    private Integer TIMEOUT = 5000;

    private String MPESA_CONSUMER_KEY = "AIEEelrVGQ2RPTi9uCNOBC6iSlIX4zuSPOUpEAEh0cQiBYS8";

    private String MPESA_CONSUMER_SECRET = "gs1xYoSkxuTSMF0x6AODQuwN9lLza66ZGGWqQKAD8R2vP64OldLYN9LyIceq5Vsj";

    private String MPESA_SHORTCODE = "174379";

    private String MPESA_PASS_KEY = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919";

    private String MPESA_HOST = "https://sandbox.safaricom.co.ke";

    private String MPESA_BASE_URL = "/mpesa/stkpush/v1/processrequest";
    public static final String MPESA_TRANSACTION_TYPE = "CustomerPayBillOnline";
    public static final String MPESA_TOKEN_RUL = "/oauth/v1/generate?grant_type=client_credentials";
    public static final String YEAR_MONTH_DAY = "yyyy-MM-dd";
    public static final String YEAR_MONTH_DAY_CN = "yyyy年MM月dd日";
    public static final String HOUR_MINUTE_SECOND = "HH:mm:ss";
    public static final String HOUR_MINUTE_SECOND_CN = "HH时mm分ss秒";
    public static final String YEAR = "yyyy";
    public static final String MONTH = "MM";
    public static final String DAY = "dd";
    public static final String WEEK = "E";
    public static final String HOUR = "HH";
    public static final String MINUTE = "mm";
    public static final String SECOND = "ss";
    public static final String MILLISECOND = "SSS";


    @Autowired
    private Environment env;

    @Autowired
    private MikrotikService mikrotikService;

    @Autowired
    RealtimeStatMapper realtimeStatMapper;

    @Autowired
    PaymentMapper paymentMapper;

    @Autowired
    private AdminService adminService;

    @Autowired
    private HotspotService hotspotService;

//    @Autowired
//    private PaymentMapper paymentMapper;

    @RequestMapping(value = "/test", method = RequestMethod.GET)
    @ResponseBody
    public Object test() throws IOException, HotspotException, InterruptedException, ParseException, MikrotikApiException {
        JSONObject requestJson = new JSONObject();
        requestJson.put("userName", "test10");
        log.debug("radius request body:{}", requestJson);
        RequestBody requestBody = RequestBody.create(MediaType.parse(Constants.HTTP_HEADER_CONTENTTYPE_JSON), requestJson.toString());

        Request request_post = new Request.Builder()
                .url(env.getProperty("radius.host") + Constants.RADIUS_ADD_USER)
                .method(Constants.HTTP_METHOD_POST, requestBody)
                .addHeader(Constants.HTTP_HEADER_CONTENTTYPE, Constants.HTTP_HEADER_CONTENTTYPE_JSON)
//                .addHeader(Constants.HTTP_HEADER_AUTHORIZATION, "")
                .build();
        log.debug("radius request params:{}", request_post);
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        JSONObject radiusResponseJson = null;
        try {
            Response radiusResponse = client.newCall(request_post).execute();
            radiusResponseJson = JSONObject.parseObject(radiusResponse.body().string());
        } catch (IOException e) {
            throw new HotspotException(ErrorCode.RADIUS_ADD_USER_FAILED, e);
        }
        log.debug("radius addUser end", radiusResponseJson.toString());
//        ApiConnection con = ApiConnection.connect("192.168.1.2"); // connect to router
//        con.setTimeout(TIMEOUT);
//        con.login(USERNAME, "admin");
//        String userLoginCommand = Constants.MKT_USER_LOGIN_URL + " user=kang" + " password=kang";
//        userLoginCommand = userLoginCommand + " mac-address=" + "10:82:3D:7C:C8:F6";
//
//        userLoginCommand = userLoginCommand + " ip=" + "10.10.255.251";
//
//        List<Map<String, String>> userLoginResponse = null;
//        try {
//            userLoginResponse = con.execute(userLoginCommand);
//            log.debug("user login response :{}", userLoginResponse);
//        } catch (MikrotikApiException e) {
//            log.error("sync login 2 mkt exception:{}", e);
//            throw new HotspotException(ErrorCode.MKT_USER_LOGIN_FAILED, e);
//        }

        try {
//            String radiusServer = "161.97.149.22"; // FreeRADIUS 服务器
//            String secret = "testing123";         // RADIUS 共享密钥
//            String username = "kang";         // 用户名
//            String password = "kang";         // 密码
//
//            RadiusClient client = new RadiusClient(radiusServer, secret);
//            AccessRequest request = new AccessRequest(username, password);
////            request.setAttribute("NAS-IP-Address", "192.168.1.1");
//
//            RadiusPacket response = client.authenticate(request);
//            if (response.getPacketType() == RadiusPacket.ACCESS_ACCEPT) {
//                System.out.println("✅ 认证成功");
//            } else {
//                System.out.println("❌ 认证失败");
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }

//        SendSmsCodeRequest sendSmsCodeRequest = new SendSmsCodeRequest();
//        List<String> phoneNumbers = new ArrayList<>();
//        phoneNumbers.add("0798789709");
//        phoneNumbers.add("0768999998");
//        phoneNumbers.add("0740608599");
//        phoneNumbers.add("0701330765");
//        phoneNumbers.add("0701925186");
//        phoneNumbers.add("0797397929");

//        for (int i = 0; i < 20; i++){
//            sendSmsCodeRequest.setPhoneNumber("0798789709");
//            Thread.sleep(5000);
//            hotspotService.sendSmsCode(sendSmsCodeRequest);
//        }
//        String beginAt = "2025-02-22 00:00:00";
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//        Date beginAtDate = sdf.parse(beginAt);
//        log.debug("beginAt:{}", beginAtDate);
//
//        String endAt = "2025-02-22 23:59:00";
//        Date endAtDate = sdf.parse(endAt);
//        log.debug("endAtDate:{}", endAtDate);
//
//        Integer revenue  = paymentMapper.calRevenueByCond(2, 3, beginAtDate, endAtDate);
//        log.debug("revenue:{}", revenue);
//        if (null == revenue){
//            revenue = 0;
//        }
        return CommonResult.success(radiusResponseJson);
//
//        AfricasTalking account = AfricasTalking.getService(AfricasTalking.SERVICE_APPLICATION);
//        try {
//            System.out.println(account.fetchAccount().balance);
//        } catch (Exception e) {
//            System.err.println("Error fetching account balance: " + e.getMessage());
//        }

//        return result;
//        String content1 = "123456789";
//        String content2 = "Profile Sync Mkt(0:no, 1:yes, 2:failed), Profile Sync Mkt Error,Login Sync Mkt(0:no, 1:yes, 2:failed), Login Sync Mkt Error, Effective At, Expire At, Login At, Mac, IPProfile Sync Mkt(0:no, 1:yes, 2:failed), Profile Sync Mkt Error,Login Sync Mkt(0:no, 1:yes, 2:failed), Login Sync Mkt Error, Effective At, Expire At, Login At, Mac, IP";
//        result.put("content1", Utils.subString(content1, 255));
//        result.put("content2", Utils.subString(content2, 255));
//        String token = JwtUtils.genToken("kang");
//        Claims claims = JwtUtils.parseToken(token);
//        result.put("token", token);
//        result.put("claims", claims.toString());
//        LocalDateTime now = LocalDateTime.now();
//        LocalDateTime yesterday = now.minusDays(1);
//        ZoneId zoneId = ZoneId.systemDefault();
//        Date beginAt = Date.from(LocalDateTime.of(yesterday.toLocalDate(), LocalTime.MIN).atZone(zoneId).toInstant());
//        Date endAt = Date.from(LocalDateTime.of(now.toLocalDate(), LocalTime.MIN).atZone(zoneId).toInstant());
//        RealtimeFilterData realtimeFilterData = realtimeStatMapper.filterRealtimeStat(beginAt, endAt);
//        result.put("realtimeFilterData", realtimeFilterData.toString());

//        ApiConnection con = mikrotikService.getApiConnection();
//        String activeUserCountCommand = Constants.MKT_ACTIVE_USER_COUNT_URL;
//        List<Map<String, String>> activeUserCountResponse = null; //php
//        try {
//            activeUserCountResponse = con.execute(activeUserCountCommand);
//            log.debug("active user count response :{}", activeUserCountResponse);
//        } catch (MikrotikApiException e) {
//            log.error("active user count exception:{}", e);
//            throw new HotspotException(ErrorCode.MKT_ACTIVE_USER_COUNT_FAILED, e);
//        }

//        String monitorTrafficCommand = Constants.MKT_MONITOR_TRAFFIC_URL;
//        String apiConnectCountCommand = Constants.MKT_API_CONNECT_COUNT_URL;
//        String activeUserCountCommand = Constants.MKT_ACTIVE_USER_COUNT_URL;
////        List<Map<String, String>> realtimeStatResponse = null; //php
//        try {
//            RealtimeStat realtimeStat = new RealtimeStat();
//
//            List<Map<String, String>>  realtimeStatResponse = con.execute(monitorTrafficCommand);
//            log.debug("interface stats:{}", realtimeStatResponse);
//            for (Map<String, String> eachMap : realtimeStatResponse) {
//                log.debug("eachMap:{}", eachMap);
//                for (Map.Entry<String, String> entry : eachMap.entrySet()) {
////                    System.out.println("Key:" + entry.getKey() + "===Value:" + entry.getValue());
//                    if ("rx-bits-per-second".equals(entry.getKey())) {
//                        realtimeStat.setRxBit(Long.valueOf(entry.getValue()));
//                    }
//                    if ("rx-packets-per-second".equals(entry.getKey())) {
//                        realtimeStat.setRxPacket(Long.valueOf(entry.getValue()));
//                    }
//                    if ("tx-bits-per-second".equals(entry.getKey())) {
//                        realtimeStat.setTxBit(Long.valueOf(entry.getValue()));
//                    }
//                    if ("tx-packets-per-second".equals(entry.getKey())) {
//                        realtimeStat.setTxPacket(Long.valueOf(entry.getValue()));
//                    }
//                    if ("fp-rx-bits-per-second".equals(entry.getKey())) {
//                        realtimeStat.setFpRxBit(Long.valueOf(entry.getValue()));
//                    }
//                    if ("fp-rx-packets-per-second".equals(entry.getKey())) {
//                        realtimeStat.setFpRxPacket(Long.valueOf(entry.getValue()));
//                    }
//                    if ("fp-tx-bits-per-second".equals(entry.getKey())) {
//                        realtimeStat.setFpTxBit(Long.valueOf(entry.getValue()));
//                    }
//                    if ("fp-tx-packets-per-second".equals(entry.getKey())) {
//                        realtimeStat.setFpTxPacket(Long.valueOf(entry.getValue()));
//                    }
//                    if ("tx-queue-drops-per-second".equals(entry.getKey())) {
//                        realtimeStat.setTxQueueDrop(Long.valueOf(entry.getValue()));
//                    }
//                }
//
//            }
//            List<Map<String, String>> activeUserCountResponse  =con.execute(activeUserCountCommand);
//            log.debug("activeUserCountResponse:{}", activeUserCountResponse);
//
//            for (Map<String, String> eachMap : activeUserCountResponse) {
//                log.debug("eachMap:{}", eachMap);
//                for (Map.Entry<String, String> entry : eachMap.entrySet()) {
//                    if ("ret".equals(entry.getKey())){
//                        realtimeStat.setActiveUserCount(Integer.valueOf(entry.getValue()));
//                    }
//                }
//            }
//
//            List<Map<String, String>> apiConnectCountResponse  =con.execute(apiConnectCountCommand);
//
//            log.debug("apiConnectCountResponse:{}", apiConnectCountResponse);
//            for (Map<String, String> eachMap : apiConnectCountResponse) {
//                log.debug("eachMap:{}", eachMap);
//                for (Map.Entry<String, String> entry : eachMap.entrySet()) {
//                    if ("ret".equals(entry.getKey())){
//                        realtimeStat.setApiConnectCount(Integer.valueOf(entry.getValue()));
//                    }
//                }
//            }
//            realtimeStat.setCreateAt(new Date());
//            realtimeStatMapper.insert(realtimeStat);
//
////            log.debug("active user count response :{}", realtimeStatResponse);
//        } catch (MikrotikApiException e) {
////            log.error("active user count exception:{}", e);
//            throw new HotspotException(ErrorCode.MKT_INTERFACE_STATS_FAILED, e);
//        }finally {
//            con.close();
//        }


//        result.put("env", env.getProperty("mpesa.host"));

//        try {
//            // 配置SNMP目标设备信息
//            String ipAddress = "192.168.1.1";
//            String port = "161";
//            String community = "public"; // 通信团体名称
//            String oidValue = "1.3.6.1.4.1.2011.6.139.13.1.2.66"; // OID，例如AP当前磁盘使用率。
//
//            // 创建目标地址
//            Address targetAddress = GenericAddress.parse("udp:" + ipAddress + "/" + port);
//            CommunityTarget target = new CommunityTarget();
//            target.setCommunity(new OctetString(community));
//            target.setAddress(targetAddress);
//            target.setVersion(SnmpConstants.version2c);
//            target.setTimeout(3000);
//            target.setRetries(2);
//
//            // 创建TransportMapping
//            TransportMapping<UdpAddress> transport = new DefaultUdpTransportMapping();
//            transport.listen();
//
//            // 创建Snmp实例
//            Snmp snmp = new Snmp(transport);
//
//            // 创建PDU
//            PDU pdu = new PDU();
//            pdu.add(new VariableBinding(new OID(oidValue)));
//            pdu.setType(PDU.GET);
//
//            // 发送请求并获取响应
//            ResponseEvent responseEvent = snmp.get(pdu, target);
//
//            // 解析响应
//            if (responseEvent != null && responseEvent.getResponse() != null) {
//                PDU responsePDU = responseEvent.getResponse();
//                if (responsePDU.getErrorStatus() == PDU.noError) {
//                    VariableBinding vb = responsePDU.get(0);
//                    System.out.println("OID: " + vb.getOid());
//                    System.out.println("Value: " + vb.getVariable());
//                } else {
//                    System.err.println("Error: " + responsePDU.getErrorStatusText());
//                }
//            } else {
//                System.err.println("No response from target.");
//            }
//
//            // 关闭SNMP会话
//            snmp.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }


//        return result;
    }

    @RequestMapping(value = "/mkt", method = RequestMethod.GET)
    @ResponseBody
    public Object mkt() throws MikrotikApiException, ApiConnectionException {
///user-manager/user-profile/add
        try {
            ApiConnection con = ApiConnection.connect(HOST); // connect to router
            con.setTimeout(TIMEOUT);
            con.login(USERNAME, PASSWORD); // log in to router
            System.out.println("====login success====");
            List<Map<String, String>> addUserResponse = con.execute("/user-manager/user/add name=Akang6 disabled=no password=798789709 shared-users=1"); //php
            System.out.println("====add user====");
            for (Map<String, String> map : addUserResponse) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    System.out.println("Key:" + entry.getKey() + "===Value:" + entry.getValue());
                }
            }
            List<Map<String, String>> setProfileResponse = con.execute("/user-manager/user-profile/add user=Akang6 profile=10SH"); //php
            System.out.println("====set user profile====");
            for (Map<String, String> map : setProfileResponse) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    System.out.println("Key:" + entry.getKey() + "===Value:" + entry.getValue());
                }
            }
            List<Map<String, String>> userLoginResponse = con.execute("/ip/hotspot/active/login user=Akang6 password=798789709 mac-address='4e:44:8e:83:fb:03' ip='10.23.101.228'"); //php
            System.out.println("====user login====");
            for (Map<String, String> map : userLoginResponse) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    System.out.println("Key:" + entry.getKey() + "===Value:" + entry.getValue());
                }
            }

//            $addRequest = new RouterOSRequest('/user-manager/user/add');
//            $addRequest
//                    ->setArgument('disabled', 'no')
//                ->setArgument('name', $customer->name)
//                ->setArgument('password', $customer->phone_number)
//                ->setArgument('shared-users', $request->devices);
//
//            $response = $client->sendSync($addRequest);
        } catch (Exception e) {
            System.out.println(e);
            // 处理ExceptionType2类型的异常
        } finally {
//            con.close();
        }


        return "ok";
    }

    @RequestMapping(value = "/pay", method = RequestMethod.GET)
    @ResponseBody
    public Object pay() throws IOException, InterruptedException {
        String url = MPESA_HOST + MPESA_BASE_URL;
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        String auth = MPESA_CONSUMER_KEY + ":" + MPESA_CONSUMER_SECRET;

        String auth_encode = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        System.out.println(auth_encode);
        Request request = new Request.Builder()
                .url(MPESA_HOST + MPESA_TOKEN_RUL)
                .method("GET", null)
                .addHeader("Authorization", "Basic " + auth_encode)
                .build();
        System.out.println(request);
        Response response = client.newCall(request).execute();
        System.out.println("====get access_token====");
//        System.out.println(response.body().string());
        JSONObject jsonObject = JSONObject.parseObject(response.body().string());
        String accessToken = jsonObject.get("access_token").toString();
        System.out.println(jsonObject.get("access_token"));


        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMssHHmmss");
        String timeStamp = sdf.format(new Date());
        String password = MPESA_SHORTCODE + MPESA_PASS_KEY + timeStamp;

        String passwordEncode = Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8));

        MediaType mediaType = MediaType.parse("application/json");
        JSONObject requestJson = new JSONObject();
        requestJson.put("BusinessShortCode", URLEncoder.encode(MPESA_SHORTCODE, StandardCharsets.UTF_8));
        requestJson.put("Password", URLEncoder.encode(passwordEncode, StandardCharsets.UTF_8));
        requestJson.put("Timestamp", URLEncoder.encode(timeStamp, StandardCharsets.UTF_8));
        requestJson.put("TransactionType", URLEncoder.encode(MPESA_TRANSACTION_TYPE, StandardCharsets.UTF_8));

        requestJson.put("Amount", URLEncoder.encode("1", StandardCharsets.UTF_8));
        requestJson.put("PartyA", URLEncoder.encode("254798789709", StandardCharsets.UTF_8));
        requestJson.put("PartyB", URLEncoder.encode(MPESA_SHORTCODE, StandardCharsets.UTF_8));
        requestJson.put("PhoneNumber", URLEncoder.encode("254798789709", StandardCharsets.UTF_8));
        requestJson.put("CallBackURL", "https://task.etnet.co.ke/api/payment-callback");
        requestJson.put("AccountReference", URLEncoder.encode("Elephant Technologies", StandardCharsets.UTF_8));
        requestJson.put("TransactionDesc", URLEncoder.encode("Test kang", StandardCharsets.UTF_8));

        RequestBody body = RequestBody.create(mediaType, requestJson.toString());
        Request request_post = new Request.Builder()
                .url(MPESA_HOST + MPESA_BASE_URL)
                .method("POST", body)
                .addHeader("content-type", "application/json")
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();


        Response response_post = client.newCall(request_post).execute();
        System.out.println("====send post====");
        System.out.println(request_post);
        System.out.println(request_post.body().toString());
        System.out.println(response_post);
        System.out.println(response_post.body().string());

        return null;
    }


    protected void connect() throws Exception {
        con = ApiConnection.connect(SocketFactory.getDefault(), HOST, ApiConnection.DEFAULT_PORT, 2000);
        con.login(USERNAME, PASSWORD);
    }

    protected void disconnect() throws Exception {
        con.close();
    }

    protected ApiConnection con;
}

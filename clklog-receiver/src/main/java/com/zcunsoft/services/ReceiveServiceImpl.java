// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

package com.zcunsoft.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.zcunsoft.cfg.KafkaProducerSetting;
import com.zcunsoft.cfg.ReceiverSetting;
import com.zcunsoft.cfg.RedisConstsConfig;
import com.zcunsoft.handlers.ConstsDataHolder;
import com.zcunsoft.model.ProjectSetting;
import com.zcunsoft.model.RawMessage;
import com.zcunsoft.model.Response;
import com.zcunsoft.model.enums.ErrorType;
import com.zcunsoft.util.GZIPUtils;
import com.zcunsoft.util.ObjectMapperUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.InetAddress;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 接收服务.
 */
@Service
public class ReceiveServiceImpl implements IReceiveService {

    /**
     * 缓存.
     */
    private final ConstsDataHolder constsDataHolder;

    /**
     * 服务日志工具.
     */
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * 接收日志工具.
     */
    private final Logger storeLogger = LogManager.getLogger("store");

    /**
     * json工具.
     */
    private final ObjectMapperUtil objectMapper;

    /**
     * redis template.
     */
    private final StringRedisTemplate queueRedisTemplate;

    /**
     * 项目配置模型 TypeReference.
     */
    private final TypeReference<HashMap<String, ProjectSetting>> htProjectSettingTypeReference = new TypeReference<HashMap<String, ProjectSetting>>() {
    };


    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * redis常量配置.
     */
    private final RedisConstsConfig redisConstsConfig;


    private final KafkaProducerSetting kafkaProducerSetting;

    private final ReceiverSetting receiverSetting;

    private final ThreadLocal<DateFormat> yMdHmsSFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS"));
    /**
     * 初始化.
     *
     * @param constsDataHolder       the consts data holder
     * @param objectMapper           the object mapper
     * @param queueRedisTemplate     the queue redis template
     * @param redisConstsConfig      the redis consts config
     */
    public ReceiveServiceImpl(ConstsDataHolder constsDataHolder, ObjectMapperUtil objectMapper, StringRedisTemplate queueRedisTemplate, KafkaTemplate<String, String> kafkaTemplate, RedisConstsConfig redisConstsConfig, KafkaProducerSetting kafkaProducerSetting, ReceiverSetting receiverSetting) {
        this.objectMapper = objectMapper;
        this.queueRedisTemplate = queueRedisTemplate;
        this.constsDataHolder = constsDataHolder;
        this.kafkaTemplate = kafkaTemplate;
        this.redisConstsConfig = redisConstsConfig;
        this.kafkaProducerSetting = kafkaProducerSetting;
        this.receiverSetting = receiverSetting;
    }

    @Override
    public Response extractLog(RawMessage rawMessage, HttpServletRequest request) {
        ErrorType type = ErrorType.Success;
        String reason = "";

        if (rawMessage == null) {
            type = ErrorType.RAW_MESSAGE_EMPTY;
        }
        if (type.equals(ErrorType.Success)) {
            rawMessage.setReceiveTime(yMdHmsSFORMAT.get().format(System.currentTimeMillis()));
            String ip = getIpAddr(request);
            rawMessage.setClientIp(ip);
            /* 判断请求中的项目编码是否在项目配置hash表 */
            if (rawMessage.getProject() == null || !constsDataHolder.getHtProjectSetting().containsKey(rawMessage.getProject())) {
                type = ErrorType.PROJECT_NOT_EXIST;
            }
        }

        if (type.equals(ErrorType.Success)) {
            String bodyString = getBodyString(request);
            if (StringUtils.isNotBlank(bodyString)) {
                String[] bodyStringList = bodyString.split("&");
                /* 解析各参数值 */
                for (String s : bodyStringList) {
                    String[] elm = s.split("=");
                    if (elm[0].equals("data_list")) {
                        rawMessage.setData_list(elm[1]);
                    } else if (elm[0].equals("data")) {
                        rawMessage.setData(elm[1]);
                    } else if (elm[0].equals("crc")) {
                        rawMessage.setCrc(elm[1]);
                    } else if (elm[0].equals("gzip")) {
                        rawMessage.setGzip(elm[1]);
                    } else if (elm[0].equals("ext")) {
                        rawMessage.setExt(elm[1]);
                    }
                }
            }
            try {
                /* 从额外信息中获取crc */
                if (StringUtils.isNotBlank(rawMessage.getExt())) {
                    String ext = URLDecoder.decode(rawMessage.getExt(), StandardCharsets.UTF_8.toString());
                    String[] extArr = ext.split("&");
                    for (String s : extArr) {
                        String[] elm = s.split("=");
                        if (elm[0].equals("crc")) {
                            rawMessage.setCrc(elm[1]);
                        }
                    }
                }
                /* 从参数data_list或data中解码日志数据 */
                if (rawMessage.getData_list() != null) {
                    rawMessage.setData_list(extractData(rawMessage.getData_list(), rawMessage.getGzip()));
                } else if (rawMessage.getData() != null) {
                    rawMessage.setData(extractData(rawMessage.getData(), rawMessage.getGzip()));
                } else {
                    logger.error("data为空");
                    type = ErrorType.PARSE_DATA_FAILED;
                    reason = "data或data_list为空";
                }
                if (type.equals(ErrorType.Success)) {
                    /* 获取UA */
                    String ua = request.getHeader("user-agent");
                    if (ua == null) {
                        ua = request.getHeader("User-Agent");
                    }
                    rawMessage.setUa(ua);

                    if (receiverSetting.isEnableWriteLogFile()) {
                        /* 依据project，切换目录保存日志 */
                        ThreadContext.put("projectName", rawMessage.getProject());
                        String strRawMessage = objectMapper.writeValueAsString(rawMessage);
                        storeLogger.info(strRawMessage);
                    }
                    /* 保存日志到本地队列 */
                    constsDataHolder.getLogQueue().put(rawMessage);
                }
            } catch (Exception e) {
                String strRawMessage = rawMessage.toString();
                logger.error(strRawMessage, e);
                type = ErrorType.PARSE_DATA_FAILED;
            }
        }
        Response response = new Response();
        response.setType(type.getValue());
        response.setReason(reason);
        return response;
    }

    private String extractData(String rawString, String gzip) throws UnsupportedEncodingException {
        String decodedString;
        if (Pattern.matches(".*\\+.*|.*\\/.*|.*=.*", rawString)) {
            decodedString = rawString;
        } else {
            decodedString = URLDecoder.decode(rawString, StandardCharsets.UTF_8.toString());
        }

        String data = null;
        /* Base64解码日志数据 */
        Base64.Decoder decoder = Base64.getDecoder();
        byte[] byteArrayNEW = decoder.decode(decodedString);
        if ("1".equalsIgnoreCase(gzip)) {
            data = GZIPUtils.uncompressToString(byteArrayNEW);
        } else {
            data = new String(byteArrayNEW);
        }
        return data;
    }

    /**
     * 获取请求内容.
     *
     * @param request 请求信息
     * @return 内容 body string
     */
    private String getBodyString(HttpServletRequest request) {
        ServletInputStream servletInputStream = null;
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = null;
        try {
            servletInputStream = request.getInputStream();
            reader = new BufferedReader(new InputStreamReader((InputStream) servletInputStream, StandardCharsets.UTF_8));
            String line = "";
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            logger.error("read stream error", e);
        } finally {
            if (servletInputStream != null) {
                try {
                    servletInputStream.close();
                } catch (IOException e) {
                    logger.error("close stream error", e);
                }
            }
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    logger.error("close reader error", e);
                }
            }
        }
        return sb.toString();
    }

    /**
     * 获取客户端IP.
     *
     * @param request 请求信息
     * @return 客户端IP ip addr
     */
    private String getIpAddr(HttpServletRequest request) {
        String ipAddress = null;
        try {
            ipAddress = request.getHeader("x-forwarded-for");
            if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getHeader("Proxy-Client-IP");
            }
            if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getRemoteAddr();
                if (ipAddress.equals("127.0.0.1")) {

                    InetAddress inet = null;
                    try {
                        inet = InetAddress.getLocalHost();
                    } catch (UnknownHostException e) {
                        logger.error("get localhost error", e);
                    }
                    if (inet != null) {
                        ipAddress = inet.getHostAddress();
                    }
                }
            }
            if (ipAddress != null && ipAddress.length() > 15) {
                if (ipAddress.indexOf(",") > 0) {
                    ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
                }
            }
        } catch (Exception e) {
            ipAddress = "";
        }
        if (ipAddress == null) {
            ipAddress = "";
        }

        return ipAddress;
    }

    @Override
    public void loadProjectSetting() {
        try {
            HashMap<String, ProjectSetting> projectSettingHashMap = getProjectSetting();
            constsDataHolder.getHtProjectSetting().putAll(projectSettingHashMap);
        } catch (Exception ex) {
            logger.error("load ProjectSetting err", ex);
        }
    }

    /**
     * 获取项目配置.
     *
     * @return 项目配置
     */
    private HashMap<String, ProjectSetting> getProjectSetting() {
        HashMap<String, ProjectSetting> projectSettingHashMap = new HashMap<>();
        try {
            /* 从redis读取项目配置 */
            String projectSettingContent = queueRedisTemplate.opsForValue().get(redisConstsConfig.getProjectSettingKey());
            if (StringUtils.isNotBlank(projectSettingContent)) {
                projectSettingHashMap = objectMapper.readValue(projectSettingContent,
                        htProjectSettingTypeReference);
            }
        } catch (Exception ex) {
            logger.error("get ProjectSetting err", ex);
        }
        return projectSettingHashMap;
    }

    @Override
    public void enqueueKafka(List<RawMessage> rawMessageList) {
        for (RawMessage rawMessage : rawMessageList) {
            if (constsDataHolder.isKafkaHealth()) {
                try {
                    String strRawMessage = objectMapper.writeValueAsString(rawMessage);
                    sendKafkaMessage(kafkaProducerSetting.getTopic(), rawMessage.getClientIp(), strRawMessage);
                } catch (JsonProcessingException e) {

                }
            }
        }
    }

    private void sendKafkaMessage(String topic, String key, String data) {
        try {
            ProducerRecord<String, String> message = new ProducerRecord<String, String>(topic, key, data);
            kafkaTemplate.send(message);
        } catch (Exception ex) {
            constsDataHolder.setKafkaHealth(false);
            logger.error("enqueueKafka error", ex);
        }
    }


    @Override
    public void checkKafkaHealth() {
        try {
            ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(kafkaProducerSetting.getHealthTopic(),
                    "1");

            future.addCallback(o -> {
                constsDataHolder.setKafkaHealth(true);
                logger.info("checkKafkaHealth ok");
            }, err -> {
                constsDataHolder.setKafkaHealth(false);
                logger.error("checkKafkaHealth error", err);
            });
        } catch (Exception ex) {
            constsDataHolder.setKafkaHealth(false);
            logger.error("checkKafkaHealth error", ex);
        }
    }
}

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

package com.zcunsoft.clklog.processing;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.zcunsoft.clklog.processing.handlers.ConstsDataHolder;
import com.zcunsoft.clklog.processing.model.LogBean;
import com.zcunsoft.clklog.processing.model.ProjectSetting;
import com.zcunsoft.clklog.processing.model.RawMessage;
import com.zcunsoft.clklog.processing.model.Region;
import com.zcunsoft.clklog.processing.services.IProcessService;
import com.zcunsoft.clklog.processing.util.ExtractUtil;
import com.zcunsoft.clklog.processing.util.ObjectMapperUtil;
import com.zcunsoft.clklog.processing.util.TimeUtils;
import nl.basjes.parse.useragent.AbstractUserAgentAnalyzer;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AppTest {

    @Autowired
    private IProcessService processService;

    @Autowired
    private ConstsDataHolder constsDataHolder;

    @Resource
    private AbstractUserAgentAnalyzer userAgentAnalyzer;

    static HashMap<String, ProjectSetting> htForProjectSetting;

    private static final TypeReference<HashMap<String, ProjectSetting>> hashMapTypeReference = new TypeReference<HashMap<String, ProjectSetting>>() {
    };

    @BeforeAll
    protected static void setUp() throws Exception {
        String projectSettingContent = FileUtils.readFileToString(new File(System.getProperty("user.dir") + File.separator
                + "project-setting.json"), Charset.forName("GB2312"));

        ObjectMapperUtil objectMapper = new ObjectMapperUtil();
        try {
            htForProjectSetting = objectMapper.readValue(projectSettingContent,
                    hashMapTypeReference);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestExtractToLogBean() throws IOException {
        String test1 = "1704532084140,clklogapp,123456,null,0,222.73.108.159,{\"identities\":{\"$identity_cookie_id\":\"1a7cc28c-52e1-40bb-b506-d86cdcfd7361\"},\"distinct_id\":\"1a7cc28c-52e1-40bb-b506-d86cdcfd7361\",\"lib\":{\"$lib\":\"js\",\"$lib_method\":\"code\",\"$lib_version\":\"1.25.6\"},\"properties\":{\"$timezone_offset\":-480,\"$screen_height\":780,\"$screen_width\":360,\"$viewport_height\":691,\"$viewport_width\":360,\"$lib\":\"js\",\"$lib_version\":\"1.25.6\",\"$latest_traffic_source_type\":\"直接流量\",\"$latest_search_keyword\":\"未取到值_直接打开\",\"$latest_referrer\":\"\",\"$title\":\"你好\",\"$url\":\"https://app.clklogapp.com/?time=1704531493267&&event=bdstore#/all?tab=0\",\"$url_path\":\"/#/all\",\"$referrer_host\":\"app.clklogapp.com\",\"$referrer\":\"https://app.clklogapp.com/?time=1704531493267&&event=bdstore#/detail/?id=8a7581c78cd2f117018cd3bf5b941c19\",\"$viewport_position\":0,\"event_duration\":2.12,\"$is_first_day\":false,\"$latest_referrer_host\":\"\",\"$event_session_id\":\"18cddfe8ce25c40ecd1936b62f5685773254d28080018cddfe8ce3435\",\"$user_agent\":\"Mozilla/5.0 (Linux; Android 12; ANA-AN00 Build/HUAWEIANA-AN00; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/99.0.4844.88 Mobile Safari/537.36 Kuang/2.2.3\"},\"anonymous_id\":\"1a7cc28c-52e1-40bb-b506-d86cdcfd7361\",\"type\":\"track\",\"event\":\"$WebPageLeave\",\"time\":1704532083862,\"_track_id\":473513880,\"_flush_time\":1704532083880}";

        LogBean expected = new LogBean();
        expected.setKafkaDataTime("1704532084140");
        expected.setProjectName("clklogapp");
        expected.setProjectToken("123456");
        expected.setCrc("null");
        expected.setIsCompress("0");
        expected.setClientIp("222.73.108.159");
        expected.setCountry("中国");
        expected.setProvince("上海");
        expected.setCity("上海");
        expected.setDistinctId("1a7cc28c-52e1-40bb-b506-d86cdcfd7361");
        expected.setLogTime(Timestamp.valueOf("2024-01-06 17:08:03.862"));
        expected.setStatDate("2024-01-06");
        expected.setStatHour("17");
        expected.setFlushTime(1704532083880L);
        expected.setTypeContext("track");
        expected.setEvent("$WebPageLeave");
        expected.setTime(1704532083862L);
        expected.setTrackId("473513880");
        expected.setIdentityCookieId("1a7cc28c-52e1-40bb-b506-d86cdcfd7361");
        expected.setLib("js");
        expected.setLibMethod("code");
        expected.setLibVersion("1.25.6");
        expected.setTimezoneOffset("-480");
        expected.setScreenHeight("780");
        expected.setScreenWidth("360");
        expected.setViewportHeight("691");
        expected.setViewportWidth("360");
        expected.setReferrer("https://app.clklogapp.com/?time=1704531493267&&event=bdstore#/detail/?id=8a7581c78cd2f117018cd3bf5b941c19");
        expected.setUrl("https://app.clklogapp.com/?time=&&event=bdstore#/all?tab=0");
        expected.setUrlPath("/#/all");
        expected.setTitle("你好");
        expected.setLatestSearchKeyword("未取到值_直接打开");
        expected.setLatestTrafficSourceType("直接流量");
        expected.setIsFirstDay("false");
        expected.setReferrerHost("app.clklogapp.com");
        expected.setBrand("Huawei");
        expected.setBrowser("Chrome Webview");
        expected.setBrowserVersion("Chrome Webview 99.0.4844.88");
        expected.setLatitude(0.0);
        expected.setLongitude(0.0);
        expected.setManufacturer("Huawei");
        expected.setModel("Huawei ANA-AN00");
        expected.setOs("Android");
        expected.setOsVersion("Android 12");
        expected.setUserAgent("Mozilla/5.0 (Linux; Android 12; ANA-AN00 Build/HUAWEIANA-AN00; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/99.0.4844.88 Mobile Safari/537.36 Kuang/2.2.3");
        expected.setViewportPosition(0);
        expected.setEventDuration(2.12);
        expected.setIsLogined(0);
        expected.setEventSessionId("18cddfe8ce25c40ecd1936b62f5685773254d28080018cddfe8ce3435");
        expected.setCreateTime("2024-01-05 17:08:04");
        expected.setRawUrl("https://app.clklogapp.com/?time=1704531493267&&event=bdstore#/all?tab=0");
        expected.setAnonymousId("1a7cc28c-52e1-40bb-b506-d86cdcfd7361");
        expected.setIsFirstDayOfFrontend("false");
        Object[] expectedArr = getFiledsInfo(expected).toArray();

        String[] arr = test1.split(",", -1);
        String jsonContext = test1.substring(arr[0].length() + arr[1].length() + arr[2].length() + arr[3].length() + arr[4].length() + arr[5].length() + 6);
        RawMessage rawMessage = new RawMessage();
        rawMessage.setProject(arr[1]);
        rawMessage.setToken(arr[2]);
        rawMessage.setCrc(arr[3]);
        rawMessage.setGzip(arr[4]);
        rawMessage.setClientIp(arr[5]);
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();
        JsonNode json = objectMapper.readTree(jsonContext);

        // 读取projectSetting
        ProjectSetting projectSetting = ExtractUtil.getProjectSetting(constsDataHolder.getGlobalAppCode(), arr[1], htForProjectSetting);

        // clientIp地域分析
        Region region = processService.analysisRegionFromIpBaseOnIp2Loc(arr[5]);
        Map<String, String> cityMap = new HashMap<>();
        cityMap.put("cn", "中国");
        cityMap.put("cn_shanghai", "上海");
        cityMap.put("cn_shanghai_shanghai", "上海");
        region = ExtractUtil.translateRegion(region, cityMap);

        // 手机型号品牌对照表
        Map<String, String> htForPhoneModelBrand = new HashMap<>();

        LogBean logBean = ExtractUtil.extractToLogBean(json, userAgentAnalyzer, projectSetting, region, htForPhoneModelBrand, rawMessage);
        logBean.setKafkaDataTime(arr[0]);
        logBean.setProjectName(arr[1]);
        logBean.setProjectToken(arr[2]);
        logBean.setCrc(arr[3]);
        logBean.setIsCompress(arr[4]);
        logBean.setClientIp(arr[5]);
        logBean.setCreateTime(expected.getCreateTime());
        logBean.setLogId(null);
        logBean.setMapProp(null);
        logBean.setOriginalProperties(new ArrayList<>());
        Object[] actualArr = getFiledsInfo(logBean).toArray();

        List<DynamicTest> dynamicTestList = new ArrayList<>();
        dynamicTestList.add(dynamicTest("test1 extractToLogBean dynamic test", () -> Assertions.assertArrayEquals(expectedArr, actualArr, "ok")));

        return dynamicTestList;
    }

    private Object getFieldValueByName(String fieldName, Object o) {
        try {
            String firstLetter = fieldName.substring(0, 1).toUpperCase();
            String getter = "get" + firstLetter + fieldName.substring(1);
            Method method = o.getClass().getMethod(getter, new Class[]{});
            Object value = method.invoke(o, new Object[]{});
            if (value != null) {
                value = value.toString();
            }
            return value;
        } catch (Exception e) {
            return null;
        }
    }

    private List<Object> getFiledsInfo(Object o) {
        Field[] fields = o.getClass().getDeclaredFields();
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < fields.length; i++) {
            list.add(getFieldValueByName(fields[i].getName(), o));
        }
        return list;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestAnalysisRegionFromIp() {
        String testIp = "222.73.108.159";

        Region region = processService.analysisRegionFromIpBaseOnIp2Loc(testIp);
        Map<String, String> cityMap = new HashMap<>();
        cityMap.put("cn", "中国");
        cityMap.put("cn_shanghai", "上海");
        cityMap.put("cn_shanghai_shanghai", "上海");
        region = ExtractUtil.translateRegion(region, cityMap);
        Object[] actualArr = getFiledsInfo(region).toArray();

        Region expected = new Region();
        expected.setClientIp(testIp);
        expected.setCountry("中国");
        expected.setProvince("上海");
        expected.setCity("上海");
        Object[] expectedArr = getFiledsInfo(expected).toArray();

        List<DynamicTest> dynamicTestList = new ArrayList<>();
        dynamicTestList.add(dynamicTest("test1 analysisRegionFromIp dynamic test", () -> Assertions.assertArrayEquals(expectedArr, actualArr, "ok")));

        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestAnalysisRegionFromIp_V6() throws IOException {
        String testIp = "2408:8411:5471:ac55:c4f2:1eff:fe98:bec7";

        Region region = processService.analysisRegionFromIpBaseOnIp2Loc(testIp);
        Map<String, String> cityMap = new HashMap<>();
        cityMap.put("cn", "中国");
        cityMap.put("cn_shanghai", "上海");
        cityMap.put("cn_shanghai_shanghai", "上海");
        region = ExtractUtil.translateRegion(region, cityMap);
        Object[] actualArr = getFiledsInfo(region).toArray();

        Region expected = new Region();
        expected.setClientIp(testIp);
        expected.setCountry("中国");
        expected.setProvince("上海");
        expected.setCity("上海");
        Object[] expectedArr = getFiledsInfo(expected).toArray();

        List<DynamicTest> dynamicTestList = new ArrayList<>();
        dynamicTestList.add(dynamicTest("test1 analysisRegionFromIp dynamic test", () -> Assertions.assertArrayEquals(expectedArr, actualArr, "ok")));

        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestParseUrlPath() throws IOException {
        List<DynamicTest> dynamicTestList = new ArrayList<>();

        File file = new File("src/test/resources/urlpath_test.txt");

        List<String> urlList = Files.readAllLines(file.toPath());

        ProjectSetting projectSetting = new ProjectSetting();
        projectSetting.setExcludedUrlParams("r\ntime\nt\ntimestamp\nopen");
        projectSetting.setUriPathRules("{OrderID},(?<=Order/)[\\d]+");
        projectSetting.setPathRuleList(ExtractUtil.extractPathRule(projectSetting.getUriPathRules()));
        for (int i = 0; i < urlList.size(); i++) {
            String[] array = urlList.get(i).split(",", -1);
            String parsed = ExtractUtil.parseUrlPath(projectSetting, array[0]);
            dynamicTestList.add(dynamicTest("test" + i, () -> Assertions.assertEquals(array[1], parsed, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestParseUrl() throws IOException {
        List<DynamicTest> dynamicTestList = new ArrayList<>();
        File file = new File("src/test/resources/url_test.txt");
        List<String> urlList = Files.readAllLines(file.toPath());

        String excludeParams = "r\ntime\nt\ntimestamp\nopen";

        ProjectSetting projectSetting = new ProjectSetting();
        projectSetting.setExcludedUrlParams(excludeParams);
        projectSetting.setUriPathRules("{OrderID},(?<=Order/)[\\d]+");
        projectSetting.setPathRuleList(ExtractUtil.extractPathRule(projectSetting.getUriPathRules()));

        for (int i = 0; i < urlList.size(); i++) {
            String[] array = urlList.get(i).split(",", -1);
            String parsed = ExtractUtil.excludeParamFromUrl(projectSetting, array[0], true);
            dynamicTestList.add(dynamicTest("exclude params " + i, () -> Assertions.assertEquals(array[1], parsed, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> dynamicTestStatTime() {
        List<DynamicTest> dynamicTestList = new ArrayList<>();

        //test week
        long[] weekFrame = TimeUtils.getCurrentWeekTimeFrame(Timestamp.valueOf("2023-06-20 00:00:00"));
        long[] targetWeekArr = new long[]{getTimestamp("2023-06-19"), getTimestamp("2023-06-25")};
        long[] resultWeekArr = new long[]{weekFrame[0], weekFrame[1]};
        dynamicTestList.add(dynamicTest("test week frame", () -> Assertions.assertArrayEquals(targetWeekArr, resultWeekArr, "ok")));

        //test month
        String firstDayOfMonth = TimeUtils.getFirstDayOfMonth("2023-06-20 00:00:00");
        String targetFirstDayOfMonth = "2023-06-01";

        dynamicTestList.add(dynamicTest("test month ", () -> Assertions.assertEquals(targetFirstDayOfMonth, firstDayOfMonth, "ok")));

        return dynamicTestList;
    }

    private long getTimestamp(String time) {
        return Timestamp.valueOf(time + " 00:00:00").getTime();
    }

    @TestFactory
    Collection<DynamicTest> testCheckIfUaContainsExcludedUa() {

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        boolean checkIpTest1 = ExtractUtil.checkIfUaContainsExcludedUa("Googlebot\n", "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)");
        dynamicTestList.add(dynamicTest("check ua test1", () -> Assertions.assertTrue(checkIpTest1, "ok")));

        boolean checkIpTest2 = ExtractUtil.checkIfUaContainsExcludedUa("Googlebot\n", "1.1.1.23");
        dynamicTestList.add(dynamicTest("check ua test2", () -> Assertions.assertFalse(checkIpTest2, "ok")));

        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testGetSearchwordFromUrl() {

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        String searchword = ExtractUtil.getSearchwordFromUrl("searchStr", "https://h5.clklogapp.com/?code=&state=state#/all?searchStr=hello");
        dynamicTestList.add(dynamicTest("check searchword test1", () -> Assertions.assertEquals("hello", searchword, "ok")));

        String searchword2 = ExtractUtil.getSearchwordFromUrl("searchStr", "https://h5.clklogapp.com/?code=&state=state#/all?search=hello");
        dynamicTestList.add(dynamicTest("check searchword test2", () -> Assertions.assertEquals("", searchword2, "ok")));

        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testHandleProfileSet() throws JsonProcessingException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();

        List<HandleProfileTest> profileTestList = new ArrayList<>();

        // 场景1
        HandleProfileTest profileTest1 = new HandleProfileTest();
        profileTest1.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest1.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\"}");
        profileTest1.setPropFieldList(new ArrayList<>(Arrays.asList("prop1", "prop2")));
        profileTest1.setExpectedProp("{\"prop1\":\"b\",\"prop2\":\"c\"}");
        profileTestList.add(profileTest1);

        // 场景2
        HandleProfileTest profileTest2 = new HandleProfileTest();
        profileTest2.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest2.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\"}");
        profileTest2.setPropFieldList(new ArrayList<>(Arrays.asList("prop2")));
        profileTest2.setExpectedProp("{\"prop1\":\"a\",\"prop2\":\"c\"}");
        profileTestList.add(profileTest2);

        List<DynamicTest> dynamicTestList = new ArrayList<>();
        for (int i = 0; i < profileTestList.size(); i++) {
            HandleProfileTest profileTest = profileTestList.get(i);
            JsonNode oldNode = objectMapper.readTree(profileTest.getOldProp());
            JsonNode newNode = objectMapper.readTree(profileTest.getNewProp());
            JsonNode actualNode = ExtractUtil.handleProfileSet(oldNode, newNode, profileTest.propFieldList);

            String actualProp = objectMapper.writeValueAsString(actualNode);

            dynamicTestList.add(dynamicTest("check test" + i, () -> Assertions.assertEquals(profileTest.getExpectedProp(), actualProp, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testHandleProfileSetOnce() throws JsonProcessingException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();

        List<HandleProfileTest> profileTestList = new ArrayList<>();

        // 场景1
        HandleProfileTest profileTest1 = new HandleProfileTest();
        profileTest1.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest1.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\"}");
        profileTest1.setPropFieldList(new ArrayList<>(Arrays.asList("prop1", "prop2", "prop3")));
        profileTest1.setExpectedProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTestList.add(profileTest1);

        // 场景2
        HandleProfileTest profileTest2 = new HandleProfileTest();
        profileTest2.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest2.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\",\"prop3\":[\"d\"]}");
        profileTest2.setPropFieldList(new ArrayList<>(Arrays.asList("prop2", "prop3")));
        profileTest2.setExpectedProp("{\"prop1\":\"a\",\"prop2\":2,\"prop3\":[\"d\"]}");
        profileTestList.add(profileTest2);

        List<DynamicTest> dynamicTestList = new ArrayList<>();
        for (int i = 0; i < profileTestList.size(); i++) {
            HandleProfileTest profileTest = profileTestList.get(i);
            JsonNode oldNode = objectMapper.readTree(profileTest.getOldProp());
            JsonNode newNode = objectMapper.readTree(profileTest.getNewProp());
            JsonNode actualNode = ExtractUtil.handleProfileSetOnce(oldNode, newNode, profileTest.propFieldList);

            String actualProp = objectMapper.writeValueAsString(actualNode);

            dynamicTestList.add(dynamicTest("check test" + i, () -> Assertions.assertEquals(profileTest.getExpectedProp(), actualProp, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testHandleProfileIncrement() throws JsonProcessingException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();

        List<HandleProfileTest> profileTestList = new ArrayList<>();

        // 场景1
        HandleProfileTest profileTest1 = new HandleProfileTest();
        profileTest1.setOldProp("{\"prop1\":\"a\",\"prop2\":2.5}");
        profileTest1.setNewProp("{\"prop1\":\"b\",\"prop2\":3}");
        profileTest1.setPropFieldList(new ArrayList<>(Arrays.asList("prop2")));
        profileTest1.setExpectedProp("{\"prop1\":\"a\",\"prop2\":5.5}");
        profileTestList.add(profileTest1);

        // 场景2
        HandleProfileTest profileTest2 = new HandleProfileTest();
        profileTest2.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest2.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\",\"prop3\":[\"d\"]}");
        profileTest2.setPropFieldList(new ArrayList<>(Arrays.asList("prop2", "prop3")));
        profileTest2.setExpectedProp("{\"prop1\":\"a\",\"prop2\":2,\"prop3\":[\"d\"]}");
        profileTestList.add(profileTest2);

        List<DynamicTest> dynamicTestList = new ArrayList<>();
        for (int i = 0; i < profileTestList.size(); i++) {
            HandleProfileTest profileTest = profileTestList.get(i);
            JsonNode oldNode = objectMapper.readTree(profileTest.getOldProp());
            JsonNode newNode = objectMapper.readTree(profileTest.getNewProp());
            JsonNode actualNode = ExtractUtil.handleProfileIncrement(oldNode, newNode, profileTest.propFieldList);

            String actualProp = objectMapper.writeValueAsString(actualNode);

            dynamicTestList.add(dynamicTest("check test" + i, () -> Assertions.assertEquals(profileTest.getExpectedProp(), actualProp, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testHandleProfileAppend() throws JsonProcessingException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();

        List<HandleProfileTest> profileTestList = new ArrayList<>();

        // 场景1
        HandleProfileTest profileTest1 = new HandleProfileTest();
        profileTest1.setOldProp("{\"prop1\":\"a\",\"prop2\":2.5}");
        profileTest1.setNewProp("{\"prop1\":\"b\",\"prop2\":3}");
        profileTest1.setPropFieldList(new ArrayList<>(Arrays.asList("prop2")));
        profileTest1.setExpectedProp("{\"prop1\":\"a\",\"prop2\":[3,2.5]}");
        profileTestList.add(profileTest1);

        // 场景2
        HandleProfileTest profileTest2 = new HandleProfileTest();
        profileTest2.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest2.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\",\"prop3\":[\"d\"]}");
        profileTest2.setPropFieldList(new ArrayList<>(Arrays.asList("prop2", "prop3")));
        profileTest2.setExpectedProp("{\"prop1\":\"a\",\"prop2\":[2,\"c\"],\"prop3\":[\"d\"]}");
        profileTestList.add(profileTest2);

        // 场景3
        HandleProfileTest profileTest3 = new HandleProfileTest();
        profileTest3.setOldProp("{\"prop1\":[\"a\"],\"prop2\":2}");
        profileTest3.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\",\"prop3\":[\"d\"]}");
        profileTest3.setPropFieldList(new ArrayList<>(Arrays.asList("prop1", "prop2", "prop3")));
        profileTest3.setExpectedProp("{\"prop1\":[\"a\",\"b\"],\"prop2\":[2,\"c\"],\"prop3\":[\"d\"]}");
        profileTestList.add(profileTest3);

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        for (int i = 0; i < profileTestList.size(); i++) {
            HandleProfileTest profileTest = profileTestList.get(i);
            JsonNode oldNode = objectMapper.readTree(profileTest.getOldProp());
            JsonNode newNode = objectMapper.readTree(profileTest.getNewProp());
            JsonNode actualNode = ExtractUtil.handleProfileAppend(oldNode, newNode, profileTest.propFieldList, objectMapper);

            String actualProp = objectMapper.writeValueAsString(actualNode);

            dynamicTestList.add(dynamicTest("check test" + i, () -> Assertions.assertEquals(profileTest.getExpectedProp(), actualProp, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testHandleProfileUnset() throws JsonProcessingException {
        ObjectMapperUtil objectMapper = new ObjectMapperUtil();

        List<HandleProfileTest> profileTestList = new ArrayList<>();

        // 场景1
        HandleProfileTest profileTest1 = new HandleProfileTest();
        profileTest1.setOldProp("{\"prop1\":\"a\",\"prop2\":2.5}");
        profileTest1.setNewProp("{\"prop1\":\"b\",\"prop2\":true}");
        profileTest1.setPropFieldList(new ArrayList<>(Arrays.asList("prop2")));
        profileTest1.setExpectedProp("{\"prop1\":\"a\"}");
        profileTestList.add(profileTest1);

        // 场景2
        HandleProfileTest profileTest2 = new HandleProfileTest();
        profileTest2.setOldProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTest2.setNewProp("{\"prop1\":\"b\",\"prop2\":\"c\",\"prop3\":[\"d\"]}");
        profileTest2.setPropFieldList(new ArrayList<>(Arrays.asList("prop3")));
        profileTest2.setExpectedProp("{\"prop1\":\"a\",\"prop2\":2}");
        profileTestList.add(profileTest2);

        // 场景3
        HandleProfileTest profileTest3 = new HandleProfileTest();
        profileTest3.setOldProp("{\"prop1\":\"a\",\"prop2\":2.5}");
        profileTest3.setNewProp("{\"prop1\":\"b\",\"prop2\":\"\"}");
        profileTest3.setPropFieldList(new ArrayList<>(Arrays.asList("prop2")));
        profileTest3.setExpectedProp("{\"prop1\":\"a\"}");
        profileTestList.add(profileTest3);

        List<DynamicTest> dynamicTestList = new ArrayList<>();

        for (int i = 0; i < profileTestList.size(); i++) {
            HandleProfileTest profileTest = profileTestList.get(i);
            JsonNode oldNode = objectMapper.readTree(profileTest.getOldProp());
            JsonNode newNode = objectMapper.readTree(profileTest.getNewProp());
            JsonNode actualNode = ExtractUtil.handleProfileUnset(oldNode, newNode, profileTest.propFieldList);

            String actualProp = objectMapper.writeValueAsString(actualNode);

            dynamicTestList.add(dynamicTest("check test" + i, () -> Assertions.assertEquals(profileTest.getExpectedProp(), actualProp, "ok")));
        }
        return dynamicTestList;
    }

    @TestFactory
    Collection<DynamicTest> testConvertKvToJson() throws JsonProcessingException {

        List<ConvertKvToJsonTest> convertKvToJsonTestList = new ArrayList<>();

        // 场景1
        ConvertKvToJsonTest convertKvToJsonTest1 = new ConvertKvToJsonTest();
        convertKvToJsonTest1.setRaw("{location_province=广东省, nickName=\"人}");
        convertKvToJsonTest1.setExpected("{\"location_province\":\"广东省\",\"nickName\":\"\\\"人\"}");
        convertKvToJsonTestList.add(convertKvToJsonTest1);

        ConvertKvToJsonTest convertKvToJsonTest2 = new ConvertKvToJsonTest();
        convertKvToJsonTest2.setRaw("{location_province=广东省, nickName=人}");
        convertKvToJsonTest2.setExpected("{\"location_province\":\"广东省\",\"nickName\":\"人\"}");
        convertKvToJsonTestList.add(convertKvToJsonTest2);


        List<DynamicTest> dynamicTestList = new ArrayList<>();

        for (int i = 0; i < convertKvToJsonTestList.size(); i++) {
            ConvertKvToJsonTest convertKvToJsonTest = convertKvToJsonTestList.get(i);
            String actualJson = ExtractUtil.convertKvToJson(convertKvToJsonTest.getRaw());

            dynamicTestList.add(dynamicTest("check test" + i, () -> Assertions.assertEquals(convertKvToJsonTest.getExpected(), actualJson, "ok")));
        }
        return dynamicTestList;
    }
}

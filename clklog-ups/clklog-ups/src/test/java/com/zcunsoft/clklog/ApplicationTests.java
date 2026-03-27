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

package com.zcunsoft.clklog;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.zcunsoft.clklog.common.utils.DateUtils;
import com.zcunsoft.clklog.ups.dto.*;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.request.UserDistributeStatsQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserInfoPageQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserTagHistoryQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserTagHistoryQueryPageModel;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.IClickhouseService;
import com.zcunsoft.clklog.ups.services.IUserGroupService;
import com.zcunsoft.clklog.ups.services.IUserTagService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;


@ContextConfiguration(classes = UpsTgApp.class)
@SpringBootTest
public class ApplicationTests {

    private String path = "D://excel//";

    @Resource
    IUserTagService userTagService;
    @Resource
    IUserGroupService userGroupService;
    @Resource
    IClickhouseService clickhouseService;

    private List<UserDistributeStatsDTO> getUserDistributeStats() {
        UserDistributeStatsQueryModel model = new UserDistributeStatsQueryModel();
        model.setProjectName("hqq");
//        model.setId("ff808081948ce3e701948d0fad9b0000");
        model.setId("ff808081948c9a7301948c9fff810000");

        UserTagCommonDTO dataDto = null;
//        ResponseBase<UserTagDTO> userTagDTO = userTagService.get(model.getId(), null);
        ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), null);
        dataDto = userTagDTO.getData();
        return clickhouseService.getUserDistributeStats(dataDto.getTableName(), dataDto.getValueType());
    }

    private ListWithTotalCount<UserInfoHistoryDTO> getUserPageList(UserInfoPageQueryModel model) {
        UserTagCommonDTO dataDto = null;
//        ResponseBase<UserTagDTO> userTagDTO = userTagService.get(model.getId(), null);
        ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), null);
        dataDto = userTagDTO.getData();
        return clickhouseService.getUserPageList(dataDto.getTableName(), dataDto.getValueType(), model);
    }

    public List<Map<String, Object>> getHistoryDataByDay(UserTagHistoryQueryModel model) {
//        ResponseBase<UserTagDTO> userTagDTO = userTagService.get(model.getId(), null);
        ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), null);
        if (userTagDTO.getCode() == ErrorCode.Success) {
            if (model.getEndTime() == null) {
                model.setEndTime(new Timestamp(System.currentTimeMillis()));
            }
            if (model.getStartTime() == null) {
                Calendar instance = Calendar.getInstance();
                instance.add(Calendar.DAY_OF_YEAR, -5);
                model.setStartTime(new Timestamp(instance.getTimeInMillis()));
            }
            List<Map<String, Object>> list = clickhouseService.getHistoryDataByDay(userTagDTO.getData().getTableName(), model);
            return list;
        }
        return null;
    }

    public ListWithTotalCount<UserInfoHistoryDTO> getHistoryDataPageList(UserTagHistoryQueryPageModel model) {
//        ResponseBase<UserTagDTO> userTagDTO = userTagService.get(model.getId(), null);
        ResponseBase<UserGroupDTO> userTagDTO = userGroupService.get(model.getId(), null);
        if (userTagDTO.getCode() == ErrorCode.Success) {
            ListWithTotalCount<UserInfoHistoryDTO> list = clickhouseService.getHistoryDataPageList(userTagDTO.getData().getTableName(), model);
            return list;
        }
        return null;
    }

    @Test
    public void upsExportUserDistributeStats() {
        // 方法1: 如果写到同一个sheet
        String fileName = path + "upsExportUserDistributeStats" + System.currentTimeMillis() + ".xlsx";
        long t = System.currentTimeMillis();
        // 这里 指定文件
        try {
            ExcelWriter excelWriter = EasyExcel.write(fileName).build();
            WriteSheet writeSheet = EasyExcel.writerSheet(0, "标签人数分布").head(UserDistributeStatsDTO.class).build();
            // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
            List<UserDistributeStatsDTO> data = getUserDistributeStats();
            excelWriter.write(data, writeSheet);


            UserInfoPageQueryModel model = new UserInfoPageQueryModel();
            model.setProjectName("hqq");
//            model.setId("ff808081948ce3e701948d0fad9b0000");
            model.setId("ff808081948c9a7301948c9fff810000");
            model.setUserId("");
            model.setPageIndex(1);
            model.setPageSize(3000);

            // 每次都要创建writeSheet 这里注意必须指定sheetNo 而且sheetName必须不一样。这里注意DemoData.class 可以每次都变，我这里为了方便 所以用的同一个class
            // 实际上可以一直变
            WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "用户列表").head(UserInfoHistoryDTO.class).build();
            // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
            ListWithTotalCount<UserInfoHistoryDTO> data2 = getUserPageList(model);
            excelWriter.write(data2.getRows(), writeSheet2);
            int totalRecords = data2.getTotal();

            int pageNum = (totalRecords + model.getPageSize() - 1) / model.getPageSize();
            // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
            for (int i = 2; i < pageNum; i++) {
                model.setPageIndex(i);
                // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
                data2 = getUserPageList(model);
                excelWriter.write(data2.getRows(), writeSheet2);
            }
            excelWriter.finish();
        }catch (Exception e){
            e.printStackTrace();
        }
        System.out.println((System.currentTimeMillis()-t)/1000+"秒");
    }

    @Test
    public void upsExportHistoryDataByDay() {
        // 方法1: 如果写到同一个sheet
        String fileName = path + "upsExportHistoryDataByDay" + System.currentTimeMillis() + ".xlsx";
        long t = System.currentTimeMillis();
        // 这里 指定文件
        try {
            ExcelWriter excelWriter = EasyExcel.write(fileName).build();
            // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
            UserTagHistoryQueryModel model1 = new UserTagHistoryQueryModel();
//            model1.setId("ff808081948ce3e701948d0fad9b0000");
            model1.setId("ff808081948c9a7301948c9fff810000");
            model1.setProjectName("hqq");
            model1.setStartTime(new Timestamp(DateUtils.parseDate("2025-01-30").getTime()));
            model1.setEndTime(new Timestamp(DateUtils.parseDate("2025-02-06").getTime()));
            List<Map<String, Object>> data = getHistoryDataByDay(model1);

            List<List<String>> headList = new ArrayList<List<String>>();
            Map<String, Object> objectMap = data.get(0);
            List<String> heads = objectMap.keySet().stream().sorted().collect(Collectors.toList());
            for (String key : heads) {
                List<String> head0 = new ArrayList<String>();
                if("day".equals(key)){
                    key = "日期";
                }
                head0.add(key);
                headList.add(head0);
            }
            List<List<Object>> dataList = data.stream().map(m -> {
                List<Object> data2 = new ArrayList<Object>();
                for (String key : heads) {
                    data2.add(m.get(key));
                }
                return data2;
            }).collect(Collectors.toList());
            WriteSheet writeSheet = EasyExcel.writerSheet(0, "标签历史详情").head(headList).build();
            excelWriter.write(dataList, writeSheet);

            UserTagHistoryQueryPageModel model = new UserTagHistoryQueryPageModel();
            model.setProjectName("hqq");
//            model.setId("ff808081948ce3e701948d0fad9b0000");
            model.setId("ff808081948c9a7301948c9fff810000");
            model.setUserId("");
            model.setStartTime(new Timestamp(DateUtils.parseDate("2025-02-06").getTime()));
            model.setEndTime(new Timestamp(DateUtils.parseDate("2025-02-06").getTime()));
            model.setPageIndex(1);
            model.setPageSize(3000);

            // 每次都要创建writeSheet 这里注意必须指定sheetNo 而且sheetName必须不一样。这里注意DemoData.class 可以每次都变，我这里为了方便 所以用的同一个class
            // 实际上可以一直变
            WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "标签历史用户列表").head(UserInfoHistoryDTO.class).build();
            // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
            ListWithTotalCount<UserInfoHistoryDTO> data2 = getHistoryDataPageList(model);
            excelWriter.write(data2.getRows(), writeSheet2);
            int totalRecords = data2.getTotal();

            int pageNum = (totalRecords + model.getPageSize() - 1) / model.getPageSize();
            // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
            for (int i = 2; i < pageNum; i++) {
                model.setPageIndex(i);
                // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
                data2 = getHistoryDataPageList(model);
                excelWriter.write(data2.getRows(), writeSheet2);
            }
            excelWriter.finish();
        }catch (Exception e){
            e.printStackTrace();
        }
        System.out.println((System.currentTimeMillis()-t)/1000+"秒");
    }
//
//    @Autowired
//    private UserTagDemoRepository demoRepository;
//
//    private AtomicLong atomicLongId = new AtomicLong(1000001);
//
//    @Test
//    public void findTest() throws IOException {
//        List<UserTagDemo> all = demoRepository.findAll();
//        System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
//    }
//
//
//    @Test
//    public void addTest() throws IOException {
//        List<String> users = new ArrayList<>();
//        int i = 0;
//        while (true) {
//            i++;
//            String userId = ShortIdUtils.genId();
//            users.add(userId);
//            if (i >= 500) {
//                break;
//            }
//        }
//
//        Date date = DateUtils.parseDate("2024-12-01");
//        Calendar instance = Calendar.getInstance();
//        instance.setTime(date);
//        String[] vals = new String[]{"高活跃度", "中活跃度", "低活跃度"};
//
//        int t = 16;
//        while (t++ <= 35) {
//            List<UserTagDemo> add = new ArrayList<>();
//            i = 0;
//
//            for (String userId : users) {
//                instance.add(Calendar.MINUTE, 3);
//
//                Timestamp timestamp = new Timestamp(instance.getTimeInMillis());
//                i++;
//                add.add(new UserTagDemo(ShortIdUtils.genId(), userId, vals[i % 3], timestamp ));
//                if (i % 200 == 0) {
//                    demoRepository.saveAll(add);
//                    add.clear();
//                }
//                if (i >= 800) {
//                    break;
//                }
//            }
//            if (!add.isEmpty()) {
//                demoRepository.saveAll(add);
//                add.clear();
//            }
//
//            instance.add(Calendar.DAY_OF_YEAR, 1);
//        }
//        System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
//    }
}

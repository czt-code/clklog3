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

package com.zcunsoft.clklog.ups.services;


import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.zcunsoft.clklog.ups.cfg.UpsSetting;
import com.zcunsoft.clklog.ups.domains.UserExportJob;
import com.zcunsoft.clklog.ups.dto.*;
import com.zcunsoft.clklog.ups.models.request.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ExportRunner {


    private final IClickhouseService clickhouseService;
    private final IUserExportJobService userExportJobService;
    private final UpsSetting upsSetting;

    public ExportRunner(IClickhouseService clickhouseService, IUserExportJobService userExportJobService, UpsSetting upsSetting) {
        this.clickhouseService = clickhouseService;
        this.userExportJobService = userExportJobService;
        this.upsSetting = upsSetting;
    }

    @Async
    public void asyncExportTagUserDistributeData(String jobId, UserDistributeExportModel model, UserTagCommonDTO dataDto) {
        UserExportJob exportJob = userExportJobService.getExportJobById(jobId);
        try {
            List<UserDistributeStatsDTO> data = clickhouseService.getUserDistributeStats(dataDto.getTableName(), dataDto.getValueType());

            UserInfoPageQueryModel param = new UserInfoPageQueryModel();
            param.setProjectName(model.getProjectName());
            param.setUserId(model.getUserId());
            param.setPageIndex(1);
            param.setPageSize(1000);

            // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
            ListWithTotalCount<UserInfoHistoryDTO> data2 = clickhouseService.getUserPageList(dataDto.getTableName(), dataDto.getValueType(), param);

            exportJob.updateUsedTime();
            userExportJobService.updateExportJob(exportJob);

            FileOutputStream fos = new FileOutputStream(upsSetting.getExportFilePath() + File.separator + jobId + ".xlsx");
            ExcelWriter excelWriter = EasyExcel.write(fos).build();

            if(data != null){
                WriteSheet writeSheet = EasyExcel.writerSheet(0, "用户标签人数分布").head(UserDistributeStatsDTO.class).build();
                excelWriter.write(data, writeSheet);
            }

            if(data2.getRows() != null){
                WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "用户列表").head(UserInfoHistoryDTO.class).build();
                excelWriter.write(data2.getRows(), writeSheet2);
                int totalRecords = data2.getTotal();

                int pageNum = (totalRecords + param.getPageSize() - 1) / param.getPageSize();
                // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
                for (int i = 2; i < pageNum; i++) {
                    param.setPageIndex(i);
                    // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
                    data2 = clickhouseService.getUserPageList(dataDto.getTableName(), dataDto.getValueType(), param);
                    if(data2.getRows() == null){
                        break;
                    }
                    excelWriter.write(data2.getRows(), writeSheet2);
                }
            }

            excelWriter.finish();

            exportJob.updateSuccess();
            userExportJobService.updateExportJob(exportJob);
        } catch (Exception e) {
            log.error("导出标签人数分布异常", e);
            exportJob.updateFail();
            userExportJobService.updateExportJob(exportJob);
        }
    }

    @Async
    public void asyncExportTagUserHistoryData(String jobId, UserHistoryExportModel model, UserTagCommonDTO dataDto) {
        UserExportJob exportJob = userExportJobService.getExportJobById(jobId);
        try {
            UserTagHistoryQueryModel model1 = new UserTagHistoryQueryModel();
            model1.setProjectName(model.getProjectName());
            model1.setStartTime(model.getStartTime());
            model1.setEndTime(model.getEndTime());

            List<Map<String, Object>> data = clickhouseService.getHistoryDataByDay(dataDto.getTableName(), model1);

            UserTagHistoryQueryPageModel param = new UserTagHistoryQueryPageModel();
            param.setProjectName(model.getProjectName());
            param.setUserId(model.getUserId());
            param.setStartTime(model.getStartTime());
            param.setEndTime(model.getEndTime());
            param.setPageIndex(1);
            param.setPageSize(1000);
            ListWithTotalCount<UserInfoHistoryDTO> data2 = clickhouseService.getHistoryDataPageList(dataDto.getTableName(), param);

            exportJob.updateUsedTime();
            userExportJobService.updateExportJob(exportJob);

            FileOutputStream fos = new FileOutputStream(upsSetting.getExportFilePath() + File.separator + jobId + ".xlsx");
            ExcelWriter excelWriter = EasyExcel.write(fos).build();

            if(data != null){
                List<List<String>> headList = new ArrayList<List<String>>();
                Map<String, Object> objectMap = data.get(0);
                List<String> heads = objectMap.keySet().stream().sorted().collect(Collectors.toList());
                List<String> head0 = new ArrayList<String>();
                head0.add("日期");
                List<String> headsNew = new ArrayList<String>();
                for (String key : heads) {
                    if ("day".equals(key)) {
                        continue;
                    }
                    List<String> head1 = new ArrayList<String>();
                    head1.add(key);
                    headList.add(head1);
                    headsNew.add(key);
                }
                headList.add(0, head0);
                headsNew.add(0,"day");

                List<List<Object>> dataList = data.stream().map(m -> {
                    List<Object> d = new ArrayList<Object>();
                    for (String key : headsNew) {
                        d.add(m.get(key));
                    }
                    return d;
                }).collect(Collectors.toList());

                WriteSheet writeSheet = EasyExcel.writerSheet(0, "用户标签历史详情").head(headList).build();
                excelWriter.write(dataList, writeSheet);
            }

            if(data2.getRows() !=null){
                WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "用户列表").head(UserInfoHistoryDTO.class).build();
                excelWriter.write(data2.getRows(), writeSheet2);

                int totalRecords = data2.getTotal();

                int pageNum = (totalRecords + param.getPageSize() - 1) / param.getPageSize();
                // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
                for (int i = 2; i < pageNum; i++) {
                    param.setPageIndex(i);
                    // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
                    data2 = clickhouseService.getHistoryDataPageList(dataDto.getTableName(), param);
                    if(data2.getRows() == null){
                        break;
                    }
                    excelWriter.write(data2.getRows(), writeSheet2);
                }
            }

            excelWriter.finish();

            exportJob.updateSuccess();
            userExportJobService.updateExportJob(exportJob);
        } catch (Exception e) {
            log.error("导出标签历史详情异常", e);
            exportJob.updateFail();
            userExportJobService.updateExportJob(exportJob);
        }
    }

    @Async
    public void asyncExportGroupUserDistributeData(String jobId, @RequestBody UserDistributeExportModel model, UserTagCommonDTO dataDto) {
        UserExportJob exportJob = userExportJobService.getExportJobById(jobId);
        try {
            List<UserDistributeStatsDTO> data = clickhouseService.getUserDistributeStats(dataDto.getTableName(), dataDto.getValueType());

            UserInfoPageQueryModel param = new UserInfoPageQueryModel();
            param.setProjectName(model.getProjectName());
            param.setUserId(model.getUserId());
            param.setPageIndex(1);
            param.setPageSize(1000);

            ListWithTotalCount<UserInfoHistoryDTO> data2 = clickhouseService.getUserPageList(dataDto.getTableName(), dataDto.getValueType(), param);

            exportJob.updateUsedTime();
            userExportJobService.updateExportJob(exportJob);

            FileOutputStream fos = new FileOutputStream(upsSetting.getExportFilePath() + File.separator + jobId + ".xlsx");
            ExcelWriter excelWriter = EasyExcel.write(fos).build();

            if(data != null){
                WriteSheet writeSheet = EasyExcel.writerSheet(0, "用户分群人数分布").head(GroupExportUserDistributeStatsDTO.class).build();
                data.forEach(e -> e.setName(dataDto.getDisplayName()));
                excelWriter.write(data, writeSheet);
            }

            if(data2.getRows() != null){
                WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "用户列表").head(GroupExportUserInfoHistoryDTO.class).build();
                excelWriter.write(setGroupValueToName(data2.getRows(), dataDto.getDisplayName()), writeSheet2);
                int totalRecords = data2.getTotal();

                int pageNum = (totalRecords + param.getPageSize() - 1) / param.getPageSize();
                // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
                for (int i = 2; i < pageNum; i++) {
                    param.setPageIndex(i);
                    // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
                    data2 = clickhouseService.getUserPageList(dataDto.getTableName(), dataDto.getValueType(), param);
                    if(data2.getRows() == null){
                        break;
                    }
                    excelWriter.write(setGroupValueToName(data2.getRows(), dataDto.getDisplayName()), writeSheet2);
                }
            }

            excelWriter.finish();

            exportJob.updateSuccess();
            userExportJobService.updateExportJob(exportJob);
        } catch (Exception e) {
            log.error("导出分群人数分布异常", e);
            exportJob.updateFail();
            userExportJobService.updateExportJob(exportJob);
        }
    }

    @Async
    public void asyncExportGroupUserHistoryData(String jobId, UserHistoryExportModel model, UserTagCommonDTO dataDto) {
        UserExportJob exportJob = userExportJobService.getExportJobById(jobId);
        try {
            UserTagHistoryQueryModel model1 = new UserTagHistoryQueryModel();
            model1.setProjectName(model.getProjectName());
            model1.setStartTime(model.getStartTime());
            model1.setEndTime(model.getEndTime());

            List<Map<String, Object>> data = clickhouseService.getHistoryDataByDay(dataDto.getTableName(), model1);

            UserTagHistoryQueryPageModel param = new UserTagHistoryQueryPageModel();
            param.setProjectName(model.getProjectName());
            param.setUserId(model.getUserId());
            param.setStartTime(model.getStartTime());
            param.setEndTime(model.getEndTime());
            param.setPageIndex(1);
            param.setPageSize(1000);
            ListWithTotalCount<UserInfoHistoryDTO> data2 = clickhouseService.getHistoryDataPageList(dataDto.getTableName(), param);

            String displayName = dataDto.getDisplayName();

            exportJob.updateUsedTime();
            userExportJobService.updateExportJob(exportJob);

            FileOutputStream fos = new FileOutputStream(upsSetting.getExportFilePath() + File.separator + jobId + ".xlsx");
            ExcelWriter excelWriter = EasyExcel.write(fos).build();

            if (data != null) {
                List<List<String>> headList = new ArrayList<List<String>>();
                Map<String, Object> objectMap = data.get(0);
                List<String>  heads = objectMap.keySet().stream().sorted().collect(Collectors.toList());
                List<String> head0 = new ArrayList<String>();
                head0.add("日期");
                List<String> headsNew = new ArrayList<String>();
                for (String key : heads) {
                    if ("day".equals(key)) {
                       continue;
                    }
                    headsNew.add(key);
                    if ("true".equals(key)) {
                        key = "分群覆盖人数";
                    }
                    List<String> head1 = new ArrayList<String>();
                    head1.add(key);
                    headList.add(head1);
                }
                headList.add(0, head0);
                headsNew.add(0,"day");

                List<List<Object>> dataList = data.stream().map(m -> {
                    List<Object> d = new ArrayList<Object>();
                    for (String key : headsNew) {
                        d.add(m.get(key));
                    }
                    return d;
                }).collect(Collectors.toList());

                WriteSheet writeSheet = EasyExcel.writerSheet(0, "用户分群历史详情").head(headList).build();
                excelWriter.write(dataList, writeSheet);
            }

            if(data2.getRows() !=null){
                WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "用户列表").head(GroupExportUserInfoHistoryDTO.class).build();
                excelWriter.write(setGroupValueToName(data2.getRows(), displayName), writeSheet2);

                int totalRecords = data2.getTotal();

                int pageNum = (totalRecords + param.getPageSize() - 1) / param.getPageSize();
                // 去调用写入,这里我调用了五次，实际使用时根据数据库分页的总的页数来。这里最终会写到5个sheet里面
                for (int i = 2; i < pageNum; i++) {
                    param.setPageIndex(i);
                    // 分页去数据库查询数据 这里可以去数据库查询每一页的数据
                    data2 = clickhouseService.getHistoryDataPageList(dataDto.getTableName(), param);
                    if(data2.getRows() == null){
                        break;
                    }
                    excelWriter.write(setGroupValueToName(data2.getRows(), displayName), writeSheet2);
                }
            }

            excelWriter.finish();

            exportJob.updateSuccess();
            userExportJobService.updateExportJob(exportJob);
        } catch (Exception e) {
            log.error("导出分群历史详情异常", e);
            exportJob.updateFail();
            userExportJobService.updateExportJob(exportJob);
        }
    }

    private List<UserInfoHistoryDTO> setGroupValueToName(List<UserInfoHistoryDTO> data, String name) {
        if (data == null) {
            return null;
        }
        data.forEach(e -> e.setValue(name));
        return data;
    }
}

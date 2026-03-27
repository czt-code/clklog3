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

package com.zcunsoft.clklog.ups.domains;

import com.zcunsoft.clklog.ups.models.enums.UserExportJobConstant;

import javax.persistence.Entity;
import java.sql.Timestamp;
import java.util.Date;

@Entity(name = "user_export_job")
public class UserExportJob extends BaseEntity {
    public UserExportJob() {}

    public UserExportJob(String projectName, String taskType, String fileName, String createBy) {
        this.projectName = projectName;
        this.taskType = taskType;
        this.fileName = fileName;
        this.taskStatus = UserExportJobConstant.TASK_STATUS_ING;
        this.startTime = new Timestamp(System.currentTimeMillis());
        this.downloadNum = 0;
        this.setCreateBy(createBy);
        this.setCreateTime(new Timestamp(System.currentTimeMillis()));
    }

    private String projectName;
    //报表类型 同一时间只能运行一个报表导出任务
    private String taskType;
    //报表名称
    private String fileName;
    /**进行中,已完成,失败,已删除文件*/
    private String taskStatus;
    /**耗时*/
    private String usedTime;
    private Timestamp startTime;
    private int downloadNum;

    public void updateSuccess() {
        this.taskStatus = UserExportJobConstant.TASK_STATUS_DOWN;
        this.updateUsedTime();
        this.setUpdateTime(new Timestamp(System.currentTimeMillis()));
    }

    public void updateDoing() {
        this.taskStatus = UserExportJobConstant.TASK_STATUS_ING;
        this.startTime = new Timestamp(System.currentTimeMillis());
        this.setUpdateTime(new Timestamp(System.currentTimeMillis()));
    }

    public void updateFail() {
        this.taskStatus = UserExportJobConstant.TASK_STATUS_FAIL;
        this.updateUsedTime();
        this.setUpdateTime(new Timestamp(System.currentTimeMillis()));
    }

    public void updateDeleteFile() {
        this.taskStatus = UserExportJobConstant.TASK_STATUS_DEL;
        this.setUpdateTime(new Timestamp(System.currentTimeMillis()));
    }

    public void updateDownloadNum() {
        this.downloadNum =this.downloadNum+1;
        this.setUpdateTime(new Timestamp(System.currentTimeMillis()));
    }

    public void updateUsedTime() {
        long time = System.currentTimeMillis() - this.startTime.getTime();
        if(time<1000){
            this.usedTime = time + "毫秒";
            return;
        }
        if(time<60000){
            this.usedTime = (time/1000L) + "秒";
            return;
        }

        this.usedTime = (time/60000L) + "分钟";
    }

    public String getTaskType() {
        return taskType;
    }

    public String getFileName() {
        return fileName;
    }

    public String getTaskStatus() {
        return taskStatus;
    }

    public String getUsedTime() {
        if(usedTime == null){
            this.updateUsedTime();
        }
        return usedTime;
    }

    public int getDownloadNum() {
        return downloadNum;
    }


    public String getProjectName() {
        return projectName;
    }

    public Date getStartTime() {
        return startTime;
    }
}

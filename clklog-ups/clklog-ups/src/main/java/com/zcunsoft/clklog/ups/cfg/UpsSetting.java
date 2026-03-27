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

package com.zcunsoft.clklog.ups.cfg;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("clklog-ups")
public class UpsSetting {

    private boolean clusterClickhouse;
    private String database;
    private String path;

    private String exportFilePath;
    /**
     * 文件保留多久过期自动删除，单位：天
     */
    private int exportFileExpired;

    public boolean isClusterClickhouse() {
        return clusterClickhouse;
    }

    public void setClusterClickhouse(boolean clusterClickhouse) {
        this.clusterClickhouse = clusterClickhouse;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getExportFilePath() {
        return exportFilePath;
    }

    public void setExportFilePath(String exportFilePath) {
        this.exportFilePath = exportFilePath;
    }

    public int getExportFileExpired() {
        return exportFileExpired;
    }

    public void setExportFileExpired(int exportFileExpired) {
        this.exportFileExpired = exportFileExpired;
    }
}

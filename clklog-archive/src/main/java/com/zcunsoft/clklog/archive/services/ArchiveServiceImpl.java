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

package com.zcunsoft.clklog.archive.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 归档服务.
 */
@Service
public class ArchiveServiceImpl implements IArchiveService {

    /**
     * 服务日志工具.
     */
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * 归档日志工具.
     */
    private final Logger storeLogger = LogManager.getLogger("store");

    /**
     * 初始化.
     */
    public ArchiveServiceImpl() {

    }

    @Override
    public void writeFile(List<String> rawMessageList) {
        HashMap<String, List<String>> projectRawMessageMap = new HashMap<>();

        for (String strRawMessage : rawMessageList) {
            String project = "";
            if (strRawMessage.startsWith("{")) {
                int index = strRawMessage.indexOf("\"project\"");
                if (index != -1) {
                    int index2 = strRawMessage.indexOf(",", index);
                    project = strRawMessage.substring(index + 11, index2 - 1);
                }
            } else {
                project = extractProjectFromOldKafkaMessage(strRawMessage);
            }
            if (project != null && !project.isEmpty()) {
                if (projectRawMessageMap.containsKey(project)) {
                    projectRawMessageMap.get(project).add(strRawMessage);
                } else {
                    projectRawMessageMap.put(project, new ArrayList<String>(Arrays.asList(strRawMessage)));
                }
            }
        }

        for (Map.Entry<String, List<String>> projectEntry : projectRawMessageMap.entrySet()) {
            ThreadContext.put("projectName", projectEntry.getKey());
            for (String rawMessage : projectEntry.getValue()) {
                storeLogger.info(rawMessage);
            }
        }
    }

    private String extractProjectFromOldKafkaMessage(String strRawMessage) {
        String project = "";

        String[] pair = strRawMessage.split(",");
        if (pair.length >= 6) {
            project = pair[1];
        }

        return project;
    }
}

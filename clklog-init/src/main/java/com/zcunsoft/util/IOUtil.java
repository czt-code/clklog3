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

package com.zcunsoft.util;

import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.input.BOMInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

/**
 * IO工具.
 */
public class IOUtil {

    private final static Logger logger = LoggerFactory.getLogger(IOUtil.class);

    /**
     * 读取文件内容.
     *
     * @param filePath 文件路径
     * @return 文件内容
     */
    public static String readFile(String filePath) {
        StringBuilder fileContent = new StringBuilder();

        FileInputStream fis = null;
        BOMInputStream bomIn = null;
        InputStreamReader inputStreamReader = null;

        try {
            File file = new File(filePath);
            if(file.exists()) {
                fis = new FileInputStream(file);
                //可检测多种类型，并剔除bom
                bomIn = new BOMInputStream(fis, false, ByteOrderMark.UTF_8, ByteOrderMark.UTF_16LE, ByteOrderMark.UTF_16BE);
                String charset = "utf-8";

                //若检测到bom，则使用bom对应的编码
                if (bomIn.hasBOM()) {
                    charset = bomIn.getBOMCharsetName();
                }

                inputStreamReader = new InputStreamReader(bomIn, charset);

                char[] buffer = new char[1024];
                int len;
                while ((len = inputStreamReader.read(buffer)) != -1) {
                    String content = new String(buffer, 0, len);
                    fileContent.append(content);
                }
            }
        } catch (Exception ex) {
            logger.error("readFile error", ex);
        } finally {

            if (inputStreamReader != null) {
                try {
                    inputStreamReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (bomIn != null) {
                try {
                    bomIn.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return fileContent.toString();
    }

    public static void writeFileLocal(String path, String content) {
        File file = new File(path);
        FileWriter fileWriter = null;
        try {
            if (!file.exists()) {
                File dir = new File(file.getParent());
                if (!dir.exists()) {
                    dir.mkdir();
                }
                file.createNewFile();
            }
            fileWriter = new FileWriter(file, false);
            fileWriter.write(content);
            fileWriter.flush();

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if(fileWriter!=null) {
                try {
                    fileWriter.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

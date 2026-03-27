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

package com.zcunsoft.clklog.ups.controllers;

import com.zcunsoft.clklog.common.constant.Constants;
import com.zcunsoft.clklog.common.exception.ServiceException;
import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.cfg.UpsSetting;
import com.zcunsoft.clklog.ups.domains.UserExportJob;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.request.BaseIdModel;
import com.zcunsoft.clklog.ups.models.request.ExportJobDownloadModel;
import com.zcunsoft.clklog.ups.models.request.ExportJobQueryModel;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.ICodeService;
import com.zcunsoft.clklog.ups.services.IUserExportJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping(path = "/exportJob")
@Tag(name = "导出任务", description = "导出任务")
public class UserExportJobController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    ICodeService codeService;
	@Resource
    IUserExportJobService userExportJobService;
    @Resource
    UpsSetting upsSetting;

    @Operation(summary = "删除导出任务")
    @ResponseBody
    @RequestMapping(path = "/delete", method = RequestMethod.POST)
    public ResponseBase<Boolean> delete(@RequestBody BaseIdModel model) {
        ErrorCode code = ErrorCode.Success;
        userExportJobService.delete(model.getId(), upsSetting.getExportFilePath());
        return new ResponseBase<Boolean>(code, codeService.getMessage(code), null);
    }

    @Operation(summary = "获取导出任务列表")
	@ResponseBody
    @RequestMapping(path = "/getList", method = RequestMethod.POST)
    public ResponseBase<List<UserExportJob>> getList(@RequestBody ExportJobQueryModel model) {
        ErrorCode code = ErrorCode.Success;
        try {
            List<UserExportJob> list = userExportJobService.getUnExpiredExportJobList(upsSetting.getExportFileExpired(), model.getProjectName());
            return new ResponseBase<List<UserExportJob>>(code, codeService.getMessage(code), list);
        } catch (Exception e) {
            logger.error("", e);
        }
        return new ResponseBase<List<UserExportJob>>(code, codeService.getMessage(code), null);
    }

    @Operation(summary = "下载导出任务结果")
    @RequestMapping(path = "/download", method = RequestMethod.POST)
    public void download(HttpServletResponse response, @RequestBody ExportJobDownloadModel model) {
        try {
            String id = model.getId();
            UserExportJob fileTask = userExportJobService.getExportJobById(id);
            if (fileTask == null && !StringUtils.equals(fileTask.getProjectName(),model.getProjectName())) {
                throw new ServiceException("导出异常、参数无效", ErrorCode.Failed.getValue());
            }
            String filePath = upsSetting.getExportFilePath() + File.separator + id + ".xlsx";
            File file = new File(filePath);
            if (!file.exists()) {
                throw new ServiceException("导出异常、文件不存在", ErrorCode.Failed.getValue());
            }
            String fileName = URLEncoder.encode(fileTask.getFileName(), "UTF-8").replaceAll("\\+", "%20");
			response.reset();
			response.setContentType(Constants.EXCEL_CONTENT_TYPE);
			response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            response.setContentLength((int) file.length());
			ServletOutputStream outputStream = getServletOutputStream(response, file);
			outputStream.close();

            fileTask.updateDownloadNum();
            userExportJobService.updateExportJob(fileTask);
        } catch (Exception e) {
            logger.error("下载导出任务结果异常", e);
            throw new ServiceException("下载导出任务结果异常", ErrorCode.Failed.getValue());
        }
    }

	private ServletOutputStream getServletOutputStream(HttpServletResponse response, File file) throws IOException {
		ServletOutputStream outputStream = response.getOutputStream();
		FileInputStream inputStream = new FileInputStream(file);
		BufferedInputStream bis = new BufferedInputStream(inputStream);
		BufferedOutputStream bos = new BufferedOutputStream(outputStream);
		byte[] buff = new byte[8192];
		int bytesRead;
		while (-1 != (bytesRead = bis.read(buff, 0, buff.length))) {
			bos.write(buff, 0, bytesRead);
		}
		bis.close();
		bos.close();
		outputStream.flush();
		return outputStream;
	}
}

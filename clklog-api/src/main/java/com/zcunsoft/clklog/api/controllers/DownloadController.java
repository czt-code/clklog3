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

package com.zcunsoft.clklog.api.controllers;

import com.zcunsoft.clklog.api.models.channel.GetChannelDetailResponse;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailResponse;
import com.zcunsoft.clklog.api.models.event.GetEventDetailPageResponseData;
import com.zcunsoft.clklog.api.models.os.GetOsDetailResponse;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.sourcewebsite.GetSourceWebsiteDetailPageResponse;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailResponse;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorDetailResponse;
import com.zcunsoft.clklog.api.poi.DownloadAreaRequest;
import com.zcunsoft.clklog.api.poi.DownloadBaseRequest;
import com.zcunsoft.clklog.api.poi.DownloadChannelRequest;
import com.zcunsoft.clklog.api.poi.DownloadDeviceRequest;
import com.zcunsoft.clklog.api.poi.DownloadFlowTrendRequest;
import com.zcunsoft.clklog.api.poi.DownloadLogEventDetailRequest;
import com.zcunsoft.clklog.api.poi.DownloadOsRequest;
import com.zcunsoft.clklog.api.poi.DownloadRequest;
import com.zcunsoft.clklog.api.poi.DownloadSearchWordRequest;
import com.zcunsoft.clklog.api.poi.DownloadSourceWebsiteRequest;
import com.zcunsoft.clklog.api.poi.DownloadVisitorListRequest;
import com.zcunsoft.clklog.api.poi.DownloadVisitorRequest;
import com.zcunsoft.clklog.api.poi.ExcelExportUtils;
import com.zcunsoft.clklog.api.services.IEventService;
import com.zcunsoft.clklog.api.services.IExportReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 下载统计结果
 */
@RestController
@RequestMapping(path = "download")
@Tag(name = "下载统计结果", description = "下载统计结果")
public class DownloadController {

    @Resource
    IExportReportService exportReportService;

    @Resource
    IEventService eventService;

    @Operation(summary = "下载流量趋势分析")
    @RequestMapping(path = "/exportFlowTrendDetail", method = RequestMethod.POST)
    public void exportFlowTrendDetail(@Valid @RequestBody DownloadFlowTrendRequest downloadFlowTrendRequest, HttpServletRequest request, HttpServletResponse respones) {
    	GetFlowTrendDetailResponse getFlowTrendDetailResponse = exportReportService.getFlowTrendDetail(downloadFlowTrendRequest);
    	try {
    		ExcelExportUtils.exportFlowTrendDetail(getFlowTrendDetailResponse.getData().getDetail(),getFlowTrendDetailResponse.getData().getTotal(),downloadFlowTrendRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载站外搜索词分析")
    @RequestMapping(path = "/exportSearchWordDetail", method = RequestMethod.POST)
    public void exportSearchWordDetail(@Valid @RequestBody DownloadSearchWordRequest downloadSearchWordRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetSearchWordDetailResponse getSearchWordDetailResponse = exportReportService.getSearchWordDetail(downloadSearchWordRequest);
    	try {
    		ExcelExportUtils.exportSearchWordDetail(getSearchWordDetailResponse.getData().getRows(),downloadSearchWordRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载站内搜索词分析")
    @RequestMapping(path = "/exportInternalSearchWordDetail", method = RequestMethod.POST)
    public void exportInternalSearchWordDetail(@Valid @RequestBody DownloadSearchWordRequest downloadSearchWordRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetSearchWordDetailResponse getSearchWordDetailResponse = exportReportService.getInternalSearchWordDetail(downloadSearchWordRequest);
    	try {
    		ExcelExportUtils.exportSearchWordDetail(getSearchWordDetailResponse.getData().getRows(),downloadSearchWordRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载地域分析")
    @RequestMapping(path = "/exportAreaDetail", method = RequestMethod.POST)
    public void exportAreaDetail(@Valid @RequestBody DownloadAreaRequest downloadAreaRequest, HttpServletRequest request,HttpServletResponse respones) {
    	List<FlowDetail> areaDetailList = null;
    	if("Country".equals(downloadAreaRequest.getAreaOption())) {
    		areaDetailList = exportReportService.getAreaDetailCountryList(downloadAreaRequest);
    	} else if("City".equals(downloadAreaRequest.getAreaOption())) {
    		areaDetailList = exportReportService.getAreaDetailCityList(downloadAreaRequest);
    	} else {
    		areaDetailList = exportReportService.getAreaDetailList(downloadAreaRequest);
		}
    	FlowDetail totalAreaDetail = exportReportService.getAreaDetailTotal(downloadAreaRequest);
    	try {
    		ExcelExportUtils.exportAreaDetail(areaDetailList,totalAreaDetail,downloadAreaRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载受访页面分析")
    @RequestMapping(path = "/exportVisitUriDetail", method = RequestMethod.POST)
    public void exportVisitUriDetail(@Valid @RequestBody DownloadRequest downloadRequest, HttpServletRequest request,HttpServletResponse respones) {
    	List<FlowDetail> dataList = exportReportService.getVisitUriDetailList(downloadRequest);
    	FlowDetail totalData = exportReportService.getVisitUriTotal(downloadRequest);
    	try {
    		ExcelExportUtils.exportVisitUriDetail(dataList,totalData,downloadRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载来源网站分析")
    @RequestMapping(path = "/exportSourceWebsiteDetail", method = RequestMethod.POST)
    public void exportSourceWebSiteDetail(@Valid @RequestBody DownloadSourceWebsiteRequest downloadSourceWebsiteRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetSourceWebsiteDetailPageResponse getSourceWebsiteDetailPageResponse = exportReportService.getSourceWebSiteDetail(downloadSourceWebsiteRequest);
    	try {
    		ExcelExportUtils.exportSourceWebSiteDetail(getSourceWebsiteDetailPageResponse.getData().getRows(),getSourceWebsiteDetailPageResponse.getData().getSummary(),downloadSourceWebsiteRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载新老访客分析")
    @RequestMapping(path = "/exportVisitorDetail", method = RequestMethod.POST)
    public void exportVisitorDetail(@Valid @RequestBody DownloadVisitorRequest downloadVisitorRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetVisitorDetailResponse getVisitorDetailResponse = exportReportService.getVisitorDetail(downloadVisitorRequest);
    	FlowDetail totalData = exportReportService.getVisitorTotal(downloadVisitorRequest.getChannel(),downloadVisitorRequest.getStartTime(),downloadVisitorRequest.getEndTime(),downloadVisitorRequest.getProjectName(),downloadVisitorRequest.getCountry(),downloadVisitorRequest.getProvince(),downloadVisitorRequest.getVisitorType());
    	try {
    		ExcelExportUtils.exportVisitorDetail(getVisitorDetailResponse.getData(),totalData,downloadVisitorRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载设备分析")
    @RequestMapping(path = "/exportDeviceDetail", method = RequestMethod.POST)
    public void exportDeviceDetail(@Valid @RequestBody DownloadDeviceRequest downloadDeviceRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetDeviceDetailResponse getDeviceDetailResponse = exportReportService.getDeviceDetail(downloadDeviceRequest);
    	try {
    		ExcelExportUtils.exportDeviceDetail(getDeviceDetailResponse.getData(),downloadDeviceRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载渠道分析")
    @RequestMapping(path = "/exportChannelDetail", method = RequestMethod.POST)
    public void exportChannelDetail(@Valid @RequestBody DownloadChannelRequest downloadChannelRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetChannelDetailResponse getChannelDetailResponse = exportReportService.getChannelDetail(downloadChannelRequest);
    	try {
    		ExcelExportUtils.exportChannelDetail(getChannelDetailResponse.getData(),downloadChannelRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载用户行为分析")
    @RequestMapping(path = "/exportVisitorList", method = RequestMethod.POST)
    public void exportVisitorList(@Valid @RequestBody DownloadVisitorListRequest downloadVisitorListRequest, HttpServletRequest request,HttpServletResponse respones) {
    	List<FlowDetail> detailList =  exportReportService.getVisitorList(downloadVisitorListRequest);
    	FlowDetail total = exportReportService.getVisitorTotal(downloadVisitorListRequest.getChannel(),downloadVisitorListRequest.getStartTime(),downloadVisitorListRequest.getEndTime(),downloadVisitorListRequest.getProjectName(),downloadVisitorListRequest.getCountry(),downloadVisitorListRequest.getProvince(),downloadVisitorListRequest.getVisitorType());
    	try {
    		ExcelExportUtils.exportVisitorList(detailList,total, downloadVisitorListRequest.getCols(),request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Operation(summary = "下载用户忠诚度分析")
    @RequestMapping(path = "/exportVisitor", method = RequestMethod.POST)
    public void exportVisitor(@Valid @RequestBody DownloadBaseRequest downloadBaseRequest, HttpServletRequest request,HttpServletResponse respones) {
    	List<BaseUserVisit> latestTimeList = exportReportService.getUserLatestTime(downloadBaseRequest);
    	List<BaseUserVisit> pvList =  exportReportService.getUserPv(downloadBaseRequest);
    	List<BaseUserVisit> visitList =  exportReportService.getUserVisit(downloadBaseRequest);
    	List<BaseUserVisit> visitTimeList =  exportReportService.getUserVisitTime(downloadBaseRequest);
    	List<BaseUserVisit> visitUriList = exportReportService.getUserVisitUri(downloadBaseRequest);
    	try {
    		ExcelExportUtils.exportVisitorList(pvList,visitList,visitTimeList,visitUriList,latestTimeList,request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载操作系统分析")
    @RequestMapping(path = "/exportOsDetail", method = RequestMethod.POST)
    public void exportOsDetail(@Valid @RequestBody DownloadOsRequest downloadOsRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetOsDetailResponse getOsDetailResponse = exportReportService.getOsDetail(downloadOsRequest);
    	try {
    		ExcelExportUtils.exportOsDetail(getOsDetailResponse.getData(),downloadOsRequest.getCols(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载事件详情")
    @RequestMapping(path = "/exportEventDetail", method = RequestMethod.POST)
    public void exportEventDetail(@Valid @RequestBody DownloadLogEventDetailRequest downloadLogEventDetailRequest, HttpServletRequest request,HttpServletResponse respones) {
    	GetEventDetailPageResponseData responseData = eventService.getEventDetailListExport(downloadLogEventDetailRequest);
    	try {
    		ExcelExportUtils.exportEventDetail(responseData.getHeads(),responseData.getRows(), request,respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

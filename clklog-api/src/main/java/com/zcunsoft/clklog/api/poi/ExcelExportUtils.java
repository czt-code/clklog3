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

package com.zcunsoft.clklog.api.poi;

import com.fasterxml.jackson.databind.JsonNode;
import com.zcunsoft.clklog.api.models.enums.DownloadColType;
import com.zcunsoft.clklog.api.models.event.EventDetail;
import com.zcunsoft.clklog.api.models.event.EventPropertySim;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.utils.TimeUtils;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 导出工具
 */
@Slf4j
@Service
public class ExcelExportUtils {

    private static final int DETAIL_COL_INDEX = 0;//明细列索引
    private static final int DETAIL_ROW_INDEX = 0;//明细行索引

    private static final int TOTAL_POSITION_ROW = 1;//概括标题行索引
    private static final int TOTAL_POSITION_COL = 0;//概括列索引

    private static final int TOTAL_FIRST_ROW_INDEX = 0;//概括合并起始行索引
    private static final int TOTAL_LAST_ROW_INDEX = 0;//概括合并结束行索引
    private static final int TOTAL_FIRST_COL_INDEX = 0;//概括合并起始列索引
    private static final int TOTAL_ROW_INDEX = 0;//概括合并行索引
    private static final int TOTAL_COL_INDEX = 0;//概括合并列索引


    private static final ThreadLocal<DateFormat> yMdHmsFORMAT = ThreadLocal
            .withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    private static final List<String> initCols;

    static {
        initCols = new ArrayList<String>() {
            {
                add("index");
                add("sourcesite");
                add("latestReferrer");
                add("distinctId");
                add("userId");
                add("visitorType");
                add("searchword");
                add("statTime");
                add("device");
                add("os");
                add("channel");
                add("country");
                add("province");
                add("city");
                add("uri");
                add("uriPath");
                add("title");
                add("userVisitPvCount");
                add("userVisitPvCountDistinct");
                add("userVisitVisitTimeDesc");
                add("userVisitLeastTimeDesc");
                add("userVisitVisitCountDesc");
                add("pv");
                add("pvRate");
                add("visitCount");
                add("visitCountRate");
                add("uv");
                add("uvRate");
                add("newUv");
                add("newUvRate");
                add("ipCount");
                add("ipCountRate");
                add("bounceRate");
                add("visitTime");
                add("entryCount");
                add("downPvCount");
                add("exitCount");
                add("avgVisitTime");
                add("exitRate");
                add("visitTimeRate");
                add("avgPv");
                add("avgPvRate");
                add("latestTime");
//				add("visitUri");
                add("rate");
            }
        };
    }

    /**
     * 导出流量趋势
     *
     * @param detailList 统计结果列表
     * @param total      结果总数
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportFlowTrendDetail(List<FlowDetail> detailList, FlowDetail total, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        List<String> totalCols = Arrays.asList("pv", "visitCount", "uv", "ipCount", "avgPv", "avgVisitTime", "bounceRate");
        createTotalSheet(workbook, totalCols, total, "流量概览", headStyle, bodyStyle, floatStyle);

        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "趋势分析", "趋势流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出搜索词统计详情
     *
     * @param detailList 统计结果列表
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportSearchWordDetail(List<FlowDetail> detailList, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);
        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "搜索词分析", "搜索词流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出区域统计详情
     *
     * @param detailList 统计结果列表
     * @param total      结果总数
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportAreaDetail(List<FlowDetail> detailList, FlowDetail total, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        List<String> totalCols = Arrays.asList("pv", "visitCount", "uv", "ipCount", "avgPv", "avgVisitTime", "bounceRate");
        createTotalSheet(workbook, totalCols, total, "流量概览", headStyle, bodyStyle, floatStyle);

        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "地域分析", "地域流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出区域受访页面统计详情
     *
     * @param detailList 统计结果列表
     * @param total      结果总数
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportVisitUriDetail(List<FlowDetail> detailList, FlowDetail total, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        List<String> totalCols = Arrays.asList("pv", "uv", "downPvCount", "exitCount", "avgVisitTime", "bounceRate");
        createTotalSheet(workbook, totalCols, total, "流量概览", headStyle, bodyStyle, floatStyle);


        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "受访页面分析", "受访页面流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出来源网站统计详情
     *
     * @param detailList 统计结果列表
     * @param total      结果总数
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportSourceWebSiteDetail(List<FlowDetail> detailList, FlowDetail total, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        List<String> totalCols = Arrays.asList("pv", "visitCount", "uv", "ipCount", "avgPv", "avgVisitTime", "bounceRate");
        createTotalSheet(workbook, totalCols, total, "流量概览", headStyle, bodyStyle, floatStyle);


        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "来源网站分析", "来源网站流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出访客统计详情
     *
     * @param detailList 统计结果列表
     * @param total      结果总数
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportVisitorDetail(List<FlowDetail> detailList, FlowDetail total, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "新老访客分析", "新老访客流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出设备统计详情
     *
     * @param detailList 统计结果列表
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportDeviceDetail(List<FlowDetail> detailList, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);
        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "设备分析", "设备分流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出渠道统计详情
     *
     * @param detailList 统计结果列表
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportChannelDetail(List<FlowDetail> detailList, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);
        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "渠道分析", "渠道流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出访客详情列表
     *
     * @param detailList 统计结果列表
     * @param total      结果总数
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportVisitorList(List<FlowDetail> detailList, FlowDetail total, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);
        List<String> totalCols = Arrays.asList("uv", "newUv", "newUvRate", "revisit", "silent", "churn");
        createTotalSheet(workbook, totalCols, total, "流量概览", headStyle, bodyStyle, floatStyle);

        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "用户行为分析", "用户行为流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    public static void exportUserList(List<FlowDetail> detailList,  List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }

        createDetailSheet(workbook, detailList, cols, "用户行为分析", "用户行为流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 创建sheet的列头
     *
     * @param cols      下载列表
     * @param sheet     表单实例
     * @param headStyle 列头样式
     */
    public static void createHeadRow(List<String> cols, Sheet sheet, CellStyle headStyle) {
        cols = resetColsSort(cols);
        String[] detailColumns = new String[cols.size()];
        int[] detailColWidths = new int[cols.size()];
        for (int i = 0; i < cols.size(); i++) {
            DownloadColType colType = DownloadColType.parse(cols.get(i));
            if (colType == null) {
                continue;
            }
            detailColumns[i] = colType.getName();
            detailColWidths[i] = colType.getWidth();
        }

        int detailHeadColIndex = DETAIL_COL_INDEX;
        Row head = sheet.createRow(0);
        for (int i = 0; i < detailColumns.length; ++i) {
            sheet.setColumnWidth(detailHeadColIndex, detailColWidths[i]);
            addCellWithStyle(head, detailHeadColIndex++, headStyle).setCellValue(detailColumns[i]);
        }
    }

    /**
     * 导出访客列表
     *
     * @param pvList         浏览量统计
     * @param visitList      访问统计
     * @param visitTimeList  访问时长统计
     * @param visitUriList   受访页面统计
     * @param latestTimeList 最新流量时间
     * @param request        Http请求
     * @param response       Http响应
     * @throws IOException IO异常
     */
    public static void exportVisitorList(List<BaseUserVisit> pvList, List<BaseUserVisit> visitList, List<BaseUserVisit> visitTimeList, List<BaseUserVisit> visitUriList, List<BaseUserVisit> latestTimeList, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);

        //用户忠诚度-访问页数
        List<String> pvCols = Arrays.asList("index", "userVisitPvCount", "visitCount", "rate");
        Sheet pvSheet = workbook.createSheet("访问页数流量指标分析");
        createHeadRow(pvCols, pvSheet, headStyle);
        for (int i = 0; i < pvList.size(); i++) {
            BaseUserVisit baseUserVisit = pvList.get(i);
            Row row = pvSheet.createRow((i + 1));
            addCellWithStyle(row, 0, bodyStyle).setCellValue((i + 1));
            addCellWithStyle(row, 1, bodyStyle).setCellValue(baseUserVisit.getKey());
            addCellWithStyle(row, 2, bodyStyle).setCellValue(baseUserVisit.getValue());
            addCellWithStyle(row, 3, floatStyle).setCellValue(baseUserVisit.getRate());
        }

        //用户忠诚度-访问深度
        List<String> visitUriCols = Arrays.asList("index", "userVisitPvCountDistinct", "visitCount", "rate");
        Sheet visitUriSheet = workbook.createSheet("访问深度流量指标分析");
        createHeadRow(visitUriCols, visitUriSheet, headStyle);
        for (int i = 0; i < visitUriList.size(); i++) {
            BaseUserVisit baseUserVisit = visitUriList.get(i);
            Row row = visitUriSheet.createRow((i + 1));
            addCellWithStyle(row, 0, bodyStyle).setCellValue((i + 1));
            addCellWithStyle(row, 1, bodyStyle).setCellValue(baseUserVisit.getKey());
            addCellWithStyle(row, 2, bodyStyle).setCellValue(baseUserVisit.getValue());
            addCellWithStyle(row, 3, floatStyle).setCellValue(baseUserVisit.getRate());
        }

        //用户忠诚度-访问时长
        List<String> visitTimeCols = Arrays.asList("index", "userVisitVisitTimeDesc", "visitCount", "rate");
        Sheet visitTimeSheet = workbook.createSheet("访问时长流量指标分析");
        createHeadRow(visitTimeCols, visitTimeSheet, headStyle);
        for (int i = 0; i < visitTimeList.size(); i++) {
            BaseUserVisit baseUserVisit = visitTimeList.get(i);
            Row row = visitTimeSheet.createRow((i + 1));
            addCellWithStyle(row, 0, bodyStyle).setCellValue((i + 1));
            addCellWithStyle(row, 1, bodyStyle).setCellValue(baseUserVisit.getKey());
            addCellWithStyle(row, 2, bodyStyle).setCellValue(baseUserVisit.getValue());
            addCellWithStyle(row, 3, floatStyle).setCellValue(baseUserVisit.getRate());
        }


        //用户忠诚度-上次访问时间
        List<String> latestTimeCols = Arrays.asList("index", "userVisitLeastTimeDesc", "uv", "rate");
        Sheet latestTimeSheet = workbook.createSheet("上次访问时间流量指标分析");
        createHeadRow(latestTimeCols, latestTimeSheet, headStyle);
        for (int i = 0; i < latestTimeList.size(); i++) {
            BaseUserVisit baseUserVisit = latestTimeList.get(i);
            Row row = latestTimeSheet.createRow((i + 1));
            addCellWithStyle(row, 0, bodyStyle).setCellValue((i + 1));
            addCellWithStyle(row, 1, bodyStyle).setCellValue(baseUserVisit.getKey());
            addCellWithStyle(row, 2, bodyStyle).setCellValue(baseUserVisit.getValue());
            addCellWithStyle(row, 3, floatStyle).setCellValue(baseUserVisit.getRate());
        }

        //用户忠诚度-访问次数
        List<String> visitCols = Arrays.asList("index", "userVisitVisitCountDesc", "uv", "rate");
        Sheet visitSheet = workbook.createSheet("访问频次流量指标分析");
        createHeadRow(visitCols, visitSheet, headStyle);
        for (int i = 0; i < visitList.size(); i++) {
            BaseUserVisit baseUserVisit = visitList.get(i);
            Row row = visitSheet.createRow((i + 1));
            addCellWithStyle(row, 0, bodyStyle).setCellValue((i + 1));
            addCellWithStyle(row, 1, bodyStyle).setCellValue(baseUserVisit.getKey());
            addCellWithStyle(row, 2, bodyStyle).setCellValue(baseUserVisit.getValue());
            addCellWithStyle(row, 3, floatStyle).setCellValue(baseUserVisit.getRate());
        }


        downLoadExcel("用户忠诚度分析", workbook, request, response);
    }

    /**
     * 导出操作系统详情列表
     *
     * @param detailList 统计结果列表
     * @param cols       下载列
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    public static void exportOsDetail(List<FlowDetail> detailList, List<String> cols, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        CellStyle bodyStyle = getBodyCellStyle(workbook);
        CellStyle floatStyle = getFloatCellStyle(workbook);
        if (cols == null || cols.size() == 0) {
            cols = new ArrayList<String>();
        }
        createDetailSheet(workbook, detailList, cols, "操作系统分析", "操作系统分流量指标分析", headStyle, bodyStyle, floatStyle, request, response);
    }

    /**
     * 导出事件详情
     *
     * @param heads    表头
     * @param rows     统计结果列表
     * @param request  Http请求
     * @param response Http响应
     * @throws IOException io异常
     */
    public static void exportEventDetail(List<EventPropertySim> heads, List<EventDetail> rows, HttpServletRequest request, HttpServletResponse response) throws IOException {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        CellStyle headStyle = getHeadCellStyle(workbook);
        Sheet detailSheet = workbook.createSheet("事件详情");

        String[] detailColumns = new String[3 + heads.size()];
        detailColumns[0] = "序号";
        detailColumns[1] = "触发时间";
        detailColumns[2] = "用户ID";
        for (int i = 0; i < heads.size(); i++) {
            detailColumns[i + 3] = heads.get(i).getPropertyDisplayName();
        }
        int detailRowIndex = DETAIL_ROW_INDEX;
        int detailHeadColIndex = DETAIL_COL_INDEX;
        Row head = detailSheet.createRow(detailRowIndex++);
        for (int i = 0; i < detailColumns.length; ++i) {
            addCellWithStyle(head, detailHeadColIndex++, headStyle).setCellValue(detailColumns[i]);
        }
        Cell cell = null;
        ObjectMapperUtil objectMapperUtil = new ObjectMapperUtil();
        for (int i = 0; i < rows.size(); i++) {
            EventDetail eventDetail = rows.get(i);
            Row row = detailSheet.createRow(detailRowIndex++);
            cell = row.createCell(0);
            cell.setCellValue((i + 1));
            cell = row.createCell(1);
            cell.setCellValue(eventDetail.getLogTime() != null ? yMdHmsFORMAT.get().format(eventDetail.getLogTime()) : "");
            cell = row.createCell(2);
            cell.setCellValue(eventDetail.getUserId());
            JsonNode eventProp = objectMapperUtil.readTree(eventDetail.getEventProp());
            for (int j = 0; j < heads.size(); j++) {
                EventPropertySim eventPropertySim = heads.get(j);
                cell = row.createCell(3 + j);
                String _field = buildField(eventPropertySim.getPropertyName());
                String _value = "";
                Object _valueObj = eventProp.get(_field);
                if (_valueObj != null) {
                    _value = _valueObj.toString();
                }
                cell.setCellValue(_value);
            }
        }
        downLoadExcel("事件详情", workbook, request, response);
    }

    /**
     * 创建合计表单
     *
     * @param workbook   Workbook
     * @param totalCols  合计列名
     * @param total      合计情况
     * @param sheetName  表单名
     * @param headStyle  表头样式
     * @param bodyStyle  内容样式
     * @param floatStyle 浮点数样式
     */
    private static void createTotalSheet(SXSSFWorkbook workbook, List<String> totalCols, FlowDetail total, String sheetName, CellStyle headStyle, CellStyle bodyStyle, CellStyle floatStyle) {
        Sheet sheet = workbook.createSheet(sheetName);
        //统计title
        addMergedRegion(sheet, TOTAL_FIRST_ROW_INDEX, TOTAL_LAST_ROW_INDEX, TOTAL_FIRST_COL_INDEX, totalCols.size() - 1, TOTAL_ROW_INDEX, TOTAL_COL_INDEX, headStyle, sheetName);

        String[] totalColumns = new String[totalCols.size()];
        int[] totalColWidths = new int[totalCols.size()];
        for (int i = 0; i < totalCols.size(); i++) {
            DownloadColType colType = DownloadColType.parse(totalCols.get(i));
            if (colType == null) {
                continue;
            }
            totalColumns[i] = colType.getName();
            totalColWidths[i] = colType.getWidth();
        }
        // 表头
        int totalRowIndex = TOTAL_POSITION_ROW;
        int totalColIndex = TOTAL_POSITION_COL;

        Row totalHead = sheet.createRow(totalRowIndex++);
        for (int i = 0; i < totalColumns.length; ++i) {
            sheet.setColumnWidth(totalColIndex, totalColWidths[i]);
            addCellWithStyle(totalHead, totalColIndex++, headStyle).setCellValue(totalColumns[i]);
        }
        Row totalRow = sheet.createRow(totalRowIndex++);
        totalColIndex = TOTAL_POSITION_COL;
        if (totalCols.contains("pv")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getPv());
        }
        if (totalCols.contains("visitCount")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getVisitCount());
        }
        if (totalCols.contains("uv")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getUv());
        }
        if (totalCols.contains("newUv")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getNewUv());
        }
        if (totalCols.contains("newUvRate")) {
            addCellWithStyle(totalRow, totalColIndex++, floatStyle).setCellValue(total.getNewUvRate());
        }
        if (totalCols.contains("ipCount")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getIpCount());
        }

        if (totalCols.contains("downPvCount")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getDownPvCount());
        }

        if (totalCols.contains("exitCount")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getExitCount());
        }

        if (totalCols.contains("entryCount")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getEntryCount());
        }

        if (totalCols.contains("avgPv")) {
            DecimalFormat decimalFormat = new DecimalFormat("0");
            decimalFormat.setRoundingMode(RoundingMode.UP);
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(decimalFormat.format(total.getAvgPv()));
        }
        if (totalCols.contains("avgVisitTime")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(TimeUtils.getTimeString(((long) total.getAvgVisitTime())));
        }
        if (totalCols.contains("bounceRate")) {
            addCellWithStyle(totalRow, totalColIndex++, floatStyle).setCellValue(total.getBounceRate());
        }

        if (totalCols.contains("revisit")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getRevisit());
        }
        if (totalCols.contains("silent")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getSilent());
        }
        if (totalCols.contains("churn")) {
            addCellWithStyle(totalRow, totalColIndex++, bodyStyle).setCellValue(total.getChurn());
        }

    }

    /**
     * @param workbook   Workbook
     * @param rows       统计列表
     * @param cols       下载列
     * @param fileName   下载文件名
     * @param sheetName  表单名
     * @param headStyle  表头样式
     * @param bodyStyle  内容样式
     * @param floatStyle 浮点数样式
     * @param request    Http请求
     * @param response   Http响应
     * @throws IOException io异常
     */
    private static void createDetailSheet(SXSSFWorkbook workbook, List<FlowDetail> rows, List<String> cols, String fileName, String sheetName, CellStyle headStyle, CellStyle bodyStyle, CellStyle floatStyle, HttpServletRequest request, HttpServletResponse response) throws IOException {
        cols = resetColsSort(cols);
        Sheet detailSheet = workbook.createSheet(sheetName);
        String[] detailColumns = new String[cols.size()];
        int[] detailColWidths = new int[cols.size()];


        for (int i = 0; i < cols.size(); i++) {
            DownloadColType colType = DownloadColType.parse(cols.get(i));
            if (colType == null) {
                continue;
            }
            detailColumns[i] = colType.getName();
            detailColWidths[i] = colType.getWidth();
            if ("搜索词分析".equals(fileName)) {
                if ("pv".equals(cols.get(i))) {
                    detailColumns[i] = "搜索次数";
                }
                if ("pvRate".equals(cols.get(i))) {
                    detailColumns[i] = "搜索次数占比(%)";
                }
            }
        }
        int detailRowIndex = DETAIL_ROW_INDEX;
        int detailHeadColIndex = DETAIL_COL_INDEX;
        Row head = detailSheet.createRow(detailRowIndex++);
        for (int i = 0; i < detailColumns.length; ++i) {
            detailSheet.setColumnWidth(detailHeadColIndex, detailColWidths[i]);
            addCellWithStyle(head, detailHeadColIndex++, headStyle).setCellValue(detailColumns[i]);
        }
        int index = 1;
        DecimalFormat decimalFormat = new DecimalFormat("0");
        decimalFormat.setRoundingMode(RoundingMode.UP);
        for (FlowDetail flowDetail : rows) {
            Row row = detailSheet.createRow(detailRowIndex++);
            addCell(cols, row, bodyStyle, floatStyle, flowDetail, index++, decimalFormat);
        }
        downLoadExcel(fileName, workbook, request, response);
    }

    /**
     * 创建带样式的单元格
     *
     * @param row         表单行实例
     * @param colPosition 列位置
     * @param cellStyle   单元格样式
     * @return {@link Cell }
     */
    private static Cell addCellWithStyle(Row row, int colPosition, CellStyle cellStyle) {
        Cell cell = row.createCell(colPosition);
        cell.setCellStyle(cellStyle);
        return cell;
    }

    /**
     * 创建单元格
     *
     * @param cols       下载列
     * @param row        表单行实例
     * @param bodyStyle  内容样式
     * @param floatStyle 浮点数样式
     * @param flowDetail 统计详情
     * @param index      行数
     */
    private static void addCell(List<String> cols, Row row, CellStyle bodyStyle, CellStyle floatStyle, FlowDetail flowDetail, int index, DecimalFormat decimalFormat) {
        int detailColIndex = DETAIL_COL_INDEX;
        if (cols.contains("index")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(index);
        }
        if (cols.contains("sourcesite")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getSourcesite());
        }
        if (cols.contains("latestReferrer")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getLatestReferrer());
        }
        if (cols.contains("distinctId")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getDistinctId());
        }
        if (cols.contains("userId")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getUserId());
        }
        if (cols.contains("visitorType")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getVisitorType());
        }
        if (cols.contains("searchword")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getSearchword());
        }
        if (cols.contains("statTime")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getStatTime());
        }
        if (cols.contains("device")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getDevice());
        }
        if (cols.contains("os")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getOs());
        }
        if (cols.contains("channel")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getChannel());
        }
        if (cols.contains("country")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getCountry());
        }
        if (cols.contains("province")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getProvince());
        }
        if (cols.contains("city")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getCity());
        }
        if (cols.contains("uri")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getUri());
        }
        if (cols.contains("uriPath")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getUriPath());
        }
        if (cols.contains("title")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getTitle());
        }
        if (cols.contains("pv")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getPv());
        }
        if (cols.contains("pvRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getPvRate());
        }
        if (cols.contains("visitCount")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getVisitCount());
        }
        if (cols.contains("visitCountRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getVisitCountRate());
        }
        if (cols.contains("uv")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getUv());
        }
        if (cols.contains("uvRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getUvRate());
        }
        if (cols.contains("newUv")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getNewUv());
        }
        if (cols.contains("newUvRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getNewUvRate());
        }
        if (cols.contains("ipCount")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getIpCount());
        }
        if (cols.contains("ipCountRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getIpCountRate());
        }
        if (cols.contains("bounceRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getBounceRate());
        }
        if (cols.contains("entryCount")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getEntryCount());
        }
        if (cols.contains("downPvCount")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getDownPvCount());
        }

        if (cols.contains("exitCount")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(flowDetail.getExitCount());
        }
        if (cols.contains("avgVisitTime")) {
            addCellWithStyle(row, detailColIndex++, bodyStyle).setCellValue(TimeUtils.getTimeString(((long) flowDetail.getAvgVisitTime())));
        }
        if (cols.contains("exitRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getExitRate());
        }


        if (cols.contains("visitTime")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(TimeUtils.getTimeString(flowDetail.getVisitTime()));
        }
        if (cols.contains("visitTimeRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(flowDetail.getVisitTimeRate());
        }

        if (cols.contains("avgPv")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(decimalFormat.format(flowDetail.getAvgPv()));
        }
        if (cols.contains("avgPvRate")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue("");
        }
        if (cols.contains("latestTime")) {
            addCellWithStyle(row, detailColIndex++, floatStyle).setCellValue(yMdHmsFORMAT.get().format(flowDetail.getLatestTime()));
        }

    }

    /**
     * 合并指定区域
     *
     * @param sheet     表单实例
     * @param firstRow  首行
     * @param lastRow   末行
     * @param firstCol  首列
     * @param lastCol   末列
     * @param rowIndex  行位置
     * @param colIndex  列位置
     * @param headStyle 表头样式
     * @param value     单元格值
     */
    private static void addMergedRegion(Sheet sheet, int firstRow, int lastRow, int firstCol, int lastCol, int rowIndex, int colIndex, CellStyle headStyle, String value) {
        CellRangeAddress cra = new CellRangeAddress(firstRow, lastRow, firstCol, lastCol);
        sheet.addMergedRegion(cra);
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        addCellWithStyle(row, colIndex, headStyle).setCellValue(value);
    }

    /**
     * 获取表头的单元格样式
     *
     * @param workbook Workbook
     * @return {@link CellStyle }
     */
    private static CellStyle getHeadCellStyle(Workbook workbook) {
        CellStyle style = getBaseCellStyle(workbook);

        // font
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    /**
     * 获取内容的单元格样式
     *
     * @param workbook Workbook
     * @return {@link CellStyle }
     */
    private static CellStyle getBodyCellStyle(Workbook workbook) {
        return getBaseCellStyle(workbook);
    }

    /**
     * 获取浮点值的单元格样式
     *
     * @param workbook Workbook
     * @return {@link CellStyle }
     */
    private static CellStyle getFloatCellStyle(Workbook workbook) {
        CellStyle style = getBaseCellStyle(workbook);

        DataFormat df = workbook.createDataFormat();
        style.setDataFormat(df.getFormat("#,##0.00"));
        return style;
    }

    /**
     * 获取单元格基本样式
     *
     * @param workbook Workbook
     * @return {@link CellStyle }
     */
    private static CellStyle getBaseCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();


        // align
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.TOP);

        // border
        style.setBorderBottom(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setBorderLeft(BorderStyle.THIN);
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setBorderRight(BorderStyle.THIN);
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        style.setBorderTop(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());

        return style;
    }

    /**
     * excel下载
     *
     * @param fileName 下载时的文件名称
     * @param workbook excel数据
     * @param request  Http请求
     * @param response Http响应
     * @throws IOException io异常
     */
    private static void downLoadExcel(String fileName, Workbook workbook, HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            fileName = browserCharCodeFun(request, fileName);
            response.setCharacterEncoding("UTF-8");
            response.setHeader("content-Type", "application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            throw new IOException(e.getMessage());
        }
    }

    /**
     * 火狐浏览器下载文件,文件名乱码问题公共方法
     *
     * @param request Http请求
     * @param name Http响应
     * @return {@link String }
     */
    private static String browserCharCodeFun(HttpServletRequest request, String name) {
        try {
            String userAgent = request.getHeader("user-agent").toLowerCase();
            if (userAgent.contains("msie") || userAgent.contains("like gecko")) {
                // win10 ie edge 浏览器 和其他系统的ie
                name = URLEncoder.encode(name, "UTF-8");
            } else {
                // fe
                try {
                    name = URLEncoder.encode(name, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return name;
    }

    /**
     * 重置下载列
     *
     * @param cols 下载列表
     * @return {@link List }<{@link String }>
     */
    private static List<String> resetColsSort(List<String> cols) {
        List<String> sortCols = new ArrayList<String>();
        for (String initCol : initCols) {
            for (String col : cols) {
                if (initCol.equalsIgnoreCase(col)) {
                    sortCols.add(col);
                }
            }
        }
        return sortCols;
    }

    private static String buildField(String field) {
        return field;
    }
}

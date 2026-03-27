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

package com.zcunsoft.clklog.manage.models.normalproperty;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.CellExtra;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class ImportUserPropertyListener extends AnalysisEventListener<PropertyImportModel> {

	private final int HEAD_ROW_NUM;

	public ImportUserPropertyListener() {
		this(1);
	}

	public ImportUserPropertyListener(int headRowNumber) {
		this.HEAD_ROW_NUM = headRowNumber;
	}

	private List<PropertyImportModel> list = new ArrayList<>();

	private List<CellExtra> cellExtraList = new ArrayList<>();

	@Override
	public void invoke(PropertyImportModel excelData, AnalysisContext analysisContext) {
		log.info(" data -> {}", excelData);
		if (analysisContext.readRowHolder().getRowIndex() >= HEAD_ROW_NUM) {
//			System.out.println(analysisContext.readRowHolder().getRowIndex());
			list.add(excelData);
		}
	}

	@Override
	public void extra(CellExtra extra, AnalysisContext context) {
//        log.info(" extra -> {}", extra);
		CellExtraTypeEnum type = extra.getType();
		switch (type) {
		case MERGE: {
			if (extra.getRowIndex() >= HEAD_ROW_NUM) {
				cellExtraList.add(extra);
			}
			break;
		}
		default: {
		}
		}
	}

	@Override
	public void doAfterAllAnalysed(AnalysisContext analysisContext) {
		log.info(" doAfterAllAnalysed");

		// 读取完成 填充合并过的单元格
		if (cellExtraList != null && cellExtraList.size() > 0) {
			mergeExcelData(list, cellExtraList, HEAD_ROW_NUM);
		}
	}

	public List<PropertyImportModel> getList() {
		return list;
	}

	public List<CellExtra> getCellExtraList() {
		return cellExtraList;
	}

	private void mergeExcelData(List<PropertyImportModel> excelDataList, List<CellExtra> cellExtraList,
			int headRowNum) {
		cellExtraList.forEach(cellExtra -> {
			int firstRowIndex = cellExtra.getFirstRowIndex() - headRowNum;
			int lastRowIndex = cellExtra.getLastRowIndex() - headRowNum;
			int firstColumnIndex = cellExtra.getFirstColumnIndex();
			int lastColumnIndex = cellExtra.getLastColumnIndex();
			// 获取初始值 合并单元格左上角的值
			Object initValue = getInitValueFromList(firstRowIndex, firstColumnIndex, excelDataList);
			// 设置值 把合并单元格左上角的值 设置到合并区域的每一个单元格
			for (int i = firstRowIndex; i <= lastRowIndex; i++) {
				for (int j = firstColumnIndex; j <= lastColumnIndex; j++) {
					setInitValueToList(initValue, i, j, excelDataList);
				}
			}
		});
	}

	private void setInitValueToList(Object filedValue, Integer rowIndex, Integer columnIndex,
			List<PropertyImportModel> data) {
		PropertyImportModel object = data.get(rowIndex);

		for (Field field : object.getClass().getDeclaredFields()) {
			field.setAccessible(true);
			ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
			if (annotation != null) {
				if (annotation.index() == columnIndex) {
					try {
						field.set(object, filedValue);
						break;
					} catch (IllegalAccessException e) {
						log.error("设置合并单元格的值异常：{}", e.getMessage());
					}
				}
			}
		}
	}

	private Object getInitValueFromList(Integer firstRowIndex, Integer firstColumnIndex,
			List<PropertyImportModel> data) {
		Object filedValue = null;
		PropertyImportModel object = data.get(firstRowIndex);
		for (Field field : object.getClass().getDeclaredFields()) {
			field.setAccessible(true);
			ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
			if (annotation != null) {
				if (annotation.index() == firstColumnIndex) {
					try {
						filedValue = field.get(object);
						break;
					} catch (IllegalAccessException e) {
						log.error("设置合并单元格的初始值异常：{}", e.getMessage());
					}
				}
			}
		}
		return filedValue;
	}

}

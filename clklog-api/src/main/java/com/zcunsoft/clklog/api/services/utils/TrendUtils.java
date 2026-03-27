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

package com.zcunsoft.clklog.api.services.utils;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;

import com.zcunsoft.clklog.api.entity.clickhouse.VisitorChunrAndRemainModel;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorBaseChurn;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorBaseChurnData;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorBaseRemain;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorBaseRemainData;
import com.zcunsoft.clklog.api.utils.TimeUtils;

public class TrendUtils {

	private static final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

	private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.####"));

	public static List<GetVisitorBaseRemain> getVisitorBaseRemainList(
			VisitorChunrAndRemainModel visitorChunrAndRemainModel, String timeType) {

		List<GetVisitorBaseRemain> getVisitorRemainList = new ArrayList<GetVisitorBaseRemain>();
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol0(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol1(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol2(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol3(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol4(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol5(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol6(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol7(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol8(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol9(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol10(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol11(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol12(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol13(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol14(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol15(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol16(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol17(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol18(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol19(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol20(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol21(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol22(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol23(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol24(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol25(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol26(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol27(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol28(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol29(),
				timeType);
		getVisitorRemainList = getVisitorBaseRemain(getVisitorRemainList, visitorChunrAndRemainModel.getCol30(),
				timeType);

		return getVisitorRemainList;
	}

	public static List<GetVisitorBaseRemain> getVisitorBaseRemain(List<GetVisitorBaseRemain> getVisitorRemainList,
			String col, String timeType) {
		GetVisitorBaseRemain getVisitorRemain = new GetVisitorBaseRemain();
		if (StringUtils.isBlank(col)) {
			return getVisitorRemainList;
		}
		System.out.println(col);
		String[] datas = col.substring(1, col.length() - 1).split(",");
		if (datas.length < 2) {
			return getVisitorRemainList;
		}
		Timestamp time = null;
		String statTime = datas[0];
		if (DimensionType.day.getValue().equals(timeType)) {
			time = new Timestamp(Timestamp.valueOf((datas[0] + " 00:00:00")).getTime());
		} else if (DimensionType.week.getValue().equals(timeType)) {
			long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(Timestamp.valueOf(statTime + " 00:00:00"));
			if (weekframe[1] != weekframe[0]) {
				statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(weekframe[1]));
			}
			time = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
		} else if (DimensionType.month.getValue().equals(timeType)) {
			long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(Timestamp.valueOf(statTime + " 00:00:00"));
			if (monthframe[1] != monthframe[0]) {
				statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(monthframe[1]));
			}
			time = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
		}
		long uvCount = Long.parseLong(datas[1].trim());
		getVisitorRemain.setRawStatTime(statTime);
		getVisitorRemain.setRawUvCount(uvCount);
		List<GetVisitorBaseRemainData> rows = new ArrayList<>();
		for (int i = 2; i < datas.length; i++) {
			if (StringUtils.isEmpty(datas[i]) || datas[i].trim().length() == 0) {
				continue;
			}
			long remain = Long.parseLong(datas[i].trim());
			float remainRate = 0;
			if (uvCount > 0) {
				remainRate = remain * 1.0f / uvCount;
			}
			GetVisitorBaseRemainData getVisitorBaseRemainData = new GetVisitorBaseRemainData();
			getVisitorBaseRemainData.setRemainRate(Float.parseFloat(decimalFormat.get().format(remainRate)));
			getVisitorBaseRemainData.setRemainCount(remain);
			if (DimensionType.day.getValue().equals(timeType)) {
				time = new Timestamp(time.getTime() + DateUtils.MILLIS_PER_DAY);
				getVisitorBaseRemainData.setStatTime(yMdFORMAT.get().format(time));
			} else if (DimensionType.week.getValue().equals(timeType)) {
				long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(time);
				getVisitorBaseRemainData.setStatTime(yMdFORMAT.get().format(new Timestamp(weekframe[0])) + "~"
						+ yMdFORMAT.get().format(new Timestamp(weekframe[1])));
				time = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
			} else if (DimensionType.month.getValue().equals(timeType)) {
				long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(time);
				getVisitorBaseRemainData.setStatTime(yMdFORMAT.get().format(new Timestamp(monthframe[0])) + "~"
						+ yMdFORMAT.get().format(new Timestamp(monthframe[1])));
				time = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
			}
			rows.add(getVisitorBaseRemainData);
		}
		getVisitorRemain.setRows(rows);
		getVisitorRemainList.add(getVisitorRemain);
		return getVisitorRemainList;
	}

	public static List<GetVisitorBaseChurn> getVisitorBaseChurnList(
			VisitorChunrAndRemainModel visitorChunrAndRemainModel, String timeType) {

		List<GetVisitorBaseChurn> getVisitorChurnList = new ArrayList<GetVisitorBaseChurn>();
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol0(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol1(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol2(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol3(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol4(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol5(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol6(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol7(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol8(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol9(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol10(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol11(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol12(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol13(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol14(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol15(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol16(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol17(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol18(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol19(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol20(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol21(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol22(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol23(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol24(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol25(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol26(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol27(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol28(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol29(), timeType);
		getVisitorChurnList = getVisitorBaseChrun(getVisitorChurnList, visitorChunrAndRemainModel.getCol30(), timeType);

		return getVisitorChurnList;
	}

	public static List<GetVisitorBaseChurn> getVisitorBaseChrun(List<GetVisitorBaseChurn> getVisitorChurnList,
			String col, String timeType) {
		GetVisitorBaseChurn getVisitorChurn = new GetVisitorBaseChurn();
		if (StringUtils.isBlank(col)) {
			return getVisitorChurnList;
		}
		System.out.println(col);
		String[] datas = col.substring(1, col.length() - 1).split(",");
		if (datas.length < 2) {
			return getVisitorChurnList;
		}
		Timestamp time = null;
		String statTime = datas[0];
		if (DimensionType.day.getValue().equals(timeType)) {
			time = new Timestamp(Timestamp.valueOf((datas[0] + " 00:00:00")).getTime());
		} else if (DimensionType.week.getValue().equals(timeType)) {
			long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(Timestamp.valueOf(statTime + " 00:00:00"));
			if (weekframe[1] != weekframe[0]) {
				statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(weekframe[1]));
			}
			time = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
		} else if (DimensionType.month.getValue().equals(timeType)) {
			long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(Timestamp.valueOf(statTime + " 00:00:00"));
			if (monthframe[1] != monthframe[0]) {
				statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(monthframe[1]));
			}
			time = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
		}

		long uvCount = Long.parseLong(datas[1].trim());
		getVisitorChurn.setRawStatTime(statTime);
		getVisitorChurn.setRawUvCount(uvCount);
		List<GetVisitorBaseChurnData> rows = new ArrayList<>();
		for (int i = 2; i < datas.length; i++) {
			if (StringUtils.isEmpty(datas[i]) || datas[i].trim().length() == 0) {
				continue;
			}
			long churn = Long.parseLong(datas[i].trim());
			float churnRate = 0;
			if (uvCount > 0) {
				churnRate = churn * 1.0f / uvCount;
			}
			GetVisitorBaseChurnData getVisitorBaseChurnData = new GetVisitorBaseChurnData();
			getVisitorBaseChurnData.setChurnRate(Float.parseFloat(decimalFormat.get().format(churnRate)));
			getVisitorBaseChurnData.setChurnCount(churn);
			if (DimensionType.day.getValue().equals(timeType)) {
				time = new Timestamp(time.getTime() + DateUtils.MILLIS_PER_DAY);
				getVisitorBaseChurnData.setStatTime(yMdFORMAT.get().format(time));
			} else if (DimensionType.week.getValue().equals(timeType)) {
				long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(time);
				getVisitorBaseChurnData.setStatTime(yMdFORMAT.get().format(new Timestamp(weekframe[0])) + "~"
						+ yMdFORMAT.get().format(new Timestamp(weekframe[1])));
				time = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
			} else if (DimensionType.month.getValue().equals(timeType)) {
				long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(time);
				getVisitorBaseChurnData.setStatTime(yMdFORMAT.get().format(new Timestamp(monthframe[0])) + "~"
						+ yMdFORMAT.get().format(new Timestamp(monthframe[1])));
				time = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
			}
			rows.add(getVisitorBaseChurnData);
		}
		getVisitorChurn.setRows(rows);
		getVisitorChurnList.add(getVisitorChurn);
		return getVisitorChurnList;
	}
}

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

package com.zcunsoft.clklog.ups.util;

import com.zcunsoft.clklog.common.exception.ServiceException;
import com.zcunsoft.clklog.ups.cfg.UpsSetting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author : HMF
 * @Description :
 * @Date : Created in 22:22 2022/12/27
 */
public class CrtClkTblUtil {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final UpsSetting upsSetting;
	private final DataSource dataSource;

	public CrtClkTblUtil(UpsSetting upsSetting, DataSource dataSource) {
		this.upsSetting = upsSetting;
		this.dataSource = dataSource;
	}

	public static String TYPE_STRING = "String";

	public static String TYPE_DATE = "Date";
	
	public static String TYPE_DECIMAL = "Decimal64(4)";

	public static String TYPE_DATETIME = "DateTime64(2)";

	public static String TYPE_INT8 = "UInt8";

	private static String distinctCol = "user_id";

	private static String valueCol = "value";

	private static String verCol = "base_time";

	private static String delCol = "del_flag";

	private static String STAT_DATE = "stat_date";

	private static String UPDATE_TIME = "update_time";

	private String[] cols = { STAT_DATE, distinctCol, UPDATE_TIME, valueCol };

	private String[] colTypes = { TYPE_DATE, TYPE_STRING, TYPE_DATETIME, null };

	private String[] order = { STAT_DATE, distinctCol };


	private void execute(String sqlStr) {
		logger.info(sqlStr);
		try (Connection connection = dataSource.getConnection()) {
			// 自动关闭连接
			Statement statement = connection.createStatement();
			boolean result = statement.execute(sqlStr);
			statement.close();
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("", e);
			throw new ServiceException("动态建表异常", 500);
		}
	}

	private void createTable(String tableName, String valueType, String engineSQL, String partSQL) {
		StringBuilder sqlStr = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(tableName).append(" (");
		for (int i = 0; i < cols.length; i++) {
			sqlStr.append(i == 0 ? "" : ",").append(cols[i]).append(" ")
					.append(colTypes[i] == null ? valueType : colTypes[i]);
		}
		sqlStr.append(") ENGINE =").append(engineSQL).append(partSQL);
		if (!engineSQL.startsWith("Distributed")) {
			sqlStr.append(" ORDER BY (");
			for (int i = 0; i < order.length; i++) {
				sqlStr.append(i == 0 ? "" : ",").append(order[i]);
			}
			sqlStr.append(")");
		}
		execute(sqlStr.toString());
	}

	public void createTable(String tableName, String valueType) {
		if (upsSetting.isClusterClickhouse()) {
			createTable(upsSetting.getDatabase() + "." + tableName + "_local on cluster bigdata", valueType,
					"ReplicatedMergeTree('" + upsSetting.getPath() + tableName + "_local/{shard}/', '{replica}')",
					" PARTITION BY toYYYYMM(" + verCol + ") ");
			createTable(upsSetting.getDatabase() + "." + tableName + " on cluster bigdata", valueType,
					"Distributed('bigdata', '" + upsSetting.getDatabase() + "', '" + tableName + "_local')",
					" PARTITION BY toYYYYMM(" + verCol + ") ");
		} else {
			createTable(tableName, valueType, "MergeTree", " PARTITION BY toYYYYMM(" + verCol + ") ");
		}
	}

	public void createReplaceTable(String tableName, String valueType) {
		if (upsSetting.isClusterClickhouse()) {
			createTable(upsSetting.getDatabase() + "." + tableName + "_local on cluster bigdata", valueType,
					"ReplicatedReplacingMergeTree('" + upsSetting.getPath() + tableName
							+ "_local/{shard}/', '{replica}'," + verCol + "," + delCol + ")",
					"");
			createTable(upsSetting.getDatabase() + "." + tableName + " on cluster bigdata", valueType,
					"Distributed('bigdata', '" + upsSetting.getDatabase() + "', '" + tableName + "_local')", "");

		} else {
			createTable(tableName, valueType, "ReplacingMergeTree(" + verCol + "," + delCol + ")", "");
		}
	}

	public void createReplacingTable(String tableName, String valueType) {
		if (upsSetting.isClusterClickhouse()) {
			createTable(upsSetting.getDatabase() + "." + tableName + "_local on cluster bigdata", valueType,
					"ReplicatedReplacingMergeTree('" + upsSetting.getPath() + tableName
							+ "_local/{shard}/', '{replica}'," + verCol + "," + delCol + ")",
					"");
			createTable(upsSetting.getDatabase() + "." + tableName + " on cluster bigdata", valueType,
					"Distributed('bigdata', '" + upsSetting.getDatabase() + "', '" + tableName + "_local')", "");

		} else {
			createTable(tableName, valueType, "ReplacingMergeTree", " PARTITION BY " + STAT_DATE + " ");
		}
	}

	public void createSumTable(String tableName) {
		if (upsSetting.isClusterClickhouse()) {
			createTable(upsSetting.getDatabase() + "." + tableName + "_local on cluster bigdata", TYPE_DECIMAL,
					"ReplicatedSummingMergeTree('" + upsSetting.getPath() + tableName + "_local/{shard}/', '{replica}',"
							+ valueCol + ")",
					"");
			createTable(upsSetting.getDatabase() + "." + tableName + " on cluster bigdata", TYPE_DECIMAL,
					"Distributed('bigdata', '" + upsSetting.getDatabase() + "', '" + tableName + "_local')", "");
		} else {
			createTable(tableName, TYPE_DECIMAL, "SummingMergeTree(" + valueCol + ")", "");
		}

	}

}

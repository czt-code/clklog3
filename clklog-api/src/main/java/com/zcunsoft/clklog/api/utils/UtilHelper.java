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

package com.zcunsoft.clklog.api.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.zcunsoft.clklog.api.models.ProjectSetting;
import org.apache.commons.lang3.StringUtils;

/**
 * 辅助类.
 */
public final class UtilHelper {

	/**
	 * 读取文件的所有行. 计划修改为不从文件读取
	 *
	 * @param filePath 文件路径
	 * @return 文件的所有行 list
	 */
	@Deprecated
	public static List<String> loadFileAllLine(String filePath) {
		InputStreamReader fr = null;

		File f = new File(filePath);

		List<String> lineList = null;
		try {
			fr = new InputStreamReader(new FileInputStream(f), "GB2312");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (fr != null) {
			BufferedReader br = new BufferedReader(fr);
			String line = "";

			try {
				lineList = new ArrayList<String>();
				while ((line = br.readLine()) != null) {
					lineList.add(line);
				}

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				br.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				fr.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return lineList;

	}

	/**
	 * 解析url,排除指定参数.
	 *
	 * @param rawurl              url
	 * @param projectName         项目编码
	 * @param htForProjectSetting 项目配置
	 * @return 排除参数后的url
	 */
	public static String parseUrl(String rawurl, String projectName,
			ConcurrentMap<String, ProjectSetting> htForProjectSetting) {
		String excludedParams = "";

		ProjectSetting projectSetting = htForProjectSetting.get(projectName);
		if (projectSetting != null) {
			excludedParams = projectSetting.getExcludedUrlParams();
		}

		if (StringUtils.isNotBlank(excludedParams)) {
			String[] urlPairArray = rawurl.split("((?=[?#/&])|(?<=[?#/&]))", -1);
			StringBuilder parsedUrl = new StringBuilder();
			HashMap<String, String> delimiterMap = new HashMap<>();
			delimiterMap.put("/", "/");
			delimiterMap.put("?", "?");
			delimiterMap.put("&", "&");
			delimiterMap.put("#", "#");

			String[] paramsList = excludedParams.split("\n");
			for (String urlPair : urlPairArray) {
				if (delimiterMap.containsKey(urlPair)) {
					parsedUrl.append(urlPair);
				} else {
					String parseUrlPair = urlPair;
					for (String params : paramsList) {
						if (parseUrlPair.contains(params + "=")) {
							parseUrlPair = parseUrlPair.replaceAll("^" + params + "=[\\w\\W]+", params + "=");
						} else {
							parseUrlPair = parseUrlPair.replaceAll("[\\w\\W]+=" + params + "$", "=" + params);
						}
					}
					parsedUrl.append(parseUrlPair);
				}
			}
			return parsedUrl.toString();
		} else {
			return rawurl;
		}
	}

	public static void main(String[] args) {
		String sql ="SELECT count(1) AS total,level_index,_dim_date_,dim_1 FROM ( SELECT _dim_date_,dim_1,arrayWithConstant(CAST(ifNull(level, 0), 'Int32'), 1) AS levels,arrayJoin(arrayEnumerate(levels)) AS level_index FROM ( SELECT user_id,_dim_date_,dim_1,windowFunnel(86400)(toDateTime(log_time), event_name ='eventfunnel23', event_name ='eventfunnel22', event_name ='eventfunnel21', event_name ='eventfunnel20', event_name ='eventfunnel19', event_name ='eventfunnel18', event_name ='eventfunnel17', event_name ='eventfunnel16', event_name ='eventfunnel15', event_name ='eventfunnel14') AS level FROM ( SELECT log_time,u0.event_name AS event_name,_dim_date_,u0.user_id AS user_id,if(u0.event_name = d1.event_name, u0.dim_1, arrayJoin(d1.`dim_1`)) AS dim_1 FROM ( SELECT log_time,event_name,user_id,CAST(event_prop.`event_prop_024` AS String) AS dim_1,formatDateTime(log_time, '%Y-%m-%d') AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel23')  UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel22') ) AS ts_1 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel21') ) AS ts_2 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel20') ) AS ts_3 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel19') ) AS ts_4 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel18') ) AS ts_5 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel17') ) AS ts_6 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel16') ) AS ts_7 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel15') ) AS ts_8 UNION ALL  SELECT log_time,event_name,user_id,dim_1,arrayJoin(arrayDistinct(arrayMap(x -> formatDateTime(x, '%Y-%m-%d'), _dim_date_))) AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1,timeSlots(toDateTime(date_add(second, -57600, log_time)), 86400, 86400) AS _dim_date_ FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'eventfunnel14') ) AS ts_9) AS u0 LEFT JOIN ( SELECT user_id,'eventfunnel23' AS event_name,groupArrayDistinct(100)(CAST(event_prop.`event_prop_024` AS String)) AS dim_1 FROM log_event AS log_event WHERE  (project_name = :projectName)  AND (event_name='eventfunnel23')  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  GROUP BY user_id) AS d1 ON u0.user_id=d1.user_id) AS u GROUP BY GROUPING SETS ((user_id),(user_id,_dim_date_,dim_1))) AS g1) AS g2 GROUP BY level_index,_dim_date_,dim_1\r\n"
				+ "";
		sql = sql.replaceAll(":projectName", "'clklogapp'");
		sql = sql.replace(":afterDate", "'2024-03-01'");
//		sql = sql.replace("FROM log_event ", "FROM clklog.log_event ");
		sql = sql.replace("FROM log_event_clklogapp ", "FROM clklog_wt2.log_event_clklogapp ");
		System.out.println("d1:");
		System.out.println(sql.replace(":beforeDate", "'2024-03-01'"));
		System.out.println("d7:");
		System.out.println(sql.replace(":beforeDate", "'2024-03-07'"));
		System.out.println("m1:");
		System.out.println(sql.replace(":beforeDate", "'2024-03-31'"));
		System.out.println("m3:");
		System.out.println(sql.replace(":beforeDate", "'2024-05-31'"));
		System.out.println("m6:");
		System.out.println(sql.replace(":beforeDate", "'2024-08-31'"));
	}

}

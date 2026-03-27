INSERT INTO ${CLKLOG_LOG_DB}.user_visituri_bydate
SELECT ':cal_date' AS stat_date
     , If(t3.lib = '', 'all', t3.lib) AS lib
     , multiIf(t3.project_name = '', 'all', t3.project_name = 'N/A', '', t3.project_name) AS project_name
     , If(t3.is_first_day = '', 'all', t3.is_first_day) AS is_first_day
     , multiIf(t3.country = '', 'all', t3.country = 'N/A', '', t3.country) AS country
     , multiIf(t3.province = '', 'all', t3.province = 'N/A', '', t3.province) AS province
     , t3.v1_uri, t3.v2_5_uri, t3.v6_10_uri, t3.v11_20_uri, t3.v21_30_uri
     , t3.v31_40_uri, t3.v41_50_uri, t3.v51_100_uri, t3.v100_uri, NOW() AS update_time
FROM (
         SELECT lib, project_name, is_first_day
              , if(country = '', 'N/A', country) AS country
              , if(province = '', 'N/A', province) AS province
              , countDistinct(if(pv = 1, distinct_id, NULL)) AS v1_uri
		, countDistinct(if(pv >= 2 AND pv <= 5, distinct_id, NULL)) AS v2_5_uri
		, countDistinct(if(pv >= 6 AND pv <= 10, distinct_id, NULL)) AS v6_10_uri
		, countDistinct(if(pv >= 11 AND pv <= 20, distinct_id, NULL)) AS v11_20_uri
		, countDistinct(if(pv >= 21 AND pv <= 30, distinct_id, NULL)) AS v21_30_uri
		, countDistinct(if(pv >= 31 AND pv <= 40, distinct_id, NULL)) AS v31_40_uri
		, countDistinct(if(pv >= 41 AND pv <= 50, distinct_id, NULL)) AS v41_50_uri
		, countDistinct(if(pv >= 51 AND pv <= 100, distinct_id, NULL)) AS v51_100_uri
              , countDistinct(if(pv >= 101, distinct_id, NULL)) AS v100_uri
         FROM (
                  SELECT lib, project_name, is_first_day, country, province
			, distinct_id, countDistinct(url) as pv
                  FROM (
                           SELECT lib, project_name, is_first_day, country, province
                                , distinct_id
				, if(url = '' or url='url的domain解析失败', 'N/A', url) AS url
			FROM ${CLKLOG_LOG_DB}.log_analysis
			WHERE stat_date = ':cal_date'
			AND event in('$pageview','$AppViewScreen','$MPViewScreen','ClkViewScreen')
                       ) t1
                  GROUP BY lib, project_name, is_first_day, country, province, distinct_id
              ) t2
         GROUP BY lib, project_name, is_first_day, country, province WITH CUBE
     ) t3

INSERT INTO ${CLKLOG_LOG_DB}.visitor_base_bydate
SELECT ':cal_date' AS stat_date
	, lib
	, project_name
	, t1.is_first_day AS is_first_day
     , If(t1.country = '', '未知国家', t1.country) AS country
     , If(t1.province = '', '未知省份', t1.province) AS province
	, distinct_id AS distinct_id
	,NOW() AS update_time
FROM (
	SELECT lib, project_name,is_first_day, country, province, distinct_id
			FROM ${CLKLOG_LOG_DB}. log_analysis
			WHERE stat_date = ':cal_date'
           AND ((lib = 'js'
             AND event = '$pageview')
					OR (lib IN ('MiniProgram','iOS', 'Android')
						AND event IN ('$AppViewScreen', '$MPViewScreen')) OR event = 'ClkViewScreen')
			GROUP BY lib, project_name,is_first_day, country, province, distinct_id
     ) t1

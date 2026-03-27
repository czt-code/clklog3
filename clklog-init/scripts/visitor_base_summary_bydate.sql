INSERT INTO ${CLKLOG_LOG_DB}.visitor_base_summary_bydate
SELECT ':cal_date' AS stat_date
	, If(t1.lib = '', 'all', t1.lib) AS lib
	, multiIf(t1.project_name = '', 'all', t1.project_name = 'N/A', '', t1.project_name) AS project_name
	, multiIf(t1.country = '', 'all', t1.country = 'N/A', '未知国家', t1.country) AS country
	, multiIf(t1.province = '', 'all', t1.province = 'N/A', '未知省份', t1.province) AS province
	, t1.uv AS uv
	,NOW() AS update_time
FROM (
	SELECT lib, project_name, country, province,countDistinct(distinct_id) uv
			FROM ${CLKLOG_LOG_DB}. visitor_base_bydate
			WHERE stat_date <= ':cal_date'
			GROUP BY lib, project_name, country, province WITH CUBE
) t1

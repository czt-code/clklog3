INSERT INTO ${CLKLOG_LOG_DB}.visitor_trend
SELECT 'day', 'active', project_name, stat_date,${table_alias}, countDistinct(distinct_id) AS active_count
     , countDistinct(if(is_first_day = 'true', distinct_id, NULL)) AS new_count
     , NOW() AS update_time
FROM ${CLKLOG_LOG_DB}.visitor_base_bydate t
WHERE t.stat_date >= ':cal_date'
  AND t.stat_date <= ':previous_date'
GROUP BY project_name, stat_date ${array_group}
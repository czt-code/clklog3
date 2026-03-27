INSERT INTO ${CLKLOG_LOG_DB}.user_trend
SELECT 'day', 'active', project_name, stat_date,${table_alias}, countDistinct(user_id) AS active_count
     , countDistinct(if(is_first_day = 'true', user_id, NULL)) AS new_count
     , NOW() AS update_time
FROM ${CLKLOG_LOG_DB}.user_base_bydate t
WHERE t.stat_date >= ':cal_date'
  AND t.stat_date <= ':previous_date'
GROUP BY project_name, stat_date ${array_group}

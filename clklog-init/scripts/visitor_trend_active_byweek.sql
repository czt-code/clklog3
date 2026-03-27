INSERT INTO ${CLKLOG_LOG_DB}.visitor_trend
SELECT 'week', 'active', project_name
     , concat(formatDateTime(t2.stat_date, '%F'), ' ', if(formatDateTime(dateAdd(t2.stat_date, 6), '%F') > ':previous_date', ':previous_date', formatDateTime(dateAdd(t2.stat_date, 6), '%F'))) AS stat_date
     , ${table_alias}, countDistinct(t2.distinct_id) AS active_count
     , countDistinct(if(is_first_day = 'true', distinct_id, NULL)) AS new_count
     , NOW() AS update_time
FROM (
         SELECT project_name, lib, country, province
              , toStartOfWeek(stat_date, 1) AS stat_date, distinct_id
              , is_first_day
         FROM ${CLKLOG_LOG_DB}.visitor_base_bydate t
         WHERE t.stat_date >= ':cal_date'
           AND t.stat_date <= ':previous_date'
         ) t2
GROUP BY t2.project_name, t2.stat_date  ${array_group}
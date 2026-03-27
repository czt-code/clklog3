INSERT INTO ${CLKLOG_LOG_DB}.visitor_trend
SELECT 'month', 'revisit', t2.project_name
     , concat(formatDateTime(t2.stat_date, '%F'), ' ', if(formatDateTime(dateAdd(day, -1, dateAdd(month, 1, t2.stat_date)), '%F') > ':previous_date', ':previous_date', formatDateTime(dateAdd(day, -1, dateAdd(month, 1, t2.stat_date)), '%F'))) AS stat_date
     , ${table_alias}
     , countDistinct(t2.distinct_id) - countDistinct(if(t3.distinct_id = '', NULL, t3.distinct_id)) AS revisit_count
     , countDistinct(if(t3.distinct_id = '', NULL, t3.distinct_id)) as continuous_active_count, NOW() AS update_time
FROM (
         SELECT project_name, toStartOfMonth(stat_date) AS stat_date, distinct_id, lib
              , country, province
         FROM ${CLKLOG_LOG_DB}.visitor_base_bydate t
         WHERE is_first_day = 'false'
           AND t.stat_date >= ':cal_date'
           AND t.stat_date <= ':previous_date'
     ) t2
         LEFT JOIN (
    SELECT distinct_id, project_name, stat_date
    FROM ${CLKLOG_LOG_DB}.visitor_base_bydate
    WHERE stat_date >= dateAdd(toDate(':cal_date 00:00:00'), -31)
      AND stat_date <= toStartOfMonth(toDate(':previous_date 00:00:00'))
) t3
                   ON t2.distinct_id = t3.distinct_id
                       AND t2.project_name = t3.project_name
                       AND toStartOfMonth(t3.stat_date) = toStartOfMonth(dateAdd(t2.stat_date, -1))
GROUP BY project_name, stat_date  ${array_group}

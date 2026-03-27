INSERT INTO ${CLKLOG_LOG_DB}.channel_overview
SELECT t1.project_name, ':time_type' AS time_type, ':time_scope' AS time_scope, t1.lib, t1.pv, t1.ip_count
     , t1.visit_count, t1.uv, t1.new_uv, t1.visit_time, t1.bounce_count
     , t2.uv_count, NOW() AS update_time
FROM (
         SELECT project_name, lib, sum(pv) AS pv
              , sum(ip_count) AS ip_count, sum(visit_count) AS visit_count
              , sum(uv) AS uv, sum(new_uv) AS new_uv
              , sum(visit_time) AS visit_time, sum(bounce_count) AS bounce_count
         FROM ${CLKLOG_LOG_DB}.channel_detail_bydate t
         WHERE t.is_first_day = 'all'
           AND t.country = 'all'
           AND t.province = 'all'
           AND t.stat_date >= ':cal_date'
           AND t.stat_date <= ':previous_date'
         GROUP BY t.lib, project_name
         ) t1
         LEFT JOIN (
    SELECT project_name
         , if(lib = '', 'all', lib) AS lib2
         , countDistinct(distinct_id) AS uv_count
    FROM ${CLKLOG_LOG_DB}.visitor_base_bydate
    WHERE stat_date >= ':cal_date'
      AND stat_date <= ':previous_date'
    GROUP BY GROUPING SETS ((lib, project_name), (project_name))
    ) t2
                   ON t1.lib = t2.lib2
                       AND t1.project_name = t2.project_name
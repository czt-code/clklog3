INSERT INTO ${CLKLOG_LOG_DB}.user_base_bydate
SELECT ':cal_date' AS stat_date, lib, project_name, t1.is_first_day AS is_first_day
     , If(t1.country = '', '未知国家', t1.country) AS country
     , If(t1.province = '', '未知省份', t1.province) AS province
     , user_id, NOW() AS update_time
FROM (
         SELECT lib, project_name, is_first_day, country, province
              , user_id
         FROM ${CLKLOG_LOG_DB}.log_analysis
         WHERE stat_date = ':cal_date'
           AND event IN ('$pageview', '$AppViewScreen', '$MPViewScreen', 'ClkViewScreen')
         GROUP BY lib, project_name, is_first_day, country, province, user_id
     ) t1

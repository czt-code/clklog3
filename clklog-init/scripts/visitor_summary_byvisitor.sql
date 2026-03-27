INSERT INTO ${CLKLOG_LOG_DB}.visitor_summary_byvisitor
SELECT ':cal_date' AS stat_date, lib, project_name, is_first_day
     , arrayStringConcat(groupArrayArray(country), ',') AS country
     , arrayStringConcat(groupArrayArray(province), ',') AS province
     , distinct_id, sum(pv) AS pv2, countDistinct(event_session_id) AS visit_count
     , 0, 0, arrayUniq(groupUniqArrayArray(client_ip)) AS ip_count
     , sum(diff) / 1000 AS visit_time
     , sum(multiIf(pv = 1, 1, 0)) AS bounce_count
     , max(latest_time) AS latest_time, NOW() AS update_time
FROM (
         SELECT lib, project_name, is_first_day, event_session_id
              , groupUniqArray(if(country = '', '未知国家', country)) AS country
              , groupUniqArray(if(province = '', '未知省份', province)) AS province
              , groupUniqArray(client_ip) AS client_ip, distinct_id AS distinct_id
              , arraySort(groupUniqArray(stat_date)) AS stat_dates
              , min(log_time) AS first_time
              , toUnixTimestamp64Milli(max(log_time)) - toUnixTimestamp64Milli(min(log_time)) AS diff
              , max(log_time) AS latest_time
              , count(multiIf(lib = 'js'
                                  AND event = '$pageview', event, lib IN ('iOS', 'Android')
                                  AND event = '$AppViewScreen', event, lib = 'MiniProgram'
                                  AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL)) AS pv
         FROM ${CLKLOG_LOG_DB}.log_analysis
         WHERE stat_date <= ':cal_date'
           AND stat_date >= ':previous_date'
           AND event_session_id <> ''
         GROUP BY event_session_id, lib, project_name, is_first_day, distinct_id
     ) t3
WHERE indexOf(stat_dates, toDate(':cal_date')) = 1
GROUP BY lib, project_name, is_first_day, distinct_id

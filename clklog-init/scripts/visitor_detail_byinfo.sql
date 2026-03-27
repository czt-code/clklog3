INSERT INTO ${CLKLOG_LOG_DB}.visitor_detail_byinfo
SELECT stat_date, lib, project_name, is_first_day
     , arrayStringConcat(arrayMap(x -> x[1], info), ',') AS country
     , arrayStringConcat(arrayMap(x -> x[2], info), ',') AS province
     , arrayStringConcat(arrayMap(x -> x[3], info), ',') AS city
     , distinct_id
     , arrayStringConcat(arrayMap(x -> x[4], info), ',') AS client_ip
     , arrayStringConcat(arrayMap(x -> x[5], info), ',') AS brand
     , latest_time, first_time, visit_time, visit_count, pv2
     , bounce_count, NOW() AS update_time
FROM (
         SELECT ':cal_date' AS stat_date, lib, project_name, is_first_day
              , groupUniqArrayArray(info) AS info, distinct_id
              , max(latest_time) AS latest_time, min(first_time) AS first_time
              , sum(diff) / 1000 AS visit_time, countDistinct(event_session_id) AS visit_count
              , sum(pv) AS pv2
              , sum(multiIf(pv = 1, 1, 0)) AS bounce_count
         FROM (
                  SELECT lib, project_name, is_first_day, event_session_id
                       , groupUniqArray(array(country, province, city, client_ip, brand)) AS info
                       , distinct_id AS distinct_id, arraySort(groupUniqArray(stat_date)) AS stat_dates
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
              ) t1
         WHERE indexOf(stat_dates, toDate(':cal_date')) = 1
         GROUP BY lib, project_name, is_first_day, distinct_id
     ) t2

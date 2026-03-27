INSERT INTO ${CLKLOG_LOG_DB}.user_detail_byinfo
SELECT stat_date, project_name, user_id
     , arrayStringConcat(distinct_id_aa, ',') AS distinct_ids
     , arrayStringConcat(lib_aa, ',') AS lib
     , arrayStringConcat(is_first_day_aa, ',') AS is_first_day
     , arrayStringConcat(arrayMap(x -> x[1], info), ',') AS country
     , arrayStringConcat(arrayMap(x -> x[2], info), ',') AS province
     , arrayStringConcat(arrayMap(x -> x[3], info), ',') AS city
     , arrayStringConcat(arrayMap(x -> x[4], info), ',') AS client_ip
     , arrayStringConcat(brand_aa, ',') AS brand, latest_time
     , first_time, visit_time, visit_count, pv2, NOW() AS update_time
FROM (
         SELECT ':cal_date' AS stat_date, project_name, user_id
              , groupUniqArrayArray(distinct_id_a) AS distinct_id_aa
              , groupUniqArrayArray(info_a) AS info
              , groupUniqArrayArray(brand_a) AS brand_aa
              , groupUniqArrayArray(lib_a) AS lib_aa
              , groupUniqArrayArray(is_first_day_a) AS is_first_day_aa
              , max(latest_time) AS latest_time, min(first_time) AS first_time
              , sum(diff) / 1000 AS visit_time, countDistinct(event_session_id) AS visit_count
              , sum(pv) AS pv2
         FROM (
                  SELECT project_name, user_id, event_session_id
                       , groupUniqArray(distinct_id) AS distinct_id_a
                       , groupUniqArray(array(country, province, city, client_ip)) AS info_a
                       , groupUniqArray(brand) AS brand_a
                       , groupUniqArray(lib) AS lib_a
                       , groupUniqArray(is_first_day) AS is_first_day_a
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
                  GROUP BY project_name, user_id, event_session_id
              ) t1
         WHERE indexOf(stat_dates, toDate(':cal_date')) = 1
         GROUP BY project_name, user_id
     ) t2

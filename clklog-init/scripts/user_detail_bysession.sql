INSERT INTO ${CLKLOG_LOG_DB}.user_detail_bysession
SELECT formatDateTime(first_time, '%F'), project_name AS project_name, user_id
     , event_session_id
     , arrayStringConcat(arrayMap(x -> x[1], info), ',') AS country
     , arrayStringConcat(arrayMap(x -> x[2], info), ',') AS province
     , arrayStringConcat(arrayMap(x -> x[3], info), ',') AS client_ip
     , arrayStringConcat(referrer_host, ',') AS sourcesite
     , arrayStringConcat(search_keyword, ',') AS searchword, first_time
     , latest_time, timeDiff(first_time, latest_time), pv, NOW() AS update_time
FROM (
         SELECT project_name AS project_name
              , groupUniqArray(array(country, province, client_ip)) AS info
              , count(multiIf(lib = 'js'
                                  AND event = '$pageview', event, lib IN ('iOS', 'Android')
                                  AND event = '$AppViewScreen', event, lib = 'MiniProgram'
                                  AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL)) AS pv
              , user_id, event_session_id AS event_session_id, min(log_time) AS first_time
              , max(log_time) AS latest_time
              , arraySort(groupUniqArray(stat_date)) AS stat_dates
              , groupUniqArray(if(latest_referrer_host = ''
                                      OR latest_referrer_host = 'url的domain解析失败', '直接访问', latest_referrer_host)) AS referrer_host
              , groupUniqArray(latest_search_keyword) AS search_keyword
         FROM ${CLKLOG_LOG_DB}.log_analysis
         WHERE stat_date <= ':cal_date'
           AND stat_date >= ':previous_date'
           AND event_session_id <> ''
         GROUP BY project_name, user_id, event_session_id
     ) t1
WHERE indexOf(stat_dates, toDate(':cal_date')) > 0

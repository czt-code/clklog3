INSERT INTO ${CLKLOG_LOG_DB}.session_detail_bydate
SELECT stat_dates[1], event_session_id, arraySort(groupUniqArray(stat_date)) AS stat_dates
     , min(log_time) AS min_time, max(log_time) AS max_time
     , now()
FROM ${CLKLOG_LOG_DB}.log_analysis
WHERE stat_date <= ':cal_date'
  AND stat_date >= ':previous_date'
  AND event IN ('$pageview', '$AppViewScreen', '$MPViewScreen', 'ClkViewScreen')
GROUP BY event_session_id;
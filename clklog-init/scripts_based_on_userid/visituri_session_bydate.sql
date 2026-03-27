INSERT INTO ${CLKLOG_LOG_DB}.visituri_session_bydate
SELECT stat_dates[1], event_session_id, lib, project_name
     , if(country = '', 'N/A', country) AS country
     , if(province = '', 'N/A', province) AS province
     , is_first_day
     , if(url = ''
              OR url = 'url的domain解析失败', 'N/A', url) AS url
     , if(url_path = '', 'N/A', url_path) AS url_path
     , coalesce(anyIf(title, event in  ('$WebPageLeave','$MPPageLeave','$AppPageLeave')), 'N/A') AS title
     , arraySort(groupUniqArray(stat_date)) AS stat_dates
     , count(multiIf(lib = 'js'
                         AND event = '$pageview', event, lib IN ('iOS', 'Android')
                         AND event = '$AppViewScreen', event, lib = 'MiniProgram'
                         AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL)) AS pv
     , sum(if(event in  ('$WebPageLeave','$MPPageLeave','$AppPageLeave'),event_duration, 0)) AS diff
     , now()
FROM ${CLKLOG_LOG_DB}.log_analysis
WHERE stat_date <= ':cal_date'
  AND stat_date >= ':previous_date'
GROUP BY event_session_id, lib, project_name, is_first_day, country, province, url, url_path;

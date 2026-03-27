INSERT INTO ${CLKLOG_LOG_DB}.internal_searchword_detail_bydate
SELECT ':cal_date' AS stat_date, lib, project_name, is_first_day
     , if(country = '', '未知国家', country) AS country
     , if(province = '', '未知省份', province) AS province
     , internal_search_keyword, count(t1.pv) AS pv, 0
     , COUNTDistinct(t1.user) AS uv, COUNTDistinct(t1.new_user) AS new_uv
     , COUNTDistinct(t1.client_ip) AS ip_count, 0, 0
     , NOW() AS update_time
FROM (
         SELECT lib, project_name, is_first_day, country, province
              , internal_search_keyword
              , multiIf(lib = 'js'
                            AND event = '$pageview', event, lib IN ('iOS', 'Android')
                            AND event = '$AppViewScreen', event, lib = 'MiniProgram'
                            AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL) AS pv
              , multiIf(lib = 'js'
                            AND event = '$pageview', distinct_id, lib IN ('iOS', 'Android')
                            AND event = '$AppViewScreen', distinct_id, lib = 'MiniProgram'
                            AND event = '$MPViewScreen', distinct_id, event = 'ClkViewScreen', distinct_id, NULL) AS user
		, multiIf(lib = 'js'
		AND event = '$pageview'
		AND is_first_day = 'true', distinct_id, lib IN ('iOS', 'Android')
		AND event = '$AppViewScreen'
		AND is_first_day = 'true', distinct_id, lib = 'MiniProgram'
		AND event = '$MPViewScreen'
		AND is_first_day = 'true', distinct_id, event = 'ClkViewScreen'
			AND is_first_day = 'true', distinct_id, NULL) AS new_user
		, client_ip
         FROM ${CLKLOG_LOG_DB}.log_analysis
         WHERE stat_date = ':cal_date'
           AND internal_search_keyword NOT IN ('取值异常', '未取到值_直接打开', '未取到值', 'url的domain解析失败', '')
     ) t1
GROUP BY lib, project_name, is_first_day, country, province, internal_search_keyword

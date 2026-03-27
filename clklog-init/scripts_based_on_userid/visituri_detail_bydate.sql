INSERT INTO ${CLKLOG_LOG_DB}.visituri_detail_bydate
SELECT ':cal_date' AS stat_date
     , If(t2.lib = '', 'all', t2.lib) AS lib
     , multiIf(t2.project_name = '', 'all', t2.project_name = 'N/A', '', t2.project_name) AS project_name
     , If(t2.is_first_day = '', 'all', t2.is_first_day) AS is_first_day
     , multiIf(t2.country = '', 'all', t2.country = 'N/A', '', t2.country) AS country
     , multiIf(t2.province = '', 'all', t2.province = 'N/A', '', t2.province) AS province
     , If(t2.urlAndPathAndTitle[1] = '', 'all', t2.urlAndPathAndTitle[1]) AS url
     , If(t2.urlAndPathAndTitle[2] = '', 'all', t2.urlAndPathAndTitle[2]) AS url_path
     , If(t2.urlAndPathAndTitle[3] = '', 'all', t2.urlAndPathAndTitle[3]) AS title
     , If(startsWith(url, 'http'), concat(protocol(url), '://', domain(url)), '')
     , t2.pv, t4.visit_count, t2.uv, t2.new_uv, t2.ip_count
     , t4.visit_time, t5.bounce_count, t5.entry_count, t5.exit_count, t5.down_pv_count
     , NOW() AS update_time
FROM (
         SELECT ${table_alias}
              , count(t1.pv) AS pv, COUNTDistinct(t1.user) AS uv
              , COUNTDistinct(t1.new_user) AS new_uv, COUNTDistinct(t1.client_ip) AS ip_count
         FROM (
                  SELECT lib, project_name, is_first_day
                       , if(country = '', 'N/A', country) AS country
                       , if(province = '', 'N/A', province) AS province
                       , if(url = ''
                                OR url = 'url的domain解析失败', 'N/A', url) AS url
                       , multiIf(lib = 'js'
                                     AND event = '$pageview', event, lib IN ('iOS', 'Android')
                                     AND event = '$AppViewScreen', event, lib = 'MiniProgram'
                                     AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL) AS pv
                       , multiIf(lib = 'js'
                                     AND event = '$pageview', user_id, lib IN ('iOS', 'Android')
                                     AND event = '$AppViewScreen', user_id, lib = 'MiniProgram'
                                     AND event = '$MPViewScreen', user_id, event = 'ClkViewScreen', user_id, NULL) AS user
			, multiIf(lib = 'js'
			AND event = '$pageview'
			AND is_first_day = 'true', user_id, lib IN ('iOS', 'Android')
			AND event = '$AppViewScreen'
			AND is_first_day = 'true', user_id, lib = 'MiniProgram'
			AND event = '$MPViewScreen'
			AND is_first_day = 'true', user_id, event = 'ClkViewScreen'
				AND is_first_day = 'true', user_id, NULL) AS new_user
			, client_ip
			, if(title = '', 'N/A', title) AS title
			, if(url_path = '', 'N/A', url_path) AS url_path
		FROM ${CLKLOG_LOG_DB}.log_analysis
		WHERE stat_date = ':cal_date'
              ) t1
         GROUP BY ${array_group}
     ) t2
         LEFT JOIN (
    SELECT ${table_alias}
         , countDistinct(event_session_id) AS visit_count, sum(visit_time) AS visit_time
    FROM (
             SELECT stat_date, event_session_id, lib, project_name, country
                  , province, is_first_day, url, url_path, title
                  , stat_dates, pv, visit_time
             FROM ${CLKLOG_LOG_DB}.visituri_session_bydate
             WHERE stat_date = ':cal_date'
             ) t3
    WHERE indexOf(stat_dates, toDate(':cal_date')) = 1
    GROUP BY ${array_group}
) t4
                   ON t2.lib = t4.lib
                       AND t2.project_name = t4.project_name
                       AND t2.country = t4.country
                       AND t2.province = t4.province
                       AND t2.is_first_day = t4.is_first_day
                       AND t2.urlAndPathAndTitle = t4.urlAndPathAndTitle
         LEFT JOIN (
    SELECT ${table_alias}
         , count(exit_session) AS exit_count, count(down_pv_session) AS down_pv_count
         , count(entry_session) AS entry_count, sum(bounce_flag) as bounce_count
    FROM (
             SELECT t_e_c1.lib AS lib, t_e_c1.project_name AS project_name, t_e_c1.is_first_day AS is_first_day, t_e_c1.country AS country, t_e_c1.province AS province
                  , t_e_c1.event_session_id AS event_session_id
                  , if(t_e_c1.url = ''
                           OR url = 'url的domain解析失败', 'N/A', url) AS url
                  , if(t_e_c1.title = '', 'N/A', title) AS title
                  , if(t_e_c1.url_path = '', 'N/A', url_path) AS url_path
                  , if(t_e_c1.log_time = t_e_c2.max_time, event_session_id, NULL) AS exit_session
                  , if(t_e_c1.log_time > t_e_c2.min_time
                           AND t_e_c1.log_time <= t_e_c2.max_time, event_session_id, NULL) AS down_pv_session
                  , if(t_e_c1.log_time = t_e_c2.min_time, event_session_id, NULL) AS entry_session
                  , if(t_e_c2.max_time = t_e_c2.min_time, 1, 0) AS bounce_flag
             FROM (
                      SELECT lib, project_name, is_first_day
                           , if(country = '', 'N/A', country) AS country
                           , if(province = '', 'N/A', province) AS province
                           , event_session_id, url, url_path, title, log_time
                      FROM ${CLKLOG_LOG_DB}.log_analysis
                      WHERE stat_date = ':cal_date'
                        AND event IN ('$pageview', '$AppViewScreen', '$MPViewScreen', 'ClkViewScreen')
                      ) t_e_c1
                      LEFT JOIN (
                 SELECT stat_date, event_session_id, stat_dates, min_time, max_time
                 FROM ${CLKLOG_LOG_DB}.session_detail_bydate
                 WHERE stat_date = ':cal_date'
                 ) t_e_c2
                                ON t_e_c1.event_session_id = t_e_c2.event_session_id
             ) t_e_c3
    GROUP BY ${array_group}
    ) t5
                   ON t2.lib = t5.lib
                       AND t2.project_name = t5.project_name
                       AND t2.country = t5.country
                       AND t2.province = t5.province
                       AND t2.is_first_day = t5.is_first_day
                       AND t2.urlAndPathAndTitle = t5.urlAndPathAndTitle

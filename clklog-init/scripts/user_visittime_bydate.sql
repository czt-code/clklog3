INSERT INTO ${CLKLOG_LOG_DB}.user_visittime_bydate
SELECT ':cal_date' AS stat_date
     , If(t3.lib = '', 'all', t3.lib) AS lib
     , multiIf(t3.project_name = '', 'all', t3.project_name = 'N/A', '', t3.project_name) AS project_name
     , If(t3.is_first_day = '', 'all', t3.is_first_day) AS is_first_day
     , multiIf(t3.country = '', 'all', t3.country = 'N/A', '', t3.country) AS country
     , multiIf(t3.province = '', 'all', t3.province = 'N/A', '', t3.province) AS province
     , t3.vt0_10_uv, t3.vt10_30_uv, t3.vt30_60_uv, t3.vt60_120_uv, t3.vt120_180_uv
     , t3.vt180_240_uv, t3.vt240_300_uv, t3.vt300_600_uv, t3.vt600_1800_uv, t3.vt1800_3600_uv
     , t3.vt3600_uv, NOW() AS update_time
FROM (
         SELECT lib, project_name, is_first_day
              , if(country = '', 'N/A', country) AS country
              , if(province = '', 'N/A', province) AS province
              , countDistinct(if(visit_time < 10, distinct_id, NULL)) AS vt0_10_uv
              , countDistinct(if(visit_time >= 10
                                     AND visit_time < 30, distinct_id, NULL)) AS vt10_30_uv
              , countDistinct(if(visit_time >= 30
                                     AND visit_time < 60, distinct_id, NULL)) AS vt30_60_uv
              , countDistinct(if(visit_time >= 60
                                     AND visit_time < 120, distinct_id, NULL)) AS vt60_120_uv
              , countDistinct(if(visit_time >= 120
                                     AND visit_time < 180, distinct_id, NULL)) AS vt120_180_uv
              , countDistinct(if(visit_time >= 180
                                     AND visit_time < 240, distinct_id, NULL)) AS vt180_240_uv
              , countDistinct(if(visit_time >= 240
                                     AND visit_time < 300, distinct_id, NULL)) AS vt240_300_uv
              , countDistinct(if(visit_time >= 300
                                     AND visit_time < 600, distinct_id, NULL)) AS vt300_600_uv
              , countDistinct(if(visit_time >= 600
                                     AND visit_time < 1800, distinct_id, NULL)) AS vt600_1800_uv
              , countDistinct(if(visit_time >= 1800
                                     AND visit_time < 3600, distinct_id, NULL)) AS vt1800_3600_uv
              , countDistinct(if(visit_time >= 3600, distinct_id, NULL)) AS vt3600_uv
         FROM (
                  SELECT distinct_id, lib, project_name, is_first_day, country
                       , province, sum(diff) / 1000 AS visit_time
                  FROM (
                           SELECT distinct_id, lib, project_name, is_first_day, country
                                , province, arraySort(groupUniqArray(stat_date)) AS stat_dates
                                , toUnixTimestamp64Milli(max(log_time)) - toUnixTimestamp64Milli(min(log_time)) AS diff
			FROM ${CLKLOG_LOG_DB}.log_analysis
			WHERE stat_date <= ':cal_date'
				AND stat_date >= ':previous_date'
                             AND event_session_id <> ''
                           GROUP BY event_session_id, distinct_id, lib, project_name, is_first_day, country, province
                       ) t1
		WHERE indexOf(stat_dates, toDate(':cal_date')) = 1
                  GROUP BY lib, project_name, is_first_day, country, province, distinct_id
              ) t2
         GROUP BY lib, project_name, is_first_day, country, province WITH CUBE
     ) t3

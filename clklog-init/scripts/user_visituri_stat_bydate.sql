INSERT INTO ${CLKLOG_LOG_DB}.user_visituri_stat_bydate
SELECT ':cal_date' AS stat_date
     , If(t3.lib = '', 'all', t3.lib) AS lib
     , multiIf(t3.project_name = '', 'all', t3.project_name = 'N/A', '', t3.project_name) AS project_name
     , If(t3.is_first_day = '', 'all', t3.is_first_day) AS is_first_day
     , multiIf(t3.country = '', 'all', t3.country = 'N/A', '', t3.country) AS country
     , multiIf(t3.province = '', 'all', t3.province = 'N/A', '', t3.province) AS province
     , t3.pv0_uv, t3.pv1_uv, t3.pv2_5_uv, t3.pv6_10_uv, t3.pv11_20_uv
     , t3.pv21_30_uv, t3.pv31_40_uv, t3.pv41_50_uv, t3.pv51_100_uv, t3.pv101_uv
     , t3.v1_uri, t3.v2_5_uri, t3.v6_10_uri, t3.v11_20_uri, t3.v21_30_uri
     , t3.v31_40_uri, t3.v41_50_uri, t3.v51_100_uri, t3.v100_uri, NOW() AS update_time
FROM (
         SELECT lib, project_name, is_first_day
              , if(country = '', 'N/A', country) AS country
              , if(province = '', 'N/A', province) AS province
              , countDistinct(if(pv = 0, distinct_id, NULL)) AS pv0_uv
              , countDistinct(if(pv = 1, distinct_id, NULL)) AS pv1_uv
              , countDistinct(if(pv >= 2
                                     AND pv <= 5, distinct_id, NULL)) AS pv2_5_uv
              , countDistinct(if(pv >= 6
                                     AND pv <= 10, distinct_id, NULL)) AS pv6_10_uv
              , countDistinct(if(pv >= 11
                                     AND pv <= 20, distinct_id, NULL)) AS pv11_20_uv
              , countDistinct(if(pv >= 21
                                     AND pv <= 30, distinct_id, NULL)) AS pv21_30_uv
              , countDistinct(if(pv >= 31
                                     AND pv <= 40, distinct_id, NULL)) AS pv31_40_uv
              , countDistinct(if(pv >= 41
                                     AND pv <= 50, distinct_id, NULL)) AS pv41_50_uv
              , countDistinct(if(pv >= 51
                                     AND pv <= 100, distinct_id, NULL)) AS pv51_100_uv
              , countDistinct(if(pv >= 101, distinct_id, NULL)) AS pv101_uv
              , countDistinct(if(url_count = 1, distinct_id, NULL)) AS v1_uri
              , countDistinct(if(url_count >= 2
                                     AND url_count <= 5, distinct_id, NULL)) AS v2_5_uri
              , countDistinct(if(url_count >= 6
                                     AND url_count <= 10, distinct_id, NULL)) AS v6_10_uri
              , countDistinct(if(url_count >= 11
                                     AND url_count <= 20, distinct_id, NULL)) AS v11_20_uri
              , countDistinct(if(url_count >= 21
                                     AND url_count <= 30, distinct_id, NULL)) AS v21_30_uri
              , countDistinct(if(url_count >= 31
                                     AND url_count <= 40, distinct_id, NULL)) AS v31_40_uri
              , countDistinct(if(url_count >= 41
                                     AND url_count <= 50, distinct_id, NULL)) AS v41_50_uri
              , countDistinct(if(url_count >= 51
                                     AND url_count <= 100, distinct_id, NULL)) AS v51_100_uri
              , countDistinct(if(url_count >= 101, distinct_id, NULL)) AS v100_uri
         FROM (
                  SELECT lib, project_name, is_first_day, country, province
                       , distinct_id, count(t1.pv) AS pv, countDistinct(url) AS url_count
                  FROM (
                           SELECT lib, project_name, is_first_day, country, province
                                , distinct_id
                                , multiIf(lib = 'js'
                                              AND event = '$pageview', event, lib IN ('iOS', 'Android')
                                              AND event = '$AppViewScreen', event, lib = 'MiniProgram'
                                              AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL) AS pv
                                , multiIf(lib = 'js'
                                              AND event = '$pageview', url, lib IN ('iOS', 'Android')
                                              AND event = '$AppViewScreen', url, lib = 'MiniProgram'
                                              AND event = '$MPViewScreen', url, event = 'ClkViewScreen', event, NULL) AS url
                           FROM ${CLKLOG_LOG_DB}.log_analysis
                           WHERE stat_date = ':cal_date'
                       ) t1
                  GROUP BY lib, project_name, is_first_day, country, province, distinct_id
              ) t2
         GROUP BY lib, project_name, is_first_day, country, province WITH CUBE
     ) t3

// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

package com.zcunsoft.clklog.manage.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import com.zcunsoft.clklog.manage.cfg.ClklogManageSetting;
import com.zcunsoft.clklog.manage.cfg.RedisConstsConfig;
import com.zcunsoft.clklog.manage.commons.PropertyType;
import com.zcunsoft.clklog.manage.models.conf.ConfProperty;
import com.zcunsoft.clklog.manage.models.conf.ConfUpdate;
import com.zcunsoft.clklog.manage.models.enums.AttrDataType;
import com.zcunsoft.clklog.manage.models.enums.ConfUpdateType;
import com.zcunsoft.clklog.manage.utils.IOUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 配置更新服务
 */
@Service
public class ConfUpdateServiceImpl implements IConfUpdateService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private final ClklogManageSetting clklogManageSetting;

    private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

    private final ObjectMapperUtil objectMapper;

    private final StringRedisTemplate redisTemplate;

    private final RedisConstsConfig redisConstsConfig;

    private final TypeReference<ConfUpdate> confUpdateTypeReference = new TypeReference<ConfUpdate>() {
    };

    public ConfUpdateServiceImpl(ClklogManageSetting clklogManageSetting, NamedParameterJdbcTemplate clickHouseJdbcTemplate,
                                 ObjectMapperUtil objectMapper, StringRedisTemplate redisTemplate, RedisConstsConfig redisConstsConfig) {
        this.clklogManageSetting = clklogManageSetting;
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
        this.redisConstsConfig = redisConstsConfig;
    }


    @Override
    public void addConfUpdate(String projectName, ConfUpdateType updateType, List<ConfProperty> confPropertyList) {
        try {
            List<String> confUpdateList = new ArrayList<>();
            if (updateType.equals(ConfUpdateType.CreateTable) || updateType.equals(ConfUpdateType.DropTable)) {

                ConfUpdate confUpdate = new ConfUpdate();
                confUpdate.setProjectName(projectName);
                confUpdate.setUpdateType(updateType.getName());

                confUpdateList.add(objectMapper.writeValueAsString(confUpdate));
            } else if (updateType.equals(ConfUpdateType.AddProp) || updateType.equals(ConfUpdateType.DropProp)) {
                if (confPropertyList != null) {

                    ConfUpdate confUpdate = new ConfUpdate();
                    confUpdate.setProjectName(projectName);
                    confUpdate.setUpdateType(updateType.getName());
                    confUpdate.setConfPropertyList(confPropertyList);

                    confUpdateList.add(objectMapper.writeValueAsString(confUpdate));
                }
            }

            RedisSerializer<String> rs = (RedisSerializer<String>) redisTemplate.getKeySerializer();
            redisTemplate.executePipelined(new RedisCallback<Object>() {
                @Override
                public Object doInRedis(RedisConnection connection) throws DataAccessException {
                    byte[] byKey = rs.serialize(redisConstsConfig.getConfUpdateQueue());
                    for (String confUpdate : confUpdateList) {
                        connection.rPush(byKey, rs.serialize(confUpdate));
                    }
                    return null;
                }
            });
        } catch (Exception ex) {
            logger.error("addConfUpdate error {} ", ex, projectName);
        }
    }

    @Override
    public void handleConfUpdate() {
        String queueKey = redisConstsConfig.getConfUpdateQueue();
        String confUpdateMsg = redisTemplate.opsForList().leftPop(queueKey, 1,
                TimeUnit.SECONDS);
        if (confUpdateMsg != null) {
            do {
                ConfUpdate confUpdate = null;
                try {
                    confUpdate = objectMapper.readValue(confUpdateMsg, confUpdateTypeReference);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }

                if (confUpdate != null) {
                    switch (ConfUpdateType.valueOf(confUpdate.getUpdateType())) {
                        case CreateTable:
                            createTableOfProject(confUpdate.getProjectName());
                            break;
                        case DropTable:
                            dropTableOfProject(confUpdate.getProjectName());
                            break;
                        case AddProp:
                            addPropOfProject(confUpdate);
                            break;
                        case DropProp:
                            dropPropOfProject(confUpdate);
                            break;
                        default:
                            break;
                    }
                }

                confUpdateMsg = redisTemplate.opsForList().leftPop(queueKey);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {

                }
            }
            while (confUpdateMsg != null);
        }
    }

    @Override
    public String dropPropOfProject(ConfUpdate confUpdate) {
        String result = "";

        try {
            String logType = "event";
            if (confUpdate.getType().equalsIgnoreCase(PropertyType.用户.name())) {
                logType = "user";
            }
            String table = "log_" + logType + "_" + confUpdate.getProjectName();
            String checkTableIsEmptySql = "select 1 from `" + table + "` limit 1";
            List<Map<String, Object>> mapResult = clickHouseJdbcTemplate.getJdbcTemplate().queryForList(checkTableIsEmptySql);
            if (mapResult.isEmpty()) {
                StringBuilder sbsql = new StringBuilder();
                for (ConfProperty confProperty : confUpdate.getConfPropertyList()) {
                    sbsql.append(buildDropPropSql(confUpdate, confProperty));
                    sbsql.append("\r\n");
                }
                if (sbsql.length() > 0) {
                    clickHouseJdbcTemplate.getJdbcTemplate().execute(sbsql.toString());
                }
            } else {
                result = "属性所在表" + table + "有数据,禁止删除属性";
            }
        } catch (Exception ex) {
            result = ex.getMessage();
            this.logger.error("dropPropOfProject error ", ex);
        }
        return result;
    }

    @Override
    public String addPropOfProject(ConfUpdate confUpdate) {
        String result = "";

        try {
            StringBuilder sbsql = new StringBuilder();

            for (ConfProperty confProperty : confUpdate.getConfPropertyList()) {
                sbsql.append(buildAddPropSql(confUpdate.getProjectName(), confUpdate.getType(), confProperty));
                sbsql.append("\r\n");
            }
            if (sbsql.length() > 0) {
                clickHouseJdbcTemplate.getJdbcTemplate().execute(sbsql.toString());
            }
        } catch (Exception ex) {
            result = ex.getMessage();
            this.logger.error("addPropOfProject error ", ex);
        }
        return result;
    }

    @Override
    public String dropTableOfProject(String projectName) {
        String result = "";

        try {
            String rawSql = "";
            rawSql = buildDropTableSql(projectName);
            clickHouseJdbcTemplate.getJdbcTemplate().execute(rawSql);
        } catch (Exception ex) {
            if (ex.getMessage().contains("Code: 705.")) {
                result = "项目相关表存在数据,禁止删除,详情查看日志";
            } else {
                result = ex.getMessage();
            }
            logger.error("dropTableOfProject error ", ex);
        }
        return result;
    }

    @Override
    public String createTableOfProject(String projectName) {
        String result = "";

        try {
            String rawSql = "";
            rawSql = buildCreateTableSql(projectName);
            clickHouseJdbcTemplate.getJdbcTemplate().execute(rawSql);
        } catch (Exception ex) {
            result = ex.getMessage();
            logger.error("createTableOfProject error ", ex);
        }
        return result;
    }

    private String buildFieldDataType(String fieldDataType) {
        String _fieldDataType = "";
        if (AttrDataType.STRING.getValue().equalsIgnoreCase(fieldDataType)) {
            _fieldDataType = "Nullable(String)";
        } else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(fieldDataType)) {
            _fieldDataType = "Nullable(DateTime64(3))";
        } else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(fieldDataType)) {
            _fieldDataType = "Nullable(Float32)";
        } else if (AttrDataType.BOOL.getValue().equalsIgnoreCase(fieldDataType)) {
            _fieldDataType = "Nullable(Bool)";
        } else if (AttrDataType.LIST.getValue().equalsIgnoreCase(fieldDataType)) {
            _fieldDataType = "Array(String)";
        } else {
            _fieldDataType = fieldDataType;
        }
        return _fieldDataType;
    }

    private String buildComment(String comment) {
        String _comment = "";
        if (comment != null) {
            _comment = comment.replaceAll("'", "");
        }
        return _comment;
    }

    private String buildAddPropSql(String projectName, String type, ConfProperty confProperty) {
        String rawSql = "";

        String logType = "event";
        if (type.equalsIgnoreCase(PropertyType.用户.name())) {
            logType = "user";
        }
        if (clklogManageSetting.isClusterClickhouse()) {
            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "cluster" + File.separator + "add_" + logType + "_prop.sql");

            rawSql = StringUtils.replace(rawSql, "${project_name}", projectName);
            rawSql = StringUtils.replace(rawSql, "${cluster_name}", clklogManageSetting.getClusterName());
            rawSql = StringUtils.replace(rawSql, "${column_name}", confProperty.getName());
            rawSql = StringUtils.replace(rawSql, "${data_type}", buildFieldDataType(confProperty.getDataType()));
            rawSql = StringUtils.replace(rawSql, "${comment}", buildComment(confProperty.getDisplayName()));
        } else {
            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "standalone" + File.separator + "add_" + logType + "_prop.sql");
            rawSql = StringUtils.replace(rawSql, "${project_name}", projectName);
            rawSql = StringUtils.replace(rawSql, "${column_name}", confProperty.getName());
            rawSql = StringUtils.replace(rawSql, "${data_type}", buildFieldDataType(confProperty.getDataType()));
            rawSql = StringUtils.replace(rawSql, "${comment}", buildComment(confProperty.getDisplayName()));
        }
        return rawSql;
    }

    private String buildDropPropSql(ConfUpdate confUpdate, ConfProperty confProperty) {
        String rawSql = "";

        String logType = "event";
        if (confUpdate.getType().equalsIgnoreCase(PropertyType.用户.name())) {
            logType = "user";
        }
        if (clklogManageSetting.isClusterClickhouse()) {
            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "cluster" + File.separator + "drop_" + logType + "_prop.sql");

            rawSql = StringUtils.replace(rawSql, "${project_name}", confUpdate.getProjectName());
            rawSql = StringUtils.replace(rawSql, "${cluster_name}", clklogManageSetting.getClusterName());
            rawSql = StringUtils.replace(rawSql, "${column_name}", confProperty.getName());

        } else {
            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "standalone" + File.separator + "drop_" + logType + "_prop.sql");
            rawSql = StringUtils.replace(rawSql, "${project_name}", confUpdate.getProjectName());
            rawSql = StringUtils.replace(rawSql, "${column_name}", confProperty.getName());
        }
        return rawSql;
    }

    private String buildDropTableSql(String projectName) {
        String rawSql;
        if (clklogManageSetting.isClusterClickhouse()) {
            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "cluster" + File.separator + "drop_table.sql");

            rawSql = StringUtils.replace(rawSql, "${project_name}", projectName);
            rawSql = StringUtils.replace(rawSql, "${cluster_name}", clklogManageSetting.getClusterName());
        } else {

            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "standalone" + File.separator + "drop_table.sql");
            rawSql = StringUtils.replace(rawSql, "${project_name}", projectName);
        }
        return rawSql;
    }

    private String buildCreateTableSql(String projectName) {
        String rawSql;
        if (clklogManageSetting.isClusterClickhouse()) {
            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "cluster" + File.separator + "create_table.sql");

            rawSql = StringUtils.replace(rawSql, "${clklog_log_db}", clklogManageSetting.getLogDb());
            rawSql = StringUtils.replace(rawSql, "${project_name}", projectName);
            rawSql = StringUtils.replace(rawSql, "${cluster_name}", clklogManageSetting.getClusterName());

        } else {

            rawSql = IOUtil.readFile(System.getProperty("user.dir") + File.separator + "sql" + File.separator
                    + "standalone" + File.separator + "create_table.sql");
            rawSql = StringUtils.replace(rawSql, "${project_name}", projectName);
        }
        return rawSql;
    }
}

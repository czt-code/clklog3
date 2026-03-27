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

package com.zcunsoft.clklog.api.services.utils;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.zcunsoft.clklog.sql.enums.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.zcunsoft.clklog.api.models.eventanalysis.BuildBaseFilterSql;
import com.zcunsoft.clklog.api.models.eventanalysis.BuildFilterSql;
import com.zcunsoft.clklog.api.models.eventanalysis.Measure;
import com.zcunsoft.clklog.api.utils.Formatters;
import com.zcunsoft.clklog.sql.models.BaseFilter;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.models.Filter;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Deprecated
public class FilterSqlBuilder {

    private final Filter filter;

    private FilterSqlBuilder(Filter filter) {
        this.filter = filter;
    }

    public static FilterSqlBuilder from(Filter filter) {
        return new FilterSqlBuilder(filter);
    }

    public BuildFilterSql build() {
        String filterSql = "";
        List<String> filterSqlList = new ArrayList<>();
        List<String> fieldTypeList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(filter.getFilters())) {
            for (BaseFilter baseFilter : filter.getFilters()) {
                BuildBaseFilterSql buildBaseFilterSql = buildBaseFilter(baseFilter);
                fieldTypeList.addAll(buildBaseFilterSql.getFieldType());
                filterSqlList.add(buildBaseFilterSql.getSql());
            }
        }

        if (!filterSqlList.isEmpty()) {
            if (StringUtils.isNotBlank(filter.getRelation())) {
                filterSql = String.join(" " + filter.getRelation() + " ", filterSqlList);
            } else {
                filterSql = filterSqlList.get(0);
            }
        }
        BuildFilterSql buildFilterSql = new BuildFilterSql();
        buildFilterSql.setSql(filterSql);
        buildFilterSql.setFieldType(fieldTypeList);
        return buildFilterSql;
    }

    private BuildBaseFilterSql buildBaseFilter(BaseFilter filter) {
        String conditionSql = "";
        List<String> conditionSqlList = new ArrayList<>();
        List<Condition> conditionList = filter.getConditions();
        List<String> fieldTypeList = new ArrayList<>();
        for (Condition condition : conditionList) {
            fieldTypeList.add(condition.getFieldType());
            conditionSqlList.add(buildCondition(condition));
        }

        if (!conditionSqlList.isEmpty()) {
            if (StringUtils.isNotBlank(filter.getRelation())) {
                conditionSql = String.join(" " + filter.getRelation() + " ", conditionSqlList);
            } else {
                conditionSql = conditionSqlList.get(0);
            }
        }
        BuildBaseFilterSql buildBaseFilterSql = new BuildBaseFilterSql();
        buildBaseFilterSql.setSql(conditionSql);
        buildBaseFilterSql.setFieldType(fieldTypeList);
        return buildBaseFilterSql;
    }

    private String buildCondition(Condition condition) {
        String conditionSql = "";

        if (StringUtils.isNotBlank(condition.getField())) {
            String dataType = condition.getDataType();
            if (AttrDataType.STRING.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildStringAttrCondition(condition);
            } else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildDateTimeAttrCondition(condition);
            } else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildNumberAttrCondition(condition);
            } else if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildBoolAttrCondition(condition);
            } else if (AttrDataType.LIST.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildListAttrCondition(condition);
            }
        }
        return conditionSql;
    }

    private String buildStringAttrCondition(Condition condition) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
				? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
				: condition.getProperty().getAlias();

        if (StringAttrFuncType.equal.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " in " + buildInFuncValues(condition.getParams()) ;
        } else if (StringAttrFuncType.notEqual.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " not in " + buildInFuncValues(condition.getParams()) ;
        } else if (StringAttrFuncType.contains.getValue().equalsIgnoreCase(func)) {
            conditionSql = " match(" + fieldSql + "," + buildLikeFuncValues(condition.getParams()) + ")";
        } else if (StringAttrFuncType.noContains.getValue().equalsIgnoreCase(func)) {
            conditionSql = " not match(" + fieldSql + "," + buildLikeFuncValues(condition.getParams()) + ")";
        } else if (StringAttrFuncType.isEmpty.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " = ''";
        } else if (StringAttrFuncType.isNotEmpty.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " <> ''";
        } else if (StringAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ?  buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";
        } else if (StringAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = ''";
        } else if (StringAttrFuncType.match.getValue().equalsIgnoreCase(func)) {
            conditionSql = " match(" + fieldSql + ",'" + condition.getParams().get(0) + "')";
        } else if (StringAttrFuncType.notMatch.getValue().equalsIgnoreCase(func)) {
            conditionSql = " not match(" + fieldSql + ",'" + condition.getParams().get(0) + "')";
        }
        return conditionSql;
    }

    private String buildInFuncValues(List<String> valueList) {
        return "('" + String.join("','", valueList) + "')";
    }

    private String buildLikeFuncValues(List<String> valueList) {
        return "'(" + String.join("|", valueList) + ")'";
    }

    private String buildListLikeFuncValues(List<String> valueList) {
        return "['" + String.join("','", valueList) + "']";
    }

    private String buildDateTimeAttrCondition(Condition condition) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
				? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
				: condition.getProperty().getAlias();
        if (DateTimeAttrFuncType.absolute_between.getValue().equalsIgnoreCase(func)) {
            if (condition.getParams() != null) {
                Timestamp start = null;
                Timestamp end = null;
                if (condition.getParams().size() >= 1) {
                    start = toTimestamp(condition.getParams().get(0));
                    if (condition.getParams().size() >= 2) {
                        end = toTimestamp(condition.getParams().get(1));
                    }
                }
                conditionSql = buildDateTimeCompareSql(fieldSql, start, end);
            }
        } else if (DateTimeAttrFuncType.extract_between.getValue().equalsIgnoreCase(func)) {
            if (condition.getParams() != null) {
                int startHour = -1;
                int endHour = -1;
                if (condition.getParams().size() >= 1) {
                    startHour = toInt(condition.getParams().get(0));
                    if (condition.getParams().size() >= 2) {
                        endHour = toInt(condition.getParams().get(1));
                    }
                }
                conditionSql = buildDateTimeInHourCompareSql(fieldSql, startHour, endHour);
            }
        } else if (DateTimeAttrFuncType.relative_within.getValue().equalsIgnoreCase(func)) {
            if (condition.getParams() != null) {
                Timestamp start = null;
                long now = System.currentTimeMillis();
                Timestamp end = new Timestamp(now);
                if (condition.getParams().size() == 2) {
                    int before = toInt(condition.getParams().get(0));
                    if (before != -1) {
                        int interval = 0;
                        if (TimeType.second.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
                            interval = 1;
                        } else if (TimeType.minute.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
                            interval = 60;
                        } else if (TimeType.hour.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
                            interval = 3600;
                        } else if (TimeType.day.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
                            interval = 86400;
                        }
                        start = new Timestamp(now - before * interval * 1000L);
                    }
                }
                conditionSql = buildDateTimeCompareSql(fieldSql, start, end);
            }

        } else if (DateTimeAttrFuncType.relative_between.getValue().equalsIgnoreCase(func)) {
            if (condition.getParams() != null) {
                Timestamp start = null;
                Timestamp end = null;
                long now = System.currentTimeMillis();
                if (condition.getParams().size() >= 1) {
                    int iStart = toInt(condition.getParams().get(0));
                    if (iStart != -1) {
                        start = new Timestamp(now - iStart * 86400000L);
                    }
                    if (condition.getParams().size() >= 2) {
                        int iEnd = toInt(condition.getParams().get(1));
                        if (iEnd != -1) {
                            end = new Timestamp(now - iEnd * 86400000L);
                        }
                    }
                }
                conditionSql = buildDateTimeCompareSql(fieldSql, start, end);
            }

        } else if (DateTimeAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";;
        } else if (DateTimeAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = ''";
        }
        return conditionSql;
    }

    private String buildDateTimeCompareSql(String fieldSql, Timestamp start, Timestamp end) {
        String conditionSql = "";
        List<String> timeCompareList = new ArrayList<>();
        if (start != null) {
            timeCompareList.add("toDateTime(" + fieldSql + ") >= '" + Formatters.toDateTimeString(start) + "'");
        }
        if (end != null) {
            timeCompareList.add("toDateTime(" + fieldSql + ") <= '" + Formatters.toDateTimeString(end) + "'");
        }
        if (!timeCompareList.isEmpty()) {
            conditionSql = fieldSql + " !='' and " + String.join(" and ", timeCompareList);
        }
        return conditionSql;
    }

    private String buildDateTimeInHourCompareSql(String fieldSql, int start, int end) {
        String conditionSql = "";
        List<String> timeCompareList = new ArrayList<>();
        if (start != -1) {
            timeCompareList.add("toHour(toDateTime(" + fieldSql + ")) >= '" + start + "'");
        }
        if (end != -1) {
            timeCompareList.add("toHour(toDateTime(" + fieldSql + ")) <= '" + end + "'");
        }
        if (!timeCompareList.isEmpty()) {
            conditionSql = fieldSql + " !='' and " + String.join(" and ", timeCompareList);
        }
        return conditionSql;
    }

    private String buildNumberAttrCondition(Condition condition) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
				? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
				: condition.getProperty().getAlias();
        if (NumberAttrFuncType.equal.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " in " + buildInFuncValues(condition.getParams()) ;
        } else if (NumberAttrFuncType.notEqual.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " not in " + buildInFuncValues(condition.getParams()) ;
        } else if (NumberAttrFuncType.greater.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " > '" + condition.getParams().get(0) + "'";
        } else if (NumberAttrFuncType.less.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " < '" + condition.getParams().get(0) + "'";
        } else if (NumberAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " > 0";;
        } else if (NumberAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = 0";
        } else if (NumberAttrFuncType.between.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " >= '" + condition.getParams().get(0) + "' and " + fieldSql + " <= '"
                    + condition.getParams().get(1) + "'";
        }
        return conditionSql;
    }

    private String buildBoolAttrCondition(Condition condition) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
				? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
				: condition.getProperty().getAlias();
        if (BoolAttrFuncType.isFalse.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " = 'false'";
        } else if (BoolAttrFuncType.isTrue.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " = 'true'";
        } else if (BoolAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";;
        } else if (BoolAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = ''";
        }
        return conditionSql;
    }

    private String buildListAttrCondition(Condition condition) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
                ? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
                : condition.getProperty().getAlias();

        if (ListAttrFuncType.contains.getValue().equalsIgnoreCase(func)) {
            conditionSql = " hasAll(" + fieldSql + "," + buildListLikeFuncValues(condition.getParams()) + ")";
        } else if (ListAttrFuncType.noContains.getValue().equalsIgnoreCase(func)) {
            conditionSql = " not hasAll(" + fieldSql + "," + buildListLikeFuncValues(condition.getParams()) + ")";
        } else if (ListAttrFuncType.isEmpty.getValue().equalsIgnoreCase(func)) {
            conditionSql = " empty(" + fieldSql + ")";
        } else if (ListAttrFuncType.isNotEmpty.getValue().equalsIgnoreCase(func)) {
            conditionSql = " notEmpty(" + fieldSql + ")";
        } else if (ListAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";
        } else if (ListAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = ''";
        }
        return conditionSql;
    }

    public static String buildColumn(Measure measure, int index) {
        return buildColumn(measure, measure.getAggregator(), index);
    }

    public static String buildColumn(ByField byField, int index) {
        return "field_" + byField.getField().replaceAll("\\$", "") + "_" + index;
    }

    public static String buildColumn(Measure measure, String aggregator, int index) {
        if (StringUtils.isNotBlank(measure.getField())) {
            return measure.getEventName() + "_" + measure.getField().replaceAll("\\$", "") + "_" + aggregator + "_"
                    + index;
        } else {
            return measure.getEventName() + "_" + aggregator + "_" + index;
        }
    }


    public static String buildField(String field, String dataType, String fieldType) {
        if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e.event_prop.`" + field + "` as String)";
            } else {
                return "cast(u.user_prop.`" + field + "` as String)";
            }
        } else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e.event_prop.`" + field + "` as Float32)";
            } else {
                return "cast(u.user_prop.`" + field + "` as Float32)";
            }
        } else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e.event_prop.`" + field + "` as String)";
            } else {
                return "cast(u.user_prop.`" + field + "` as String)";
            }
        } else if (AttrDataType.LIST.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "e.event_prop.`" + field + "`";
            } else {
                return "u.user_prop.`" + field + "`";
            }
        } else {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e.event_prop.`" + field + "` as String)";
            } else {
                return "cast(u.user_prop.`" + field + "` as String)";
            }
        }
    }

    private String buildHasField(String field, String fieldType) {
        if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
            return "isNotNull(event_prop.`" + field + "`)";
        } else {
            return "isNotNull(user_prop.`" + field + "`)";
        }
    }

    private String buildHasNotField(String field, String fieldType) {
        if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
            return "isNull(event_prop.`" + field + "`)";
        } else {
            return "isNull(user_prop.`" + field + "`)";
        }
    }

    private Timestamp toTimestamp(String time) {
        Timestamp ts = null;
        try {
            ts = Timestamp.valueOf(time);
        } catch (Exception ex) {
            log.error("toTimestamp error {}", time, ex);
        }
        return ts;
    }

    private int toInt(String timeHour) {
        int iTimeHour = -1;
        try {
            iTimeHour = Integer.parseInt(timeHour);
        } catch (Exception ex) {
            log.error("toInt error {}", timeHour, ex);
        }
        return iTimeHour;
    }

}

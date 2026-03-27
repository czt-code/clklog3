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

import com.zcunsoft.clklog.api.models.eventanalysis.*;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.utils.Formatters;
import com.zcunsoft.clklog.sql.enums.*;
import com.zcunsoft.clklog.sql.models.BaseFilter;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.models.Filter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import static com.zcunsoft.clklog.api.utils.StringUtils.trimSpecificCharacter;

@Slf4j
public class CustomAnalysisSqlBuilder {

    private final CustomAnalysis customAnalysis;

    private final String storageType;

    private final String eventJsonStorage = "json";

    private CustomAnalysisSqlBuilder(CustomAnalysis customAnalysis, String storageType) {
        this.customAnalysis = customAnalysis;
        this.storageType = storageType;
    }

    public static CustomAnalysisSqlBuilder from(CustomAnalysis customAnalysis, String type) {
        return new CustomAnalysisSqlBuilder(customAnalysis, type);
    }

    public BuildFilterSql buildFilter(Filter filter) {
        String filterSql = "";
        List<String> filterSqlList = new ArrayList<>();
        List<String> fieldTypeList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(filter.getFilters())) {
            for (BaseFilter baseFilter : filter.getFilters()) {
                BuildBaseFilterSql buildBaseFilterSql = buildBaseFilter(baseFilter, storageType);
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

    private BuildBaseFilterSql buildBaseFilter(BaseFilter filter, String type) {
        String conditionSql = "";
        List<String> conditionSqlList = new ArrayList<>();
        List<Condition> conditionList = filter.getConditions();
        List<String> fieldTypeList = new ArrayList<>();
        for (Condition condition : conditionList) {
            fieldTypeList.add(condition.getFieldType());
            conditionSqlList.add(buildCondition(condition, type));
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

    private String buildCondition(Condition condition, String type) {
        String conditionSql = "";

        if (StringUtils.isNotBlank(condition.getField())) {
            String dataType = condition.getDataType();
            if (AttrDataType.STRING.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildStringAttrCondition(condition, type);
            } else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildDateTimeAttrCondition(condition, type);
            } else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildNumberAttrCondition(condition, type);
            } else if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildBoolAttrCondition(condition, type);
            } else if (AttrDataType.LIST.getValue().equalsIgnoreCase(dataType)) {
                conditionSql = buildListAttrCondition(condition);
            }
        }
        return conditionSql;
    }

    private String buildStringAttrCondition(Condition condition, String type) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
                ? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
                : condition.getProperty().getAlias();

        if (StringAttrFuncType.equal.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " in " + buildInFuncValues(condition.getParams());
        } else if (StringAttrFuncType.notEqual.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " not in " + buildInFuncValues(condition.getParams());
        } else if (StringAttrFuncType.contains.getValue().equalsIgnoreCase(func)) {
            conditionSql = " match(" + fieldSql + "," + buildLikeFuncValues(condition.getParams()) + ")";
        } else if (StringAttrFuncType.noContains.getValue().equalsIgnoreCase(func)) {
            conditionSql = " not match(" + fieldSql + "," + buildLikeFuncValues(condition.getParams()) + ")";
        } else if (StringAttrFuncType.isEmpty.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " = ''";
        } else if (StringAttrFuncType.isNotEmpty.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " <> ''";
        } else if (StringAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";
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

    private String buildDateTimeAttrCondition(Condition condition, String type) {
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
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";
            ;
        } else if (DateTimeAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = ''";
        }
        return conditionSql;
    }

    private String buildDateTimeCompareSql(String fieldSql, Timestamp start, Timestamp end) {
        String conditionSql = "";
        List<String> timeCompareList = new ArrayList<>();
        if (start != null) {
            timeCompareList.add("toDateTime64OrZero(" + fieldSql + ",3) >= '" + Formatters.toDateTimeString(start) + "'");
        }
        if (end != null) {
            timeCompareList.add("toDateTime64OrZero(" + fieldSql + ",3) <= '" + Formatters.toDateTimeString(end) + "'");
        }
        if (!timeCompareList.isEmpty()) {
            conditionSql = fieldSql + " is not null and " + String.join(" and ", timeCompareList);
        }
        return conditionSql;
    }

    private String buildDateTimeInHourCompareSql(String fieldSql, int start, int end) {
        String conditionSql = "";
        List<String> timeCompareList = new ArrayList<>();
        if (start != -1) {
            timeCompareList.add("toHour(toDateTime64OrZero(" + fieldSql + ",3)) >= '" + start + "'");
        }
        if (end != -1) {
            timeCompareList.add("toHour(toDateTime64OrZero(" + fieldSql + ",3)) <= '" + end + "'");
        }
        if (!timeCompareList.isEmpty()) {
            conditionSql = fieldSql + " is not null and " + String.join(" and ", timeCompareList);
        }
        return conditionSql;
    }

    private String buildNumberAttrCondition(Condition condition, String type) {
        String conditionSql = "";
        String func = condition.getFunction();
        boolean doExtract = StringUtils.isEmpty(condition.getProperty().getAlias());
        String fieldSql = doExtract
                ? buildField(condition.getField(), condition.getDataType(), condition.getFieldType())
                : condition.getProperty().getAlias();
        if (NumberAttrFuncType.equal.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " in " + buildInFuncValues(condition.getParams());
        } else if (NumberAttrFuncType.notEqual.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " not in " + buildInFuncValues(condition.getParams());
        } else if (NumberAttrFuncType.greater.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " > '" + condition.getParams().get(0) + "'";
        } else if (NumberAttrFuncType.less.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " < '" + condition.getParams().get(0) + "'";
        } else if (NumberAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " > 0";
            ;
        } else if (NumberAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
            conditionSql = doExtract ? buildHasNotField(condition.getField(), condition.getFieldType()) : fieldSql + " = 0";
        } else if (NumberAttrFuncType.between.getValue().equalsIgnoreCase(func)) {
            conditionSql = fieldSql + " >= '" + condition.getParams().get(0) + "' and " + fieldSql + " <= '"
                    + condition.getParams().get(1) + "'";
        }
        return conditionSql;
    }

    private String buildBoolAttrCondition(Condition condition, String type) {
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
            conditionSql = doExtract ? buildHasField(condition.getField(), condition.getFieldType()) : fieldSql + " <> ''";
            ;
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

    public String buildColumn(Measure measure, int index) {
        return buildColumn(measure, measure.getAggregator(), index);
    }

    public String buildColumn(ByField byField, int index) {
        return "`field_" + buildField(byField.getField()) + "_" + index + "`";
    }

    public String buildColumn(Measure measure, String aggregator, int index) {
        if (StringUtils.isNotBlank(measure.getField())) {
            return "`" + measure.getEventName() + "_" + buildField(measure.getField()) + "_" + aggregator + "_"
                    + index + "`";
        } else {
            return "`" + measure.getEventName() + "_" + aggregator + "_" + index + "`";
        }
    }


    public String buildField(String field, String dataType, String fieldType) {
        String _field = buildField(field, fieldType);
        if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e." + _field + " as Nullable(String))";
            } else {
                return "cast(u." + _field + " as Nullable(String))";
            }
        } else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e." + _field + " as Nullable(Float32))";
            } else {
                return "cast(u." + _field + " as Nullable(Float32))";
            }
        } else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e." + _field + " as Nullable(String))";
            } else {
                return "cast(u." + _field + " as Nullable(String))";
            }
        } else if (AttrDataType.LIST.getValue().equalsIgnoreCase(dataType)) {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "e." + _field;
            } else {
                return "u." + _field;
            }
        } else {
            if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
                return "cast(e." + _field + " as Nullable(String))";
            } else {
                return "cast(u." + _field + " as Nullable(String))";
            }
        }
    }

    private String buildHasField(String field, String fieldType) {
        String _field = buildField(field, fieldType);
        if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
            return "isNotNull(" + _field + ")";
        } else {
            return "isNotNull(" + _field + ")";
        }
    }

    private String buildHasNotField(String field, String fieldType) {
        String _field = buildField(field, fieldType);
        if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
            return "isNull(" + _field + ")";
        } else {
            return "isNull(" + _field + ")";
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

    private String buildField(String field, String fieldType) {
        String fieldPrefix = "";
        String _field = field;

        if (eventJsonStorage.equalsIgnoreCase(storageType)) {
            if (fieldType.equalsIgnoreCase("user_property")) {
                fieldPrefix = "user_prop.";
            } else if (fieldType.equalsIgnoreCase("event_property")) {
                fieldPrefix = "event_prop.";
            }

        } else {
            _field = buildField(field);
        }
        return fieldPrefix + "`" + _field + "`";
    }

    private String buildField(String field) {
        return field;
    }

    public CustomAnalysisSql buildCustomAnalysisSql() {
        String sql = "";
        String rollupSql = "";

        List<String> measureSqlList = new ArrayList<>();
        List<String> measureColumnSqlList = new ArrayList<>();
        List<String> measureColumnList = new ArrayList<>();
        List<String> fieldTypeList = new ArrayList<>();
        for (int i = 0; i < customAnalysis.getMeasures().size(); i++) {
            Measure measure = customAnalysis.getMeasures().get(i);
            String measureSql = "";
            String columnSql = "";
            BuildFilterSql buildFilterSql = buildFilter(measure.getFilter());

            fieldTypeList.addAll(buildFilterSql.getFieldType());
            String filtersql = "event_name = '" + measure.getEventName() + "'";
            if (StringUtils.isNotBlank(buildFilterSql.getSql())) {
                filtersql += " and (" + buildFilterSql.getSql() + ")";
            }
            String aggregator = measure.getAggregator();
            String column = buildColumn(measure, i);
            if (StringUtils.isNotBlank(measure.getField())) {
                String field = buildField(measure.getField(), "", measure.getFieldType());
                if (NaNPropAggregatorType.uniqCount.getValue().equalsIgnoreCase(aggregator)) {
                    if (StringUtils.isNotBlank(filtersql)) {
                        measureSql += " if(" + filtersql + "," + field + ",NULL) as " + column;
                    } else {
                        measureSql += field + " as " + column;
                    }
                    columnSql = "countDistinct(" + column + ") as " + column;
                } else if (NumberPropAggregatorType.AVG.getValue().equalsIgnoreCase(aggregator)) {
                    if (StringUtils.isNotBlank(filtersql)) {
                        measureSql += " if(" + filtersql + "," + field + ",NULL) as " + column;
                    } else {
                        measureSql += field + " as " + column;
                    }
                    columnSql = "avg(toFloat32(" + column + ")) as " + column;
                } else if (NumberPropAggregatorType.MAX.getValue().equalsIgnoreCase(aggregator)) {
                    if (StringUtils.isNotBlank(filtersql)) {
                        measureSql += " if(" + filtersql + "," + field + ",NULL) as " + column;
                    } else {
                        measureSql += field + " as " + column;
                    }
                    columnSql = "max(toFloat32(" + column + ")) as " + column;
                } else if (NumberPropAggregatorType.MIN.getValue().equalsIgnoreCase(aggregator)) {
                    if (StringUtils.isNotBlank(filtersql)) {
                        measureSql += " if(" + filtersql + "," + field + ",NULL) as " + column;
                    } else {
                        measureSql += field + " as " + column;
                    }
                    columnSql = "min(toFloat32(" + column + ")) as " + column;
                } else if (NumberPropAggregatorType.SUM.getValue().equalsIgnoreCase(aggregator)) {
                    if (StringUtils.isNotBlank(filtersql)) {
                        measureSql += " if(" + filtersql + "," + field + ",NULL) as " + column;
                    } else {
                        measureSql += field + " as " + column;
                    }
                    columnSql = "sum(toFloat32(" + column + ")) as " + column;
                }
            } else {
                if (EventAggregatorType.general.getValue().equalsIgnoreCase(aggregator)) {
                    measureSql = " if(" + filtersql + ",event_name,NULL) as " + column;
                    columnSql = "count(" + column + ") as " + column;
                } else if (EventAggregatorType.unique.getValue().equalsIgnoreCase(aggregator)) {
                    measureSql = " if(" + filtersql + ",e.user_id,NULL) as " + column;
                    columnSql = "countDistinct(" + column + ") as " + column;
                } else if (EventAggregatorType.average.getValue().equalsIgnoreCase(aggregator)) {
                    String total = buildColumn(measure, EventAggregatorType.general.getValue(), i);
                    String totalUser = buildColumn(measure, EventAggregatorType.unique.getValue(), i);
                    measureSql += " if(" + filtersql + ",event_name,NULL) as " + total;
                    measureSql += ", if(" + filtersql + ",e.user_id,NULL) as " + totalUser;
                    columnSql = "count(" + total + ")/countDistinct(" + totalUser + ") as " + column;
                }
            }
            measureSqlList.add(measureSql);
            measureColumnSqlList.add(columnSql);
            measureColumnList.add(trimSpecificCharacter(column, new char[]{'`'}));
        }
        // group by time
        List<String> series = new ArrayList<>();

        String groupByTime = "";
        String columnGroupByTime = "";
        if (DimensionType.hour.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
            groupByTime = "stat_date,stat_hour";
            columnGroupByTime = "toString(stat_date) as stat_date,stat_hour";
            series.add("stat_date");
            series.add("stat_hour");
        } else if (DimensionType.day.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
            groupByTime = "stat_date";
            columnGroupByTime = "toString(stat_date) as stat_date";
            series.add("stat_date");
        } else if (DimensionType.week.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
            groupByTime = "stat_week";
            columnGroupByTime = "stat_week";
            series.add("stat_week");
        } else if (DimensionType.month.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
            groupByTime = "stat_month";
            columnGroupByTime = "stat_month";
            series.add("stat_month");
        }

        String selectSql = "";
        String rollupSelectSql = "";
        if (columnGroupByTime.isEmpty() && !measureColumnSqlList.isEmpty()) {
            selectSql = String.join(",", measureColumnSqlList);
            rollupSelectSql = String.join(",", measureColumnSqlList);
        } else if (!columnGroupByTime.isEmpty() && measureColumnSqlList.isEmpty()) {
            selectSql = columnGroupByTime;
        } else if (!columnGroupByTime.isEmpty()) {
            selectSql = columnGroupByTime + "," + String.join(",", measureColumnSqlList);
            rollupSelectSql = String.join(",", measureColumnSqlList);
        }

        // 处理维度
        List<String> groupBySqlList = new ArrayList<>();
        List<String> groupByColumnList = new ArrayList<>();
        for (int j = 0; j < customAnalysis.getByFields().size(); j++) {
            ByField byField = customAnalysis.getByFields().get(j);
            if (!fieldTypeList.contains(byField.getFieldType())) {
                fieldTypeList.add(byField.getFieldType());
            }
            if (StringUtils.isNotBlank(byField.getField())) {
                String field = buildField(byField.getField(), "", byField.getFieldType());
                String column = buildColumn(byField, j);
                groupBySqlList.add(field + " as " + column);
                groupByColumnList.add(trimSpecificCharacter(column, new char[]{'`'}));
            }
        }
        if (!groupByColumnList.isEmpty()) {
            selectSql += "," + String.join(",", groupByColumnList);
            rollupSelectSql += "," + String.join(",", groupByColumnList);
        }

        sql = "select " + selectSql + " from ( select " + groupByTime + "," + String.join(",", measureSqlList);
        rollupSql = "select " + rollupSelectSql + " from ( select " + String.join(",", measureSqlList);
        if (!groupBySqlList.isEmpty()) {
            sql += "," + String.join(",", groupBySqlList);
            rollupSql += "," + String.join(",", groupBySqlList);
        }

        sql += "{table}";
        rollupSql += "{table}";

        // 时间筛选
        SimpleDateFormat yMdFORMAT = new SimpleDateFormat("yyyy-MM-dd");
        List<String> timeFilterList = new ArrayList<>();
        if (customAnalysis.getStartDate() != null) {
            timeFilterList.add("stat_date >= '" + yMdFORMAT.format(customAnalysis.getStartDate()) + "'");
        }
        if (customAnalysis.getEndDate() != null) {
            timeFilterList.add("stat_date <= '" + yMdFORMAT.format(customAnalysis.getEndDate()) + "'");
        }

        // 全局筛选
        BuildFilterSql buildFilterSql = buildFilter(customAnalysis.getFilter());
        String filtersql = buildFilterSql.getSql();
        fieldTypeList.addAll(buildFilterSql.getFieldType());
        String where = "";

        if (eventJsonStorage.equalsIgnoreCase(storageType)) {
            where += " and project_name ='" + customAnalysis.getProjectName() + "'";
        }

        // 拼接 where
        if (!timeFilterList.isEmpty()) {
            where += " and " + String.join(" and ", timeFilterList);
        }
        if (!filtersql.isEmpty()) {
            where += " and (" + filtersql + ")";
        }
        where = where.substring(4);
        if (where.isEmpty()) {
            sql += " ) t ";
            rollupSql += " ) t ";
        } else {
            sql += " where " + where + " ) t ";
            rollupSql += " where " + where + " ) t ";
        }

        // 拼接 group by
        String groupByWhere = "";
        String rollupGroupByWhere = "";
        if (groupByTime.isEmpty() && !groupByColumnList.isEmpty()) {
            groupByWhere = String.join(",", groupByColumnList);
            rollupGroupByWhere = groupByWhere;
        } else if (!groupByTime.isEmpty() && groupByColumnList.isEmpty()) {
            groupByWhere = groupByTime;
        } else if (!groupByTime.isEmpty()) {
            groupByWhere = groupByTime + "," + String.join(",", groupByColumnList);
            rollupGroupByWhere = String.join(",", groupByColumnList);
        }
        if (!groupByWhere.isEmpty()) {
            sql += " group by " + groupByWhere + " order by count(1) desc limit 10000";
        }
        if (!rollupGroupByWhere.isEmpty()) {
            rollupSql += " group by " + rollupGroupByWhere + " order by count(1) desc limit 10000";
        }
        String tableSql = " from " + getEventStorageTable(customAnalysis.getProjectName()) + " e ";
        if (fieldTypeList.contains(FieldType.User.getValue())) {
            tableSql += " join " + getUserStorageTable(customAnalysis.getProjectName()) + " u final on u.user_id = e.user_id ";
        }
        sql = sql.replace("{table}", tableSql);
        rollupSql = rollupSql.replace("{table}", tableSql);

        CustomAnalysisSql customAnalysisSql = new CustomAnalysisSql();
        customAnalysisSql.setSql(sql);
        customAnalysisSql.setRollupSql(rollupSql);
        customAnalysisSql.setSeries(series);
        customAnalysisSql.setMeasureColumn(measureColumnList);
        customAnalysisSql.setByFieldColumn(groupByColumnList);
        return customAnalysisSql;
    }

    private String getEventStorageTable(String projectName) {
        if (eventJsonStorage.equalsIgnoreCase(storageType)) {
            return "log_event";
        } else {
            return "`log_event_" + projectName + "`";
        }
    }

    private String getUserStorageTable(String projectName) {
        if (eventJsonStorage.equalsIgnoreCase(storageType)) {
            return "log_user";
        } else {
            return "`log_user_" + projectName + "`";
        }
    }
}

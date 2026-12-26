package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConditionNode {

    // Logical group properties
    private LogicalOperator logic;
    private List<ConditionNode> conditions;
    private ConditionNode condition;

    // Leaf predicate properties
    private String field;
    private String namespace;
    private String datasource;
    private String evaluationGroup;
    private List<String> keyFields;
    private ComparisonOperator operator;
    private Object value;
    private String valueField;
    private Boolean caseSensitive;

    public ConditionNode() {
    }

    public static ConditionNode all(List<ConditionNode> conditions) {
        ConditionNode node = new ConditionNode();
        node.setLogic(LogicalOperator.ALL);
        node.setConditions(conditions);
        return node;
    }

    public static ConditionNode any(List<ConditionNode> conditions) {
        ConditionNode node = new ConditionNode();
        node.setLogic(LogicalOperator.ANY);
        node.setConditions(conditions);
        return node;
    }

    public static ConditionNode not(ConditionNode condition) {
        ConditionNode node = new ConditionNode();
        node.setLogic(LogicalOperator.NOT);
        node.setCondition(condition);
        return node;
    }

    public static ConditionNode leaf(String field, ComparisonOperator operator, Object value) {
        ConditionNode node = new ConditionNode();
        node.setField(field);
        node.setOperator(operator);
        node.setValue(value);
        return node;
    }

    public static ConditionNode leafFieldCompare(String field, ComparisonOperator operator, String valueField) {
        ConditionNode node = new ConditionNode();
        node.setField(field);
        node.setOperator(operator);
        node.setValueField(valueField);
        return node;
    }

    @JsonIgnore
    public boolean isLogicalNode() {
        return logic != null;
    }

    @JsonIgnore
    public boolean isLeafNode() {
        return logic == null && (field != null || operator != null);
    }

    @JsonIgnore
    public boolean isCaseSensitiveOrDefault() {
        return caseSensitive == null || caseSensitive;
    }

    public LogicalOperator getLogic() {
        return logic;
    }

    public void setLogic(LogicalOperator logic) {
        this.logic = logic;
    }

    public List<ConditionNode> getConditions() {
        return conditions;
    }

    public void setConditions(List<ConditionNode> conditions) {
        this.conditions = conditions;
    }

    public ConditionNode getCondition() {
        return condition;
    }

    public void setCondition(ConditionNode condition) {
        this.condition = condition;
    }

    public String getField() {
        return field;
    }

    public void setField(Object field) {
        if (field instanceof String path) {
            this.field = path;
            return;
        }
        if (field instanceof Map<?, ?> metadata) {
            Object name = metadata.get("name");
            if (name instanceof String path) {
                this.field = path;
            }
            this.namespace = stringValue(metadata.get("namespace"));
            this.datasource = stringValue(metadata.get("datasource"));
            this.evaluationGroup = metadata.containsKey("evaluation_group")
                    ? stringValue(metadata.get("evaluation_group"))
                    : stringValue(metadata.get("evaluationGroup"));
            Object keys = metadata.containsKey("key_fields")
                    ? metadata.get("key_fields")
                    : metadata.get("keyFields");
            if (keys instanceof List<?> values) {
                this.keyFields = values.stream()
                        .filter(String.class::isInstance)
                        .map(String.class::cast)
                        .toList();
            }
        }
    }

    private static String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    public ComparisonOperator getOperator() {
        return operator;
    }

    public void setOperator(ComparisonOperator operator) {
        this.operator = operator;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public String getValueField() {
        return valueField;
    }

    public void setValueField(String valueField) {
        this.valueField = valueField;
    }

    public Boolean getCaseSensitive() {
        return caseSensitive;
    }

    public void setCaseSensitive(Boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getDatasource() {
        return datasource;
    }

    public void setDatasource(String datasource) {
        this.datasource = datasource;
    }

    public String getEvaluationGroup() {
        return evaluationGroup;
    }

    public void setEvaluationGroup(String evaluationGroup) {
        this.evaluationGroup = evaluationGroup;
    }

    public List<String> getKeyFields() {
        return keyFields;
    }

    public void setKeyFields(List<String> keyFields) {
        this.keyFields = keyFields;
    }
}

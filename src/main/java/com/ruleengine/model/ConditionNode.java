package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConditionNode {

    // Logical group properties
    private LogicalOperator logic;
    private List<ConditionNode> conditions;
    private ConditionNode condition;

    // Leaf predicate properties
    // @clause:YXZ:REQ-002 Accept structured field metadata while retaining legacy field strings.
    private Object field;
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
        return getFieldReference().name();
    }

    public void setField(Object field) {
        this.field = field;
    }

    @JsonIgnore
    public FieldReference getFieldReference() {
        return FieldReference.from(field);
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
}

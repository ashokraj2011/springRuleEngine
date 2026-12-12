package com.ruleengine.model;

// @clause:EVAL-GROUPS:REQ-001 — Defines ALL, ANY, and NONE quantifiers for evaluation-group ConditionNodes.
// @clause:EVAL-GROUPS:REQ-003 — Supplies the quantifier modes evaluated across row collections.
// @clause:EVAL-GROUPS:AC-003 — Enum values map directly to matchMode in the JSON rule grammar.
public enum GroupMatchMode {
    ALL,
    ANY,
    NONE
}

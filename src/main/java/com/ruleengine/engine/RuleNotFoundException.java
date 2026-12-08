package com.ruleengine.engine;

public class RuleNotFoundException extends RuntimeException {

    public RuleNotFoundException(String id) {
        super("Rule not found with id: " + id);
    }
}

package com.ruleengine.engine;

/** Indicates that a pre-filter cannot be applied to the supplied evaluation data. */
public class PreFilterException extends RuntimeException {

    /** Creates a pre-filter failure with a caller-readable reason. */
    public PreFilterException(String message) {
        super(message);
    }
}

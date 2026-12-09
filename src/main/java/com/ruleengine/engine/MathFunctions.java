package com.ruleengine.engine;

public final class MathFunctions {
    private MathFunctions() {
    }

    // @clause:ATFER-OPT:REQ-001 Implements cosine for radian input and returns a float.
    public static float cos(float angle) {
        return (float) Math.cos(angle);
    }
}

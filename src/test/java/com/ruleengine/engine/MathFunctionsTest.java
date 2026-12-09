package com.ruleengine.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MathFunctionsTest {

    // @ac:ATFER-OPT:AC-001 Verifies the float cosine result for radian inputs.
    @Test
    void cosReturnsFloatCosineForRadianAngles() {
        assertEquals(1.0f, MathFunctions.cos(0.0f), 1.0e-6f);
        assertEquals(0.5f, MathFunctions.cos((float) (Math.PI / 3.0)), 1.0e-6f);
        assertEquals(-1.0f, MathFunctions.cos((float) Math.PI), 1.0e-6f);
    }
}

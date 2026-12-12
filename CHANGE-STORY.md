<!-- singularity-flow:change-story {"summary":"1 file and 1 function changed, 6 tests; SFlow's run: 11 passed.","steps":["implementation@1"]} -->
# What this change does: after-fix-2, "average (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-12 14:59 UTC.

## 1. What we had to do

Create a central tedeancy method .It can take central tendacy type [ MEAN,MODE,MEDIAN] and list of values and send back the value .Thsi will be used to evaluate the rule.This should be a new class for statistical evaluatators

Requirements:

- `AFTER-FIX-2:REQ-001` A new statistical evaluator class exposes a method that accepts one of MEAN, MODE, or MEDIAN and a list of numeric values, and returns the selected result. *(S1, S2, S3)*
- `AFTER-FIX-2:REQ-002` For a non-empty numeric list, MEAN returns the arithmetic mean as a numeric result without forcing integer rounding. *(S1)*
- `AFTER-FIX-2:REQ-003` For a non-empty numeric list, MODE returns all values having the greatest frequency. *(S2)*
- `AFTER-FIX-2:REQ-004` For a non-empty numeric list, MEDIAN returns its middle value for an odd count and the average of its two middle values for an even count. *(S3)*
- `AFTER-FIX-2:REQ-005` For any supported type, an empty values list is rejected with an error. *(S4)*

Acceptance criteria:

- `AFTER-FIX-2:AC-001` The unit tests pass for each supported central-tendency type, including tied modes, an even-sized median, and empty-list rejection. [scope:SRI-302075ced360] *(S1, S2, S3, S4)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**New** `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` (serves `AFTER-FIX-2:REQ-001`, `AFTER-FIX-2:REQ-002`, `AFTER-FIX-2:REQ-003`, `AFTER-FIX-2:REQ-004`, `AFTER-FIX-2:REQ-005`)

- **New** `StatisticalEvaluator.evaluate`: not described yet. Also adds a small helper, `StatisticalEvaluator.mean`, used only here. Also adds a small helper, `StatisticalEvaluator.mode`, used only here. Also adds a small helper, `StatisticalEvaluator.median`, used only here.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` (covers `AFTER-FIX-2:AC-001`)

- New test "acceptsEachTypeAndReturnsListResults"
- New test "coversApprovedAcceptanceExamplesAndEmptyInput", covers `AFTER-FIX-2:AC-001`
- New test "meanMatchesDecimal128ReferenceForSeededInputs"
- New test "modeReturnsExactlyEveryMaximumFrequencyValueForSeededInputs"
- New test "medianMatchesSortedReferenceForSeededInputs"
- New test "everySupportedTypeRejectsEmptyListsForSeededCalls"

SFlow ran them on the delivered code (Build & review version 1): 11 passed.

### Property-based tests

Build & review version 1: 0/4 planned properties verified. Not proven: P2 (no test SFlow counts as a property test covers it ('meanMatchesDecimal128ReferenceForSeededInputs' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function); P3 (no test SFlow counts as a property test covers it ('modeReturnsExactlyEveryMaximumFrequencyValueForSeededInputs' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function); P4 (no test SFlow counts as a property test covers it ('medianMatchesSortedReferenceForSeededInputs' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function) and 1 more.

- Planned property `P2` (`AFTER-FIX-2:REQ-002`): not proven: no test SFlow counts as a property test covers it ('meanMatchesDecimal128ReferenceForSeededInputs' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java:62`) — The single result equals the exact sum divided by the count using DECIMAL128.
- Planned property `P3` (`AFTER-FIX-2:REQ-003`): not proven: no test SFlow counts as a property test covers it ('modeReturnsExactlyEveryMaximumFrequencyValueForSeededInputs' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java:78`) — The result contains every value with maximum numeric frequency and no other values.
- Planned property `P4` (`AFTER-FIX-2:REQ-004`): not proven: no test SFlow counts as a property test covers it ('medianMatchesSortedReferenceForSeededInputs' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java:113`) — The result is the middle value for odd counts and the DECIMAL128 average of the middle pair for even counts.
- Planned property `P5` (`AFTER-FIX-2:REQ-005`): not proven: no test SFlow counts as a property test covers it ('everySupportedTypeRejectsEmptyListsForSeededCalls' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java:133`) — Every supported type throws IllegalArgumentException for an empty list.

### Bugs caught during mutation testing

Build & review version 1: 8/8 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:21` — Remove AFTER-FIX-2:REQ-001 implementation ('if (values.isEmpty()) {') (caught by `StatisticalEvaluatorTest.everySupportedTypeRejectsEmptyListsForSeededCalls`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:24` — Remove AFTER-FIX-2:REQ-005 implementation ('throw new IllegalArgumentException("Values must not be em...') (caught by `StatisticalEvaluatorTest.everySupportedTypeRejectsEmptyListsForSeededCalls`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:53` — Remove AFTER-FIX-2:REQ-003 implementation ('.toList();') (caught by `StatisticalEvaluatorTest.everySupportedTypeRejectsEmptyListsForSeededCalls`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:60` — Remove AFTER-FIX-2:REQ-004 implementation ('sorted.sort(BigDecimal::compareTo);') (caught by `StatisticalEvaluatorTest.medianMatchesSortedReferenceForSeededInputs`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:21` — Negate Java guard 'if (values.isEmpty())' (caught by `StatisticalEvaluatorTest.everySupportedTypeRejectsEmptyListsForSeededCalls`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:38` — Return null instead of 'List.of(sum.divide(BigDecimal.valueOf(values....' (caught by `StatisticalEvaluatorTest.meanMatchesDecimal128ReferenceForSeededInputs`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:46` — Remove Java statement 'frequencies.merge(value, 1, Integer::sum);' (caught by `StatisticalEvaluatorTest.coversApprovedAcceptanceExamplesAndEmptyInput`)
- Caught `M-008` at `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java:60` — Remove Java statement 'sorted.sort(BigDecimal::compareTo);' (caught by `StatisticalEvaluatorTest.medianMatchesSortedReferenceForSeededInputs`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: The approved plan and specification need a supported holdout interface and executable rules.

## Flags to review

- Build & review version 1: Property P2 for AFTER-FIX-2:REQ-002 is example-only: The single result equals the exact sum divided by the count using DECIMAL128..
- Build & review version 1: Property P3 for AFTER-FIX-2:REQ-003 is example-only: The result contains every value with maximum numeric frequency and no other values..
- Build & review version 1: Property P4 for AFTER-FIX-2:REQ-004 is example-only: The result is the middle value for odd counts and the DECIMAL128 average of the middle pair for even counts..
- Build & review version 1: Property P5 for AFTER-FIX-2:REQ-005 is example-only: Every supported type throws IllegalArgumentException for an empty list..
- Build & review version 1: The independent check from the approved Specification did not run: The approved plan and specification need a supported holdout interface and executable rules.
- Build & review version 1: Planned property P2 (AFTER-FIX-2:REQ-002) is example-only: The single result equals the exact sum divided by the count using DECIMAL128.
- Build & review version 1: Planned property P3 (AFTER-FIX-2:REQ-003) is example-only: The result contains every value with maximum numeric frequency and no other values.
- Build & review version 1: Planned property P4 (AFTER-FIX-2:REQ-004) is example-only: The result is the middle value for odd counts and the DECIMAL128 average of the middle pair for even counts.
- Build & review version 1: Planned property P5 (AFTER-FIX-2:REQ-005) is example-only: Every supported type throws IllegalArgumentException for an empty list.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.

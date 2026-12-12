<!-- singularity-flow:change-story {"summary":"2 files and 2 functions changed, 6 tests; SFlow's run: 11 passed.","steps":["implementation@1"]} -->
# What this change does: claude-1, "claude"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-12 06:00 UTC.

## 1. What we had to do

Create a central tedeancy method .It can take central tendacy type [ MEAN,MODE,MEDIAN] and list of values and send back the value .Thsi will be used to evaluate the rule

Requirements:

- `CLAUDE-1:REQ-001` A public library method accepts one of `MEAN`, `MODE`, or `MEDIAN` plus a numeric list and returns the corresponding numeric result for the rule evaluator. *(S1)*
- `CLAUDE-1:REQ-002` `MEAN` and `MEDIAN` include negative and decimal values; `MEDIAN` averages the two middle values for an even-sized list. *(S1, S2)*
- `CLAUDE-1:REQ-003` `MODE` returns one deterministic result according to existing repository conventions, including tie or no-repeat cases where those conventions define behavior. *(S1)*
- `CLAUDE-1:REQ-004` The method does not mutate the caller's list and produces a deterministic result for repeated calls with the same input. *(S2)* [scope:SRI-0740874d4f1e]

Acceptance criteria:

- `CLAUDE-1:AC-001` Unit tests cover `MEAN`, `MODE`, and `MEDIAN`, including negative and decimal values, even-sized median input, determinism, and preservation of the caller's list. *(S1, S2)* [scope:SRI-302075ced360] [scope:SRI-0740874d4f1e]

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**New** `src/main/java/com/ruleengine/engine/CentralTendency.java`

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` (serves `CLAUDE-1:REQ-001`, `CLAUDE-1:REQ-002`, `CLAUDE-1:REQ-003`, `CLAUDE-1:REQ-004`)

- **New** `CentralTendencyCalculator.calculate`: not described yet. Also adds a small helper, `CentralTendencyCalculator.mean`, used only here. Also adds a small helper, `CentralTendencyCalculator.median`, used only here.
- **New** `CentralTendencyCalculator.mode`: not described yet.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` (covers `CLAUDE-1:AC-001`, `CLAUDE-1:REQ-002`, `CLAUDE-1:REQ-004`)

- New test "calculatesEachSupportedTendency", covers `CLAUDE-1:AC-001`
- New test "supportsNegativeDecimalAndEvenMedianValues", covers `CLAUDE-1:AC-001`
- New test "modeUsesFirstHighestFrequencyValue", covers `CLAUDE-1:AC-001`
- New test "rejectsNullAndEmptyInputs", covers `CLAUDE-1:AC-001`
- New test "propertyMeanAndMedianMatchReferenceCalculations", covers `CLAUDE-1:AC-001`, `CLAUDE-1:REQ-002`
- New test "propertyIsDeterministicAndDoesNotMutateInput", covers `CLAUDE-1:AC-001`, `CLAUDE-1:REQ-004`

SFlow ran them on the delivered code (Build & review version 1): 11 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 2 planned properties; SFlow did not run the check that the test can fail for 2: Mean/median numeric correctness (every planted bug broke the build or crashed the code before the test checked anything); Determinism and non-mutation (every planted bug broke the build or crashed the code before the test checked anything). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed.

- Property test "src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java" (`src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java:58`) · deterministic-loop · covers `CLAUDE-1:AC-001`
- Property test "src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java" (`src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java:86`) · deterministic-loop · covers `CLAUDE-1:AC-001`
- Property test "propertyMeanAndMedianMatchReferenceCalculations" (`src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java:59`) · deterministic-loop · covers `CLAUDE-1:AC-001`, `CLAUDE-1:REQ-002`
- Property test "propertyIsDeterministicAndDoesNotMutateInput" (`src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java:87`) · deterministic-loop · covers `CLAUDE-1:AC-001`, `CLAUDE-1:REQ-004`
- Planned property `Mean/median numeric correctness` (`CLAUDE-1:REQ-002`): not run, SFlow's limit (every planted bug broke the build or crashed the code before the test checked anything) via deterministic-loop (`src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java:59`) — mean equals the arithmetic average; median equals the middle value or average of the two middle sorted values
- Planned property `Determinism and non-mutation` (`CLAUDE-1:REQ-004`): not run, SFlow's limit (every planted bug broke the build or crashed the code before the test checked anything) via deterministic-loop (`src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java:87`) — repeated results are equal and the input list has identical order and values after each call

### Bugs caught during mutation testing

Build & review version 1: 7/7 valid synthetic bugs caught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:21` — Invert equality '==' to '!=' (caught by `CentralTendencyCalculatorTest.rejectsNullAndEmptyInputs`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:36` — Remove Java statement 'BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, Big' (caught by `CentralTendencyCalculatorTest.rejectsNullAndEmptyInputs`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:60` — Remove Java statement 'sorted.sort(BigDecimal::compareTo);' (caught by `CentralTendencyCalculatorTest.supportsNegativeDecimalAndEvenMedianValues`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:21` — Negate Java guard 'if (tendency == null)' (caught by `CentralTendencyCalculatorTest.rejectsNullAndEmptyInputs`)
- Caught `M-006` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:37` — Return null instead of 'sum.divide(BigDecimal.valueOf(values.size()),...' (caught by `CentralTendencyCalculatorTest.propertyIsDeterministicAndDoesNotMutateInput`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:43` — Flip boundary comparison '<' to '<=' (caught by `CentralTendencyCalculatorTest.propertyIsDeterministicAndDoesNotMutateInput`)
- Caught `M-008` at `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java:61` — Flip arithmetic operator '/' to '*' (caught by `CentralTendencyCalculatorTest.propertyIsDeterministicAndDoesNotMutateInput`)

## Flags to review

- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.

# Implementation plan — after-fix-2

## Agent brief

Implement a standalone Java statistical evaluator under `com.ruleengine.engine`, using `BigDecimal` for numeric values and results. Its method accepts a central-tendency type and a list, returning a `List<BigDecimal>`: MEAN and MEDIAN produce one element, while MODE produces every tied value. Use DECIMAL128 for means, reject empty input with `IllegalArgumentException`, and do not wire the class into `RuleEvaluator` or add API behavior in this Story. Verify the approved clauses with JUnit 5 unit tests, first with a focused test run and then `mvn test`. No test execution is retained yet; the plan defines intended verification, not passing evidence.

## Approach

Add a plain, directly instantiable `StatisticalEvaluator` in the existing `engine` package. Give it a nested public `CentralTendencyType` enum with MEAN, MODE, and MEDIAN and a public `evaluate` method accepting that enum and `List<BigDecimal>`. A uniform list result satisfies the clarified tied-mode contract without an untyped union return. Compute means by summing exactly and dividing with `MathContext.DECIMAL128`; compute median from numerically sorted values, averaging the middle pair for even counts; count modes using numeric comparison so equal values with different BigDecimal scales are treated as the same number. Reject an empty list with `IllegalArgumentException`. Keep this class independent of Spring and existing rule-evaluation wiring because concrete rule-engine integration is out of scope.

## Affected surfaces

Only the standalone evaluator is changed. No controller, public HTTP contract, `RuleEvaluator` wiring, persistence, or Spring service behavior is included, in accordance with the approved scope.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | Add the standalone central-tendency type and evaluator method, with BigDecimal results and the clarified input/error behavior. | `AFTER-FIX-2:REQ-001`, `AFTER-FIX-2:REQ-002`, `AFTER-FIX-2:REQ-003`, `AFTER-FIX-2:REQ-004`, `AFTER-FIX-2:REQ-005` |

## Sequencing

1. Add focused JUnit 5 tests for the method contract, each central-tendency calculation, tied modes, DECIMAL128 mean precision, and empty-list rejection.
2. Implement the standalone evaluator and nested type to satisfy those tests; leave `RuleEvaluator`, controllers, and service wiring unchanged.
3. Run the focused evaluator tests, then the full Maven test suite to detect regressions.

## Test strategy

Every clause is verified by JUnit 5 tests in `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java`. The AC-001 row is test-only; the REQ rows trace the evaluator source and its test coverage. Run `mvn -Dtest=StatisticalEvaluatorTest test` for focused verification and `mvn test` for the full suite. No earlier execution is retained, so both results remain to be established during implementation.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AFTER-FIX-2:AC-001` | - | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | test-only | JUnit tests cover each supported type, tied modes, even-sized median, and empty-list rejection. |
| `AFTER-FIX-2:REQ-001` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | The public method accepts MEAN, MODE, or MEDIAN plus numeric values and returns a list of BigDecimal results. |
| `AFTER-FIX-2:REQ-002` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEAN returns one BigDecimal using DECIMAL128 precision, preserving fractional results. |
| `AFTER-FIX-2:REQ-003` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MODE returns all values with maximum frequency, including ties. |
| `AFTER-FIX-2:REQ-004` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEDIAN returns one middle value for odd counts and the average of the two middle values for even counts. |
| `AFTER-FIX-2:REQ-005` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | Each supported type rejects an empty list with IllegalArgumentException. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `AFTER-FIX-2:AC-001` | example: the criterion is a finite unit-test suite outcome, not a universal mathematical property | The explicit cases in the test strategy | `StatisticalEvaluator.evaluate` | JUnit assertions cover the supported types and required examples, including errors for empty input. |
| P2 | `AFTER-FIX-2:REQ-002` | property | Non-empty lists of finite BigDecimal values with bounded magnitudes and scales | `StatisticalEvaluator.evaluate` | The single result equals the exact sum divided by the count using DECIMAL128. |
| P3 | `AFTER-FIX-2:REQ-003` | property | Non-empty lists of finite BigDecimal values, including numerically equal values with different scales | `StatisticalEvaluator.evaluate` | The result contains every value with maximum numeric frequency and no other values. |
| P4 | `AFTER-FIX-2:REQ-004` | property | Non-empty lists of finite BigDecimal values with odd and even counts | `StatisticalEvaluator.evaluate` | The result is the middle value for odd counts and the DECIMAL128 average of the middle pair for even counts. |
| P5 | `AFTER-FIX-2:REQ-005` | property | Each supported type with an empty list | `StatisticalEvaluator.evaluate` | Every supported type throws IllegalArgumentException for an empty list. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/StatisticalEvaluator.java","function":"StatisticalEvaluator.evaluate"}
```

## Verification contracts

## Supporting files

None: no supporting files are planned.

## Constitution articles

None: this Story pinned no constitution.

## Upstream discrepancies

- **Producer:** Specification generation 1.
- **Affected clauses:** `AFTER-FIX-2:REQ-002`, `AFTER-FIX-2:REQ-003`, `AFTER-FIX-2:REQ-004`, and `AFTER-FIX-2:AC-001`. Owner: specification.
- **Problem:** The approved specification provides example tables for these deterministic calculations, and the Planning contract says the independent check runs approved rules and tables. However, the Planning check rejects the `sflow-holdout` block because it finds no executable `Rule:` in the approved specification. The approved input cannot be edited in this phase. Owner: specification.
- **Assumption:** The examples are sufficient to define the requested results, but the checker may require a machine-executable rule representation in the approved source. Owner: specification.
- **Impact:** The independent holdout cannot currently be confirmed runnable; unit tests remain the planned verification, not evidence that the holdout passed. Owner: specification.
- **Owner:** Specification author / workflow owner to reconcile example-table support with the holdout check. Recorded issues: UPI-001 and UPI-002.

## Risks and rollback

The principal correctness risks are incorrect DECIMAL128 division, treating BigDecimal values with different scales as different modes, and omitting tied modes or the empty-list error. Focused JUnit cases target these risks; the full Maven suite checks for regressions. The change is isolated to one evaluator class, so rollback is removal of that class and its test file. There are no planned API, persistence, or rule-engine integration changes to roll back.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=ce15d151e621ba07a2a163fc02657a6a835e7fbf4c786a4d9198312067d68175 status=captured projection=approved-summary representation-sha256=sha256:0f580befbf3d040385d4bb2e6799ecbd3dce155fe1efe647b2409d03e4aa211b brief-sha256=0f580befbf3d040385d4bb2e6799ecbd3dce155fe1efe647b2409d03e4aa211b expansion=sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-fix-2`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `ce15d151e621ba07a2a163fc02657a6a835e7fbf4c786a4d9198312067d68175`

## Summary from “Agent brief”

Create a new statistical evaluator class with a central-tendency method that accepts MEAN, MODE, or MEDIAN and a list of numeric values, then returns the corresponding result for use in rule evaluation. The method is a library-level capability; concrete rule-engine integration is out of scope. An empty list is rejected. MODE returns every equally frequent value, and MEDIAN averages the two middle values for an even-sized list. Unit tests are required.

## Actors

The rule-evaluation caller invokes the statistical evaluator and consumes its returned result. This Story specifies the evaluator's method behavior, not caller permissions or rule-engine integration.

## User scenarios

### S1 — Evaluating the mean of numeric values

**Priority:** P1
**Actor:** Rule-evaluation caller
**Context:** A non-empty list of numeric values is available.

- **Given** a non-empty list of numeric values
  **When** the caller requests MEAN
  **Then** the evaluator returns their arithmetic mean as a numeric result without forcing integer rounding.

### S2 — Evaluating the mode of numeric values

**Priority:** P2

- **Given** a non-empty list of numeric values
  **When** the caller requests MODE
  **Then** the evaluator returns the value or values with the highest frequency, including every tied mode.

### S3 — Evaluating the median of numeric values

**Priority:** P2

- **Given** a non-empty list of numeric values
  **When** the caller requests MEDIAN
  **Then** the evaluator returns the middle value for an odd count, or the average of the two middle values for an even count.

### S4 — Rejecting an empty value list

**Priority:** P1

- **Given** an empty list
  **When** the caller requests any supported central-tendency type
  **Then** the evaluator rejects the input with an error.

## Failure and empty states

- **Empty:** An empty values list is rejected with an error; no particular error wording is specified.
- **Failure:** Not applicable: this evaluator has no external dependency specified by the Story.
- **Partial:** Not applicable: each method call returns a result or rejects its input.

## Permissions

Not applicable: this library-level evaluator has no access-control behavior in the pinned request.

## Boundary conditions

The input is a list of numeric values. An empty list is rejected as specified in `AFTER-FIX-2:REQ-005`. No maximum list size, numeric range, or timeout is specified.

## Requirements

- A new statistical evaluator class exposes a method that accepts one of MEAN, MODE, or MEDIAN and a list of numeric values, and returns the selected result. *(S1, S2, S3)* [AFTER-FIX-2:REQ-001]
- For a non-empty numeric list, MEAN returns the arithmetic mean as a numeric result without forcing integer rounding. *(S1)* [AFTER-FIX-2:REQ-002]
    | Type | Values | Expected result |
    |---|---|---|
    | MEAN | "2, 4" | 3 |
- For a non-empty numeric list, MODE returns all values having the greatest frequency. *(S2)* [AFTER-FIX-2:REQ-003]
    | Type | Values | Expected result |
    |---|---|---|
    | MODE | "1, 2, 2, 3" | 2 |
    | MODE | "1, 1, 2, 2" | "1, 2" |
- For a non-empty numeric list, MEDIAN returns its middle value for an odd count and the average of its two middle values for an even count. *(S3)* [AFTER-FIX-2:REQ-004]
    | Type | Values | Expected result |
    |---|---|---|
    | MEDIAN | "1, 2, 3" | 2 |
    | MEDIAN | "1, 2, 3, 4" | 2.5 |
- For any supported type, an empty values list is rejected with an error. *(S4)* [AFTER-FIX-2:REQ-005]
- Unit tests verify the evaluator's supported types, results, tied modes, even-sized median, and empty-list rejection, covering the Story's acceptance criterion `- unit tests`.

- The unit tests pass for each supported central-tendency type, including tied modes, an even-sized median, and empty-list rejection. [scope:SRI-302075ced360] *(S1, S2, S3, S4)* [AFTER-FIX-2:AC-001]

## Non-functional requirements

None: this Story specifies no non-functional requirement.

## Assumptions

The method accepts numeric values as clarified by the person. No limits on their range or the number of values were specified; behavior for such unmentioned limits is not part of this Story.

## Out of scope

Concrete integration with the rule engine, user interfaces, persistence, and access control are out of scope.

> Exact source expansion: `sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271`. Use `singularity-flow show sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The method takes one type and one list, but MODE may return multiple tied values. Which Java return contract should it use? _(version 1)_
  - **Answer:** List<BigDecimal> for every type; MEAN/MEDIAN return one element, MODE returns all tied values
- **Q-002:** Which exception should the standalone evaluator throw for an empty list? _(version 1)_
  - **Answer:** IllegalArgumentException
- **Q-003:** The existing numeric utility normalizes numbers to BigDecimal. For a mean such as 1, 2, 2, BigDecimal cannot represent the exact repeating decimal 1.666…; choosing a precision affects the public result. What should the evaluator do? _(version 1)_
  - **Answer:** Use MathContext.DECIMAL128 (34 significant digits, HALF_EVEN)
<!-- singularity-flow:planning-clarifications:end -->

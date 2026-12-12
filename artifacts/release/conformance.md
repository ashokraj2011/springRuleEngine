<!-- singularity-flow:record-document sha256:6909caff3fa1c172ed405a8999749e811e0f109ed25022cee02e2d51c3e75150 -->
# Release conformance — after-fix-2

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `AFTER-FIX-2:REQ-001` | planned test `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` (run `TA-981000d7546ba33606d8`: passed); source `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | matched |
| `AFTER-FIX-2:REQ-002` | planned test `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` (run `TA-981000d7546ba33606d8`: passed); source `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | matched |
| `AFTER-FIX-2:REQ-003` | planned test `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` (run `TA-981000d7546ba33606d8`: passed); source `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | matched |
| `AFTER-FIX-2:REQ-004` | planned test `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` (run `TA-981000d7546ba33606d8`: passed); source `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | matched |
| `AFTER-FIX-2:REQ-005` | planned test `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` (run `TA-981000d7546ba33606d8`: passed); source `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | matched |
| `AFTER-FIX-2:AC-001` | com.ruleengine.engine.StatisticalEvaluatorTest#coversApprovedAcceptanceExamplesAndEmptyInput, run `TA-981000d7546ba33606d8`: passed; source no source path | matched |

## Constitution conformance

No constitution article requires evidence in this Story.

## Exceptions

None recorded.

## Deviations

None accepted at convergence.

## Self-approval disclosures

None: no step was approved by the identity that produced it.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=014f97c92746258dd9033fd85e1b940595ea0b398d061e7a7bca6a5f17c8f7c3 status=captured projection=approved-summary representation-sha256=sha256:442f8f7d2f85c41b8182eb423a5ad50cf74473eb9be92b43c8c20048acc29fd4 brief-sha256=0adf338d784da0e2012e6cde50775bfe1f0a1973f972f1f6f5357b609cbbae1c expansion=sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-fix-2`
- Producer: `specification` generation 1
- Consumer: `release`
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

> Exact source expansion: `sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271`. Use `singularity-flow show sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271 --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=c63c42083f48f9160d970df734ebc45f49a2543ddbfac83eac42061a6ea87641 status=captured projection=approved-summary representation-sha256=sha256:96fbb09b032f38943b649a987bfddc89d139b3b1f0e715288af07b93ce62e2ce brief-sha256=ba4ca6839fa2c514845e5d9110904488cb40bc38d337eb1b648f1a5211a8edf2 expansion=sfref:v1:story:after-fix-2:abe6c1e153b0f49782a06b867ca0389616b9790e19c65e8f81f7c1ac4f88c95a -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-fix-2`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `c63c42083f48f9160d970df734ebc45f49a2543ddbfac83eac42061a6ea87641`

## Summary from “Agent brief”

Implement a standalone Java statistical evaluator under `com.ruleengine.engine`, using `BigDecimal` for numeric values and results. Its method accepts a central-tendency type and a list, returning a `List<BigDecimal>`: MEAN and MEDIAN produce one element, while MODE produces every tied value. Use DECIMAL128 for means, reject empty input with `IllegalArgumentException`, and do not wire the class into `RuleEvaluator` or add API behavior in this Story. Verify the approved clauses with JUnit 5 unit tests, first with a focused test run and then `mvn test`. No test execution is retained yet; the plan defines intended verification, not passing evidence.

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

## Risks and rollback

The principal correctness risks are incorrect DECIMAL128 division, treating BigDecimal values with different scales as different modes, and omitting tied modes or the empty-list error. Focused JUnit cases target these risks; the full Maven suite checks for regressions. The change is isolated to one evaluator class, so rollback is removal of that class and its test file. There are no planned API, persistence, or rule-engine integration changes to roll back.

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

> Exact source expansion: `sfref:v1:story:after-fix-2:abe6c1e153b0f49782a06b867ca0389616b9790e19c65e8f81f7c1ac4f88c95a`. Use `singularity-flow show sfref:v1:story:after-fix-2:abe6c1e153b0f49782a06b867ca0389616b9790e19c65e8f81f7c1ac4f88c95a --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=5f0a873dc45478f8d44b8e9871f9a43e3076c1f6c04ab9329a53552f916f3775 status=captured projection=full representation-sha256=sha256:f6b44d30f687ac4ad785353c2599b7ac0d81fe614ddaec5a027633832678337c expansion=sfref:v1:story:after-fix-2:b98128d411008d877add2308ee641d060fdb94845464aa582d1742adb354046c -->

# after-fix-2 — Implementation Summary

## Agent brief

Added a standalone `StatisticalEvaluator` that returns `BigDecimal` results for MEAN, MODE, and MEDIAN, including all tied modes. The implementation uses DECIMAL128 for division, compares numeric values independent of scale, and rejects empty lists. Rule-engine and API integration remain out of scope.

## Changed components and decisions

`src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` adds the planned evaluator. Its `evaluate` method implements `AFTER-FIX-2:REQ-001`; it rejects empty input as required by `AFTER-FIX-2:REQ-005`, uses DECIMAL128 for MEAN (`REQ-002`), returns all numerically equal maximum-frequency modes (`REQ-003`), and computes odd/even MEDIAN results (`REQ-004`). MODE uses `BigDecimal.compareTo` semantics so values with different scales are treated as the same numeric value. The return type and precision follow the recorded planning clarifications; no further product decisions were needed.

`src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` covers the public result contract and approved acceptance examples, with `@ac` tags for each applicable clause. Four seeded JUnit loops exercise 200 inputs each for mean, mode, median, and empty-list rejection.

## Constitution articles

None: this Story pinned no constitution.

## Tests and operational notes

`mvn -Dtest=StatisticalEvaluatorTest test` passed: 6 tests, 0 failures, 0 errors. `mvn test` passed: 11 tests, 0 failures, 0 errors. `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` compiled 0 deterministic rules and reported 8 ambiguous clauses, so this check generated no additional tests. The seven upstream Specification issues remain open for Product approvers. No operational configuration or rule-engine integration was added.

## Learnings to carry forward

None.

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

> Exact source expansion: `sfref:v1:story:after-fix-2:b98128d411008d877add2308ee641d060fdb94845464aa582d1742adb354046c`. Use `singularity-flow show sfref:v1:story:after-fix-2:b98128d411008d877add2308ee641d060fdb94845464aa582d1742adb354046c --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

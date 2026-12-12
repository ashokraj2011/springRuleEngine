# Implementation plan — after-fix1

## Agent brief

Add a standalone Java library helper, `com.ruleengine.engine.StatisticalEvaluator`, with a `CentralTendency` enum and an `evaluate` method accepting a type and numeric list. Return `BigDecimal`; use DECIMAL128 for non-terminating means. Keep the helper out of Spring rule JSON/operator wiring: the caller obtains the statistic and supplies it to existing rule evaluation. Add focused JUnit 5 tests in `StatisticalEvaluatorTest`; run `mvn test`. Preserve existing rule and HTTP contracts. No test execution is retained from the specification phase.

## Approach

Implement a deterministic, stateless helper in the existing `com.ruleengine.engine` package. Use `BigDecimal` throughout to match `ValueComparator`'s numeric representation and preserve fractional outputs; use `MathContext.DECIMAL128` only when division produces a non-terminating decimal. Keep the type enum nested in the helper to avoid an unnecessary public type/file. Validate non-empty input and reject nonnumeric members with `IllegalArgumentException`. Sort a copy for MEDIAN, count values for MODE, and do not mutate caller-owned input. This matches the confirmed standalone boundary and avoids introducing a rule operator, JSON contract, or Spring wiring not requested by the approved scope.

## Affected surfaces

The helper is a library boundary, not a REST or rule-definition change. Existing `RuleEvaluator` dispatches `ComparisonOperator` values over resolved fields; `ComparisonOperator` has no aggregate operator. A standalone caller supplies values and consumes the returned statistic before passing data to existing rule evaluation. The helper is planned as a plain class, not a Spring component.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | Add public `CentralTendency` and stateless `evaluate` implementation returning `BigDecimal`. | [AFTER-FIX1:REQ-001], [AFTER-FIX1:REQ-002], [AFTER-FIX1:REQ-003], [AFTER-FIX1:REQ-004], [AFTER-FIX1:REQ-005] |
| `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | Add focused JUnit tests for each calculation, fractional outputs, MODE ties, and rejected input. | [AFTER-FIX1:AC-001] |

## Sequencing

1. Add the stateless helper and nested type enum with numeric conversion and input validation; this establishes the public library boundary for all calculation clauses.
2. Implement MEAN, MEDIAN, and MODE using `BigDecimal`; preserve the input list and use DECIMAL128 only for non-terminating division.
3. Add unit tests for each method, odd/even MEDIAN, a fractional MEAN/MEDIAN result, tied MODE, empty input, and nonnumeric input.
4. Run `mvn test` to verify the helper and preserve the existing application behavior. No API/controller/operator changes are planned.

## Test strategy

Each approved clause is verified by focused JUnit 5 tests in `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java`; the full Maven Surefire suite is also run to detect regressions.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AFTER-FIX1:AC-001` | - | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | test-only | Unit tests exercise MEAN, MODE, MEDIAN, fractional results, MODE ties, empty input, and nonnumeric input. |
| `AFTER-FIX1:REQ-001` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | A caller selects a central-tendency enum and supplies a numeric list to the standalone helper. |
| `AFTER-FIX1:REQ-002` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEAN returns the arithmetic mean as `BigDecimal`, retaining fractional values; non-terminating division uses DECIMAL128. |
| `AFTER-FIX1:REQ-003` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEDIAN returns the center value, or the DECIMAL128 mean of the two center values for an even-sized list. |
| `AFTER-FIX1:REQ-004` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MODE returns a most-frequent value; any value tied for highest frequency is valid. |
| `AFTER-FIX1:REQ-005` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | Empty lists and lists containing nonnumeric members throw a documented `IllegalArgumentException` and return no result. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `AFTER-FIX1:REQ-002` | property | Non-empty lists of supported finite numeric values | `StatisticalEvaluator.evaluate` | Result equals the arithmetic mean computed with `BigDecimal` and DECIMAL128 division. |
| P2 | `AFTER-FIX1:REQ-003` | property | Non-empty lists of supported finite numeric values | `StatisticalEvaluator.evaluate` | Result is the central sorted value for odd length, otherwise the DECIMAL128 mean of the two central values. |
| P3 | `AFTER-FIX1:REQ-004` | property | Non-empty lists of supported finite numeric values | `StatisticalEvaluator.evaluate` | Returned value occurs with the maximum frequency in the input. |
| P4 | `AFTER-FIX1:REQ-005` | property | Empty lists and lists containing at least one non-number | `StatisticalEvaluator.evaluate` | Each invalid list throws `IllegalArgumentException` and yields no result. |
| P5 | `AFTER-FIX1:AC-001` | example: the criterion enumerates the required unit-test cases, which directly exercise the declared method behaviors | - | `-` | Unit tests cover every central-tendency type, fractional results, tied MODE, and both invalid-input cases. |

## Independent check

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `AFTER-FIX1:AC-001` | unit-tests | test | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | primary | module-observed |

## Supporting files

None: no manifests, configuration, or documentation changes are planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Risks: MODE tie iteration order is intentionally unspecified, so tests must assert membership in the set of tied modes rather than one arbitrary winner. DECIMAL128 is the agreed representation for non-terminating fractional results. Conversion or validation mistakes are detected by the focused unit suite and full Maven suite. Rollback is additive: remove the helper and its test file; no persisted data, rule schema, controller, or configuration needs migration. Existing `RuleEvaluator`, `ComparisonOperator`, and REST contracts remain unchanged.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=6957cb4dad319b547d266d1de499ba06e927790542f3d6ce9921ab19e88a34a5 status=captured projection=approved-summary representation-sha256=sha256:e38e5caa50b16a73dd6d059e2ade0221ca381849c829908a8ec4730d48971bdd brief-sha256=e38e5caa50b16a73dd6d059e2ade0221ca381849c829908a8ec4730d48971bdd expansion=sfref:v1:story:after-fix1:f3d1b07ec85c80bb9ac74fc3a826b916dbfc7aace76d24d4e24f0a27b45b59bf -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-fix1`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `6957cb4dad319b547d266d1de499ba06e927790542f3d6ce9921ab19e88a34a5`

## Summary from “Agent brief”

Provide a library-level statistical evaluator as a new class that accepts a central-tendency type (MEAN, MODE, or MEDIAN) and a list of numeric values, returning the corresponding value for rule evaluation. Unit tests must verify the supported calculations and rejection of empty or nonnumeric input. Fractional results remain precise; when MODE has tied most-frequent values, any tied value is acceptable.

## Actors

- Rule evaluator: invokes the statistical evaluator and consumes its returned value. The pinned request identifies rule evaluation as the use; it does not prescribe evaluator or caller names.
- Library caller/test: supplies the selected type and numeric values; tests verify the result and invalid-input behavior.

## User scenarios

### S1 — Calculate a requested central tendency for rule evaluation

**Priority:** P1
**Actor:** Rule evaluator or library caller
**Context:** A non-empty list of numeric values is available.

- **Given** numeric values and a request for MEAN, MODE, or MEDIAN
  **When** the statistical evaluator is called
  **Then** it returns the requested central-tendency value, with fractional results retained precisely; for a MODE tie, it may return any tied value.

### S2 — Reject an empty values list

**Priority:** P1
**Actor:** Library caller
**Context:** No values are supplied.

- **Given** an empty list
  **When** the statistical evaluator is called
  **Then** it rejects the input with a documented error.

### S3 — Reject values outside the supported numeric domain

**Priority:** P1
**Actor:** Library caller
**Context:** The input list contains a nonnumeric value.

- **Given** a list containing a nonnumeric value
  **When** the statistical evaluator is called
  **Then** it rejects the input with a documented error.

## Failure and empty states

- **Empty:** An empty values list is rejected with a documented error; no result is returned.
- **Failure:** Nonnumeric input is rejected with a documented error; no result is returned.
- **Partial:** Not applicable: this synchronous library calculation returns one value or rejects the input.

## Permissions

Not applicable: this library calculation has no user roles or authorization behavior specified.

## Boundary conditions

The evaluator accepts numeric values only. Empty input and nonnumeric values are rejected with a documented error. The request and answers specify no further list-size, numeric-range, NaN, or infinity behavior.

## Requirements

- A new statistical-evaluator class accepts a central-tendency type and a list of numeric values for use in rule evaluation. *(S1)* [AFTER-FIX1:REQ-001]
- For MEAN, the evaluator returns the arithmetic mean of the supplied values and retains fractional results precisely. *(S1)* [AFTER-FIX1:REQ-002]
- For MEDIAN, the evaluator returns the middle value when the sorted list has odd length, or the precise arithmetic mean of the two middle values when it has even length. *(S1)* [AFTER-FIX1:REQ-003]
- For MODE, the evaluator returns a value with the highest frequency; if multiple values tie, any tied value is acceptable. *(S1)* [AFTER-FIX1:REQ-004]
- The evaluator rejects an empty list or a list containing a nonnumeric value with a documented error and returns no statistical result. *(S2)* [AFTER-FIX1:REQ-005]

- Unit tests verify MEAN, MODE, and MEDIAN outcomes, including a fractional result and tied MODE, and verify rejection of empty and nonnumeric inputs. The pinned acceptance criterion is `- unit tests` [scope:SRI-302075ced360]. *(S1, S2)* [AFTER-FIX1:AC-001]

## Non-functional requirements

None: the pinned request and recorded answers specify no non-functional requirement.

## Assumptions

None: numeric-only input, rejection behavior, MODE tie handling, and fractional precision were confirmed in the specification clarification checkpoint.

## Out of scope

No user interface, rule-engine integration changes beyond providing the evaluator result, alternate value types, or additional statistical measures are specified.

> Exact source expansion: `sfref:v1:story:after-fix1:f3d1b07ec85c80bb9ac74fc3a826b916dbfc7aace76d24d4e24f0a27b45b59bf`. Use `singularity-flow show sfref:v1:story:after-fix1:f3d1b07ec85c80bb9ac74fc3a826b916dbfc7aace76d24d4e24f0a27b45b59bf --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** I inspected the current Java rule-evaluation surfaces. `RuleEvaluator` evaluates comparison operators over a resolved field and has no aggregation hook; `ComparisonOperator` defines the current rule operators. The specification says the statistical result is for rule evaluation but does not state whether the new class is only a callable library helper or must be wired into rule definitions. That choice changes scope and affected interfaces. Which intended boundary should the plan use? _(version 1)_
  - **Answer:** standalone
- **Q-002:** One implementation-facing detail remains after inspecting the Java code: `ValueComparator` normalizes numeric inputs to `BigDecimal`, while a MEAN such as 1/3 is a recurring decimal. The approved specification requires fractional results without rounding to integers but does not choose a Java return type or recurring-decimal precision policy. Which API should the plan target? _(version 1)_
  - **Answer:** bigdecimal-decimal128
<!-- singularity-flow:planning-clarifications:end -->

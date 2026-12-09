# Implementation plan — opus

## Agent brief

Implement `COS` in the existing comparison-operator model as a numeric transformation operator. The rule executor will apply `Math.cos` to a numeric radian field value, compare the computed numeric result with the rule's expected value using the existing numeric comparator, and propagate invalid or missing input failures through the existing evaluation path. Add unit coverage in `src/test/java/com/ruleengine/RuleEngineApiTest.java`; expose the operator through `RuleService.listOperators()` because `ComparisonOperator.values()` feeds that API. Preserve existing leaf-rule JSON, validation, tracing, and permissions.

## Approach

Use the existing `ComparisonOperator` enum and `RuleEvaluator.applyOperator` switch rather than introducing a new expression-parser subsystem. A rule author can use the established leaf shape:

```json
{"field":"angle","operator":"COS","value":1}
```

The implementation resolves the actual field, verifies that it exists and is numeric, computes `Math.cos(actual.doubleValue())` in radians, and compares the computed result with the expected numeric value through `ValueComparator.areEqual`. Missing fields and non-numeric fields will follow the rule engine's evaluation-error convention. The existing `COS` enum entry will automatically appear in `/api/operators` and accept the serialized name `COS`.

This approach follows the planning clarification that the cosine surface is a comparison operator named `COS`, while the specification remains unchanged. The computed cosine is internal numeric behavior used for comparison; no separate expression-result API is planned.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ComparisonOperator.java` | Add `COS` to the existing enum and expose it through operator metadata. | [OPUS:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Add COS evaluation that validates numeric input, computes radians using `Math.cos`, and compares the result numerically. | [OPUS:REQ-002], [OPUS:AC-003] |
| `src/main/java/com/ruleengine/engine/RuleValidator.java` | Reuse existing leaf numeric validation and COS registration; add no new rule shape. | [OPUS:REQ-001], [OPUS:AC-003] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Inherit the new enum value in `/api/operators` without a separate implementation branch. | [OPUS:REQ-001] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add API unit tests for normal numeric input, zero radians, missing/non-numeric input, and operator discovery. | [OPUS:AC-001], [OPUS:AC-002], [OPUS:AC-003] |

## Sequencing

1. Add `COS` to `ComparisonOperator` and verify the JSON deserializer and `/api/operators` metadata expose it.
2. Implement COS evaluation in `RuleEvaluator` using numeric validation and the existing numeric comparator.
3. Add rule-evaluation tests for normal radians, zero radians, and invalid input.
4. Run `mvn test` and reconcile all five approved clauses in the implementation phase.

## Recorded planning clarification

- The rule syntax will be a leaf comparison operator named `COS`, not a general `cos(value)` expression parser. This was recorded for planning generation 1 and aligns with the existing operator architecture.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `OPUS:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | `/api/operators` lists `COS`, and a leaf rule can deserialize and evaluate `operator:"COS"`. |
| `OPUS:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A numeric radian field is transformed with `Math.cos` and compared numerically to the expected value. |
| `OPUS:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Unit tests cover a representative numeric radian, `0`, and invalid inputs. |
| `OPUS:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A representative numeric radian produces the expected cosine match; `cos(0)` returns the numeric value `1` internally. |
| `OPUS:AC-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Missing or non-numeric COS inputs return the existing evaluation error and do not match numerically. |

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `OPUS:AC-001` | unit | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `OPUS:AC-002` | unit | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `OPUS:AC-003` | unit | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

None.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Numeric conversion:** JSON numbers or numeric strings may have different precision. Detect with `ValueComparator.toBigDecimal`-compatible conversion and reject non-numeric values consistently. Roll back by removing the enum switch branch and associated tests.
- **Missing fields:** COS must not produce a misleading match on a missing field. Return a validation/evaluation failure under the existing missing-field convention. Roll back at the evaluator branch only.
- **Unexpected radians/degrees:** Inputs are radians-only by specification. Do not add degree conversion. Detect degree assumptions in tests and reject that behavior.
- **Scope drift:** Avoid introducing standalone expression parsing or alternate function names. Reconciliation will remove unplanned expression surfaces.

## Correctness properties

| Property | Validates | Kind | Input domain | Invariant |
|---|---|---|---|---|
| P1 | `OPUS:AC-001` | example: unit coverage is bounded and test fixtures are finite | Representative finite numeric radians: `0`, positive, negative | The normal, zero, and invalid-input tests produce defined success or evaluation-error outcomes. |
| P2 | `OPUS:AC-003` | invalid-input-rejection | targetFunction=`RuleEvaluator.applyOperator`; missing fields and non-numeric values | COS never yields a numeric match; evaluation returns an error. |

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/opus/specification/spec.md sha256=11663c260bb7edba2518cd0a806258c3740acde9523291b52ae074166fdaecfd status=captured projection=approved-summary representation-sha256=sha256:0d6cb4e68b88f2f1bd47a44d5d8aa5a2908866bece85995e9e60e3aaf48ac106 brief-sha256=0d6cb4e68b88f2f1bd47a44d5d8aa5a2908866bece85995e9e60e3aaf48ac106 expansion=sfref:v1:story:opus:542a4083ba6ce7c446a18cf8e9828404f8d67a6b718aaaed6b7d81cf0be4408f -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `opus`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `docs/stories/opus/specification/spec.md`
- Source SHA-256: `11663c260bb7edba2518cd0a806258c3740acde9523291b52ae074166fdaecfd`

## Summary from “Agent brief”

Add a `cos` operator to the rule engine expression library. Rule authors can use `cos(value)` in rules, where `value` is an angle expressed in radians and the result is numeric. Rule executors receive the numeric result when evaluation succeeds. Missing or non-numeric values produce an evaluation error. Existing actor permissions remain unchanged. Unit tests must cover normal inputs, a zero-degree-equivalent radian input, and invalid inputs.

## Actors

- **Rule author:** Creates or edits rules that use expression operators, including `cos(value)`.
- **Rule executor:** Evaluates a rule containing `cos(value)` and receives the normal evaluation outcome or an evaluation error.

## User scenarios

### S1 — Evaluate cosine for a numeric radian input

**Priority:** P1
**Actor:** Rule executor
**Context:** A rule contains `cos(value)` and the expression has a numeric radian input.

- **Given** a rule expression is evaluating `cos(value)` and `value` is numeric
  **When** the rule executor evaluates the expression
  **Then** the rule engine returns the numeric cosine result

- **Given** a rule expression is evaluating `cos(value)` and `value` is `0`
  **When** the rule executor evaluates the expression
  **Then** the rule engine returns `1`

### S2 — Reject an invalid cosine input

**Priority:** P1
**Actor:** Rule executor
**Context:** A rule contains `cos(value)` but the input is missing or non-numeric.

- **Given** a rule expression is evaluating `cos(value)` and the input is missing or non-numeric
  **When** the rule executor evaluates the expression
  **Then** the rule engine returns an evaluation error and does not return a numeric cosine result

## Failure and empty states

- **Empty:** A missing input for `cos(value)` is treated as an invalid input and produces an evaluation error.
- **Failure:** A non-numeric input produces an evaluation error from the existing rule-evaluation mechanism.
- **Partial:** No partial cosine result is produced when input validation fails.

## Permissions

- Rule authors may add `cos(value)` wherever existing expression syntax permits rule operators; no new role or permission is introduced.
- Rule executors may evaluate rules containing `cos(value)` under the same permissions used for other rule expressions.
- No permission restriction changes the visibility or availability of the operator.

## Boundary conditions

- Cosine inputs are interpreted in radians only.
- `cos(value)` accepts a numeric value and returns a numeric value.
- `cos(0)` returns `1`.
- Missing or non-numeric inputs produce an evaluation error.
- Degrees are not accepted as a separate unit interpretation.
- The pinned source does not specify a numeric input limit or precision rule; this specification does not add one.

## Requirements

- The rule engine shall expose `cos(value)` as an expression operator usable by existing rule authors. *(S1)* [OPUS:REQ-001]
- When supplied a numeric radian input, the operator shall return the numeric cosine result. *(S1)* [OPUS:REQ-002]
- When supplied a missing or non-numeric input, the rule engine shall produce an evaluation error rather than a numeric result. *(S2)* [OPUS:AC-003]
- Unit tests shall cover normal numeric inputs, the zero radian input, and invalid inputs. *(S1, S2)* [OPUS:AC-001] [scope:SRI-302075ced360]
- The unit test suite shall verify the expected numeric result for a representative numeric radian input. *(S1)* [OPUS:AC-002]

## Non-functional requirements

None: this Story requests operator behavior and unit-test coverage, and the pinned evidence specifies no measurable performance, availability, privacy, accessibility, retention, or throughput requirement.

## Assumptions

- The existing rule-expression implementation has a convention for evaluating operators and propagating evaluation errors, so this specification does not define a new error payload or error text.
- The numeric cosine result uses the rule engine's existing numeric result representation.
- Integration and visual testing are out of scope unless a later approved phase defines an affected interface or presentation.

## Out of scope

- Degree-based cosine interpretation.
- Multiple or alternate cosine function names.
- Numeric precision and rounding policies not established by existing rule-engine behavior.
- Integration-test setup, visual testing, and unrelated rule-engine operators.
- Changes to actor permissions or new administrative roles.

> Exact source expansion: `sfref:v1:story:opus:542a4083ba6ce7c446a18cf8e9828404f8d67a6b718aaaed6b7d81cf0be4408f`. Use `singularity-flow show sfref:v1:story:opus:542a4083ba6ce7c446a18cf8e9828404f8d67a6b718aaaed6b7d81cf0be4408f --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `a555874f145f56d129228288113184734292665146149af3ad6dadc629dc5f28`
- Requested outcome: Add cos opertoar to rul eneigne.
- Pinned acceptance criterion: Unit tests.

# Active Clause Capsule

```json
{
  "workId":"opus",
  "phase":"planning",
  "clauses":[
    {"id":"OPUS:AC-001","methods":["test"]},
    {"id":"OPUS:AC-002","methods":["test"]},
    {"id":"OPUS:AC-003","methods":["test"]},
    {"id":"OPUS:REQ-001","methods":["test"]},
    {"id":"OPUS:REQ-002","methods":["test"]}
  ]
}
```

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase has no general expression parser; operators are currently leaf comparisons. Please settle how cos(value) should attach to a rule expression. _(version 1)_
  - **Answer:** A comparison operator named COS that transforms the actual field value and compares it numerically
<!-- singularity-flow:planning-clarifications:end -->

# Implementation plan — eval-ccre

## Agent brief

Add a dedicated row-evaluation REST endpoint that accepts one existing `RuleDefinition` and an ordered list of JSON-object rows, then evaluates the rule independently against each row using the existing evaluator. Return one `EvaluationResponse` per input row in the same order, preserving the existing single and multi-rule endpoints. Verify the API with Maven/Spring MockMvc functional tests, especially same-row conjunction and one-result-per-row behavior. Main risks are changing existing endpoint behavior accidentally or associating results with the wrong input position.

## Approach

The existing `ConditionNode` model and `RuleEvaluator` already implement the approved `ALL`/`AND` condition group and comparison operators; the missing capability is applying one rule to multiple independent records. Add `POST /api/evaluate/rows` with a request containing one existing rule and `List<Map<String,Object>>` rows. The service delegates each row to the existing evaluation path and wraps the ordered results. This dedicated endpoint was selected to preserve `POST /api/evaluate` and the existing `POST /api/evaluate/batch`, which evaluates multiple rules against one data map. Each row is a named JSON object, and response position corresponds to input position; no positional tuple encoding or separate DSL is introduced. Rule and row semantics remain those of the approved clauses.

## Affected surfaces

The change adds a row-wise REST request/response contract and delegates evaluation through the existing service and evaluator. Existing single-rule and multi-rule endpoint contracts remain unchanged; the approved clause-to-file mapping is in the Test strategy table. Expected paths are planning targets and will be reconciled against actual changes.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/api/RuleController.java` | Add the dedicated row-evaluation route without changing existing routes. | [EVAL-CCRE:REQ-001], [EVAL-CCRE:REQ-002] |
| `src/main/java/com/ruleengine/model/RowEvaluationRequest.java` | Define one existing rule and ordered named-object rows. | [EVAL-CCRE:REQ-002] |
| `src/main/java/com/ruleengine/model/RowEvaluationResponse.java` | Return per-row `EvaluationResponse` values in input order. | [EVAL-CCRE:REQ-002] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Delegate row evaluation to the existing rule-evaluation path. | [EVAL-CCRE:REQ-001], [EVAL-CCRE:REQ-002] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate the same rule independently for each row and preserve result order. | [EVAL-CCRE:REQ-001], [EVAL-CCRE:REQ-002] |

## Sequencing

1. Add request/response models and evaluator/service support for ordered rows; this supplies the row-wise behavior used by the API.
2. Expose the dedicated controller endpoint and add MockMvc functional tests for matching, non-matching, and conditions split across rows; this verifies the contract while protecting existing routes.

## Test strategy

Run `mvn test` with Maven Surefire, including focused MockMvc functional coverage in the existing API test class. The tests will exercise the example `ALL` group over multiple named-object rows, assert per-row match values and positional result order, and include rows that separately satisfy different conditions to prove the conditions are not combined across rows. The test-only grammar clause uses the same approved rule representation; existing endpoints remain protected by the suite.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVAL-CCRE:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven functional test exercises the example conjunction and asserts a match and a non-match among row-aligned results. |
| `EVAL-CCRE:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each result is evaluated against its own row; a pair of rows that separately satisfy different conditions both remain non-matching. |
| `EVAL-CCRE:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/RowEvaluationRequest.java`, `src/main/java/com/ruleengine/model/RowEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The endpoint returns one result per JSON-object row in the same order as the request. |
| `EVAL-CCRE:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | The functional test uses the supported `ALL`/`AND`, `GT`, and `EQUALS` rule representation for the approved example. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `EVAL-CCRE:REQ-001` | property | A valid `RuleDefinition` and any ordered list of JSON-object rows with balance and status fields | `RuleEvaluator.evaluateRows` | Each result matches evaluating that same rule against only the row at the corresponding input position; reordering input rows reorders results without changing per-row match values. |
| P2 | `EVAL-CCRE:REQ-002` | property | Any ordered list of JSON-object rows | `RuleEvaluator.evaluateRows` | The number of results equals the number of input rows, including zero rows, and result positions correspond to input positions. |
| P3 | `EVAL-CCRE:REQ-003` | property | A valid `RuleDefinition` with an `ALL` group containing balance greater than 100 and status equal to active, and any ordered list of such rows | `RuleEvaluator.evaluateRows` | Each output match is true exactly when both approved example predicates evaluate true on its corresponding row. |

## Independent check

SFlow will run its independent check against the planned public evaluation method during the code-check stage.

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `EVAL-CCRE:AC-001` | row-wise-api | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

None: no configuration or documentation changes are required.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The new route must not alter existing ad-hoc or multi-rule evaluation contracts; existing API tests and route-level assertions detect regressions. Independent row evaluation must not combine field values across rows; the cross-row non-match test detects that error. Ordered results must remain aligned to input rows; the API test asserts the output order. Rollback is limited to removing the dedicated route and its row request/response and service/evaluator additions; existing endpoints and models remain unchanged.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=211c0e43c5852e5876ea4e82f2cba4d12ddb1ed450a82edf8cde6a682b911638 status=captured projection=approved-summary representation-sha256=sha256:ab69fe3d6e101a101f4e0c81fd3fd0bf758d6be296f47b65d20ed1d00b856856 brief-sha256=ab69fe3d6e101a101f4e0c81fd3fd0bf758d6be296f47b65d20ed1d00b856856 expansion=sfref:v1:story:eval-ccre:b94e09809d01d4a8cd544ece8d93623f0a5ddb6dc99b6e1581f76c57ffad8ce7 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `eval-ccre`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `211c0e43c5852e5876ea4e82f2cba4d12ddb1ed450a82edf8cde6a682b911638`

## Summary from “Agent brief”

The rule-engine user needs to evaluate account-attribute tuples row by row against an evaluation group. A row matches only when every condition in the group matches that same row; produce a result for each row. The agreed example grammar includes `balance > 100` conjoined with `status = active`. Keep the group evaluation and results tied to input rows. The pinned acceptance criteria also require Maven tests and functional tests based on a rule grammar. This specification does not define a UI, a new persistence model, broader operators, or invalid-input behavior.

## Actors

The rule-engine user supplies the tuples and evaluation group and consumes the row-wise results. No other actor or administrative authority is established by the Story.

## User scenarios

### S1 — Evaluate account tuples against a condition group

**Priority:** P1
**Actor:** Rule-engine user
**Context:** The user has account-attribute tuples and an evaluation group using the agreed example conditions.

- **Given** account-attribute tuples including one row with balance greater than 100 and active status and another row that does not satisfy both conditions, together with the group `balance > 100 AND status = active`
  **When** the user evaluates the group
  **Then** the engine produces a result for each input row, and a row matches only if both conditions hold for that same row; conditions are not combined across different rows.

### S2 — Additional situations

**Priority:** P2

Not applicable: the pinned Story and recorded clarification describe one row-wise evaluation situation; no separate user flow is established.

## Failure and empty states

- **Empty:** No tuple rows are supplied; behavior is unspecified by the Story.
- **Failure:** No dependency or failure behavior is specified by the Story.
- **Partial:** No partial-processing behavior is specified by the Story.

## Permissions

Not applicable: the Story specifies evaluation behavior for a rule-engine user and establishes no permission model or privileged operation.

## Boundary conditions

No limits, sizes, counts, or timeouts are specified by the Story. Behavior for an empty tuple collection is unspecified.

## Requirements

- An evaluation group MUST evaluate each input row independently. A row matches only when every condition in the group is true for that same row; conditions from different rows MUST NOT be combined. *(S1)* [EVAL-CCRE:REQ-001]
    For any: a row with balance `b` and status `s`
    Rule: rowMatches == (b > 100 AND s == "active")
- The evaluation input MUST support account-attribute tuples containing balance and status, and evaluation MUST produce a corresponding match result for every input row. *(S1)* [EVAL-CCRE:REQ-002]
    For any: an input collection with `n` rows
    Rule: numberOfResults == n
- The rule grammar MUST support the confirmed example `balance > 100 AND status = active`, with the comparison and conjunction applied to each row as specified above. The rule grammar MUST be covered by Maven tests and functional tests. [scope:SRI-e2761826092c] *(S1)* [EVAL-CCRE:REQ-003]

- Maven tests and functional tests MUST exercise the example rule grammar and verify row-wise results, including a row that satisfies both conditions and a row that does not. *(S1)* [EVAL-CCRE:AC-001]

## Non-functional requirements

None: the pinned Story and recorded clarification specify no non-functional requirement.

## Assumptions

The tuple is treated as one account record with balance and status fields, and the evaluation result is associated with each input row. The Story does not define names or types for any other tuple fields. An empty input collection and invalid rule or tuple behavior remain unspecified.

## Out of scope

This change does not define a user interface, rule persistence or authoring workflow, operators beyond the confirmed example grammar, cross-row aggregation, or behavior for empty input and invalid rules or tuples.

> Exact source expansion: `sfref:v1:story:eval-ccre:b94e09809d01d4a8cd544ece8d93623f0a5ddb6dc99b6e1581f76c57ffad8ce7`. Use `singularity-flow show sfref:v1:story:eval-ccre:b94e09809d01d4a8cd544ece8d93623f0a5ddb6dc99b6e1581f76c57ffad8ce7 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should the new row-wise evaluation fit the existing endpoints? _(version 1)_
  - **Answer:** Add a dedicated endpoint accepting one existing rule and multiple rows (recommended proposal); preserve current endpoints unchanged.
- **Q-002:** The current API models data as JSON objects. What should each row look like? _(version 1)_
  - **Answer:** A JSON object per row with named attributes; identify each row by its position (recommended proposal).
<!-- singularity-flow:planning-clarifications:end -->

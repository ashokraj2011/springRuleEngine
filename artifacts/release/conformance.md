<!-- singularity-flow:record-document sha256:8cae306c08368df82fe55accdc82f7b9a121bd5c667f319061679364e0adb75d -->
# Release conformance — eval-ccre

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `EVAL-CCRE:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-cd406ec1a94c6ab98b8f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `EVAL-CCRE:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-cd406ec1a94c6ab98b8f`: passed); source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/RowEvaluationRequest.java`, `src/main/java/com/ruleengine/model/RowEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `EVAL-CCRE:REQ-003` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-cd406ec1a94c6ab98b8f`: passed); source no source path | matched |
| `EVAL-CCRE:AC-001` | com.ruleengine.RuleEngineApiTest#evaluatesEachRowIndependentlyAndPreservesInputOrder, run `TA-cd406ec1a94c6ab98b8f`: passed; source no source path | matched |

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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=776866a9b3e1058a2628e153054bfdaf5a87fc911108175513e031d35bbeae04 status=captured projection=approved-summary representation-sha256=sha256:6494bc76e9b8adfe59b1d93a08707de8ba771e222312b28a62a7774c36e3ced5 brief-sha256=f8a45209bc7c98624b3f5d00cc8391716368c7e876b1467cc8f5aa05232969c5 expansion=sfref:v1:story:eval-ccre:b94e09809d01d4a8cd544ece8d93623f0a5ddb6dc99b6e1581f76c57ffad8ce7 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `eval-ccre`
- Producer: `specification` generation 1
- Consumer: `release`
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

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should the new row-wise evaluation fit the existing endpoints? _(version 1)_
  - **Answer:** Add a dedicated endpoint accepting one existing rule and multiple rows (recommended proposal); preserve current endpoints unchanged.
- **Q-002:** The current API models data as JSON objects. What should each row look like? _(version 1)_
  - **Answer:** A JSON object per row with named attributes; identify each row by its position (recommended proposal).
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:eval-ccre:b94e09809d01d4a8cd544ece8d93623f0a5ddb6dc99b6e1581f76c57ffad8ce7`. Use `singularity-flow show sfref:v1:story:eval-ccre:b94e09809d01d4a8cd544ece8d93623f0a5ddb6dc99b6e1581f76c57ffad8ce7 --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=72882f73d9fe12e2180bf0054c33ae5b76d5fb5c66942024adc45f41561d89a6 status=captured projection=approved-summary representation-sha256=sha256:2da8e2030eded00a3043c663c3c04e3da7a79de4b8d52a3808b3169c33116b7c brief-sha256=e70de79437257ea304f25eee7260ee7cd18c0189af017e23d36c29c101dbc877 expansion=sfref:v1:story:eval-ccre:ac773ba7e4b69b878c9b50edbef0b0600930e9ecec1c115f32331a5160158ca5 -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `eval-ccre`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `72882f73d9fe12e2180bf0054c33ae5b76d5fb5c66942024adc45f41561d89a6`

## Summary from “Agent brief”

Add a dedicated row-evaluation REST endpoint that accepts one existing `RuleDefinition` and an ordered list of JSON-object rows, then evaluates the rule independently against each row using the existing evaluator. Return one `EvaluationResponse` per input row in the same order, preserving the existing single and multi-rule endpoints. Verify the API with Maven/Spring MockMvc functional tests, especially same-row conjunction and one-result-per-row behavior. Main risks are changing existing endpoint behavior accidentally or associating results with the wrong input position.

## Test strategy

Run `mvn test` with Maven Surefire, including focused MockMvc functional coverage in the existing API test class. The tests will exercise the example `ALL` group over multiple named-object rows, assert per-row match values and positional result order, and include rows that separately satisfy different conditions to prove the conditions are not combined across rows. The test-only grammar clause uses the same approved rule representation; existing endpoints remain protected by the suite.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVAL-CCRE:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven functional test exercises the example conjunction and asserts a match and a non-match among row-aligned results. |
| `EVAL-CCRE:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each result is evaluated against its own row; a pair of rows that separately satisfy different conditions both remain non-matching. |
| `EVAL-CCRE:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/RowEvaluationRequest.java`, `src/main/java/com/ruleengine/model/RowEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The endpoint returns one result per JSON-object row in the same order as the request. |
| `EVAL-CCRE:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | The functional test uses the supported `ALL`/`AND`, `GT`, and `EQUALS` rule representation for the approved example. |

## Risks and rollback

The new route must not alter existing ad-hoc or multi-rule evaluation contracts; existing API tests and route-level assertions detect regressions. Independent row evaluation must not combine field values across rows; the cross-row non-match test detects that error. Ordered results must remain aligned to input rows; the API test asserts the output order. Rollback is limited to removing the dedicated route and its row request/response and service/evaluator additions; existing endpoints and models remain unchanged.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should the new row-wise evaluation fit the existing endpoints? _(version 1)_
  - **Answer:** Add a dedicated endpoint accepting one existing rule and multiple rows (recommended proposal); preserve current endpoints unchanged.
- **Q-002:** The current API models data as JSON objects. What should each row look like? _(version 1)_
  - **Answer:** A JSON object per row with named attributes; identify each row by its position (recommended proposal).
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:eval-ccre:ac773ba7e4b69b878c9b50edbef0b0600930e9ecec1c115f32331a5160158ca5`. Use `singularity-flow show sfref:v1:story:eval-ccre:ac773ba7e4b69b878c9b50edbef0b0600930e9ecec1c115f32331a5160158ca5 --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=3d73cb627e7f890d1705cbece43cb08e33550ea88cd713d2da0c3e384284bd9a status=captured projection=full representation-sha256=sha256:b83cf7068f83fd389bc7d6962d3ddcbcbe1d69bc6c40a50f40db66f14ac31292 expansion=sfref:v1:story:eval-ccre:da84a66aa18d6e5d3434174593fb96064b80b1938f28805cea4dbb71bb1c0634 -->

# eval-ccre — Implementation Summary

## Agent brief

Added `POST /api/evaluate/rows`, accepting one existing rule and ordered JSON-object rows, and returning one existing evaluation result per row. The implementation delegates each row to the established evaluator, preserving current endpoints and the existing rule grammar. Maven tests cover the API contract and three seeded property checks.

## Changed components and decisions

| Path | Change and rationale |
|---|---|
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Added `evaluateRows`, evaluating each row independently and preserving input order; tagged for `EVAL-CCRE:REQ-001` and `EVAL-CCRE:REQ-002`. |
| `src/main/java/com/ruleengine/service/RuleService.java` | Added delegation from the new row request to the evaluator. |
| `src/main/java/com/ruleengine/api/RuleController.java` | Exposed the new dedicated `/api/evaluate/rows` endpoint without changing existing routes. |
| `src/main/java/com/ruleengine/model/RowEvaluationRequest.java` | Added a validated request carrying one rule and a list of named-object rows. |
| `src/main/java/com/ruleengine/model/RowEvaluationResponse.java` | Added a response carrying ordered `EvaluationResponse` values. |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Added the acceptance-mapped API test and seeded property checks for per-row evaluation, cardinality/order, and the approved example grammar. |

The implementation reuses `RuleDefinition`, its existing `ALL` condition group, and the existing comparison operators. The endpoint path follows the approved dedicated-endpoint choice; result-list position identifies the corresponding input row. Existing endpoints and their contracts remain unchanged.

## Tests and operational notes

`mvn test` (cwd: repository root) passed: 9 tests, 0 failures, 0 errors, 0 skipped. The new MockMvc acceptance test verifies matching and non-matching rows, same-row conjunction, and positional result identity. Three fixed-seed JUnit loops exercise the planned correctness properties with 200 inputs each. `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` compiled two deterministic rules and reported the example-grammar clause ambiguous; its displayed template was not runnable and was not executed. No new configuration or rollout steps are required.

## Learnings to carry forward

None.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should the new row-wise evaluation fit the existing endpoints? _(version 1)_
  - **Answer:** Add a dedicated endpoint accepting one existing rule and multiple rows (recommended proposal); preserve current endpoints unchanged.
- **Q-002:** The current API models data as JSON objects. What should each row look like? _(version 1)_
  - **Answer:** A JSON object per row with named attributes; identify each row by its position (recommended proposal).
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:eval-ccre:da84a66aa18d6e5d3434174593fb96064b80b1938f28805cea4dbb71bb1c0634`. Use `singularity-flow show sfref:v1:story:eval-ccre:da84a66aa18d6e5d3434174593fb96064b80b1938f28805cea4dbb71bb1c0634 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

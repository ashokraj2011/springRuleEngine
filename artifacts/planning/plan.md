# Implementation plan — evaluation-groups-2

## Agent brief

Extend the existing `POST /api/evaluate` contract without removing legacy map evaluation. Add a grouped request shape containing a namespace/entity JSON array and explicitly configured grouping-key names, return ordered grouped results with key metadata and a boolean match, and validate malformed or incomplete grouped input before evaluation. Keep the supported grammar to field comparisons joined by `AND`. Implement the grouping boundary in the existing rule-evaluation service/engine, then prove it through the existing Maven/Surefire MockMvc suite, including exact threshold and status outcomes, ordering/determinism, empty input, and invalid-input rejection.

## Approach

1. Extend the existing request/response models so legacy `data: Map<String,Object>` requests continue to work while grouped requests can carry an array of row maps, configured grouping keys, and ordered grouped result records.
2. Add a grouped evaluation method at the `RuleService`/`RuleEvaluator` boundary. Validate the array, configured keys, referenced fields, and supported comparison grammar before evaluating; preserve row order and copy configured key values into each result's metadata.
3. Keep rule comparison and validation behavior in existing engine helpers (`RuleValidator`, `ValueComparator`, and `FieldResolver`) where possible rather than duplicating comparison logic. Return the repository's existing validation error shape through `GlobalExceptionHandler`.
4. Add focused API-level functional tests in the current MockMvc test class and run `mvn test`. Tests will cover `balance > 100` with `status == active`, the exact balance boundary, inactive status, multiple groups/order, deterministic repeated evaluation, empty arrays, malformed input, missing keys/fields, and wrong types.

This approach preserves the existing REST entry point and legacy response fields while placing grouped behavior behind an explicit request shape. No persistence, migration, configuration, or new external dependency is required.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/EvaluationRequest.java` | Represent the backward-compatible grouped request fields while retaining legacy map input and validation. | `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-003` |
| `src/main/java/com/ruleengine/model/EvaluationResponse.java` | Carry ordered grouped result records as an optional response component without changing legacy response fields. | `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-002` |
| `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java` | Define one boolean result plus configured grouping-key metadata for a row. | `EVALUATION-GROUPS-2:REQ-001` |
| `src/main/java/com/ruleengine/api/RuleController.java` | Continue routing grouped and legacy requests through the existing `/api/evaluate` endpoint. | `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-003` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Dispatch grouped requests to the grouped evaluator while retaining the legacy path. | `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-002` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate rows in input order, reuse existing comparison logic, and enforce grouped validation/determinism. | `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-002`, `EVALUATION-GROUPS-2:REQ-003` |
| `src/main/java/com/ruleengine/engine/RuleValidator.java` | Validate the supported comparison-and-`AND` grammar and required referenced fields. | `EVALUATION-GROUPS-2:REQ-003` |
| `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | Ensure grouped validation failures use the existing clear HTTP error response. | `EVALUATION-GROUPS-2:REQ-003` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add Maven/Surefire functional coverage for grouped evaluation and all specified boundaries. | `EVALUATION-GROUPS-2:AC-001` |

## Sequencing

1. Define grouped request/result model fields and validation while preserving the current legacy JSON contract.
2. Add grouped service dispatch and evaluator logic using existing rule validation, field resolution, and comparison helpers.
3. Confirm controller and exception-handler behavior for valid, empty, malformed, missing-field, and wrong-type requests.
4. Add/adjust MockMvc functional tests, then run the full Maven test suite. The test step unblocks implementation sign-off only when each approved clause has a passing test witness.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVALUATION-GROUPS-2:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven/Surefire functional tests exercise valid grouped rows, empty input, invalid input, and the supported comparison grammar. |
| `EVALUATION-GROUPS-2:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A grouped request returns one boolean result per input row with every configured grouping key retained in metadata. |
| `EVALUATION-GROUPS-2:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Results preserve input order and two identical requests produce equal ordered results. |
| `EVALUATION-GROUPS-2:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Empty arrays return empty results; malformed JSON, missing keys/fields, and wrong types return clear validation failures. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `EVALUATION-GROUPS-2:REQ-001` | property | finite JSON arrays of rows with configured string keys and supported typed comparisons | `RuleEvaluator.evaluateGrouped` | Each output row contains the configured key metadata, and its boolean equals the conjunction of the supported comparisons for the corresponding input row. |
| P2 | `EVALUATION-GROUPS-2:REQ-002` | property | any valid grouped request and a byte-identical repeated request | `RuleEvaluator.evaluateGrouped` | Output index `i` corresponds to input index `i`, and repeated evaluations return equal ordered results. |
| P3 | `EVALUATION-GROUPS-2:REQ-003` | property | malformed JSON, empty arrays, missing keys/fields, and wrong field types | `RuleEvaluator.evaluateGrouped` | Invalid grouped input is rejected without a success result; a valid empty array returns an empty result. |
| P4 | `EVALUATION-GROUPS-2:AC-001` | example: the approved criterion is an executable functional-test obligation rather than a universal data invariant | representative valid, empty, and invalid grouped requests | `RuleEngineApiTest` | Maven/Surefire records passing tests for the supported grammar and observable grouped outcomes. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateGrouped"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `EVALUATION-GROUPS-2:AC-001` | grouped-functional-tests | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

None: no manifest, lockfile, CI, runtime configuration, documentation, or retained evidence file is required by this plan.

## Constitution articles

None: this Story pinned no constitution.

## Prior lessons addressed

- **K-1a198fdd56d5:** The planned grouped functional tests include the exact balance boundary (`100` fails, `101` with active status passes) and the inactive-status failure, so strict numeric predicate behavior is not covered only by a happy path.
- **K-001fd56e5fca:** Does not apply because this plan does not change `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` or its `parseString` method.

## Risks and rollback

- **Risk:** Changing request/response model types could break existing legacy clients. Detect it with the existing API tests and retain legacy map fields/serialization; rollback by reverting only the grouped model and dispatch additions while leaving the prior evaluation path intact.
- **Risk:** Grouped validation could diverge from existing rule validation or comparison semantics. Detect it with shared helper usage plus boundary and grammar tests; rollback the grouped dispatch/evaluator method without altering existing helpers.
- **Risk:** A malformed grouped request could be mistaken for a legacy request. Detect it with explicit request-shape validation and invalid-input tests; rollback by disabling grouped dispatch while preserving legacy `/api/evaluate`.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=315929b586f1ae6eecd5c3858cd251e6bbc73c746974ab3c68acc6ae7538eeed status=captured projection=approved-summary representation-sha256=sha256:44439998bae516c19b230bb952909f75d1b1c4e0ef80195099505a593f007fe2 brief-sha256=44439998bae516c19b230bb952909f75d1b1c4e0ef80195099505a593f007fe2 expansion=sfref:v1:story:evaluation-groups-2:cdd032c1f381215e8d7f01a18ba4f17045f68d91ac02eff1f0740eb154acabbd -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-2`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `315929b586f1ae6eecd5c3858cd251e6bbc73c746974ab3c68acc6ae7538eeed`

## Summary from “Agent brief”

Add evaluation-group rule evaluation for namespace/entity data supplied as a JSON array. A rule author configures the grouping keys for each request; the evaluator evaluates each row/group against field comparisons joined by `AND`, returns a boolean while preserving grouping keys as metadata, and preserves input order. Malformed input and missing or incorrectly typed fields are rejected with clear validation errors; an empty array returns an empty result. The initial grammar excludes `OR`, nested expressions, and additional operators. Maven tests and functional tests derived from the rule grammar are required.

## Actors

- **Rule author:** defines the namespace/entity, grouping-key names, and supported comparison expressions.
- **Evaluator:** supplies a JSON array and invokes evaluation; the evaluator receives ordered boolean results with grouping metadata or a validation error.

## User scenarios

### S1 — Evaluate accounts row-wise within configured customer groups

**Priority:** P1
**Actor:** Evaluator
**Context:** A namespace contains account rows with customer ID, account number, balance, and status; the request explicitly configures customer ID and account number as grouping keys.

- **Given** a valid JSON array and a rule requiring `balance > 100` and `status == active`
  **When** the evaluator evaluates the namespace using the configured keys
  **Then** each input row/group has a deterministic boolean result and the configured key values are retained as metadata.

- **Given** multiple groups and rows in a valid input array
  **When** the evaluator evaluates the array
  **Then** results are emitted in the same order as the input rows.

### S2 — Reject invalid input and handle an empty namespace

**Priority:** P1
**Actor:** Evaluator
**Context:** The evaluator supplies either an empty array or input that cannot satisfy the evaluation contract.

- **Given** an empty JSON array
  **When** the evaluator evaluates it
  **Then** the result is an empty array.

- **Given** malformed JSON, a missing grouping key or rule field, or a field with the wrong type
  **When** the evaluator evaluates the request
  **Then** evaluation is rejected with a clear validation error and no success-shaped result is returned.

## Failure and empty states

- **Empty:** A valid empty input array produces an empty result array.
- **Failure:** Malformed JSON, missing configured keys or required rule fields, and wrong field types are rejected with a clear validation error.
- **Partial:** Not applicable: evaluation is a row-wise operation and the contract does not define partial success for an invalid request.

## Permissions

Not applicable: the pinned request specifies no authorization roles or access-control behavior.

## Boundary conditions

- The input is a JSON array for one namespace/entity. An empty array is valid and returns an empty array.
- Grouping keys are explicitly configured per request and may have different names in different namespaces.
- Every configured grouping key and every field referenced by a rule must be present with the expected type. Missing or incorrectly typed values cause validation failure.
- The initial grammar supports field comparisons joined by `AND`; `OR`, nested expressions, and additional operators are out of scope.
- No performance, size, timeout, or concurrency limit is specified by the request.

## Requirements

- Evaluation accepts a namespace/entity JSON array and explicitly configured grouping keys, evaluates each row/group against the rule, and returns a boolean result while retaining the grouping-key values as metadata. *(S1)* [EVALUATION-GROUPS-2:REQ-001]
    For any: valid input row with all configured grouping keys and referenced fields present and correctly typed
    Rule: result.metadata contains each configured grouping-key value and result.boolean is true if and only if every supported comparison matches

- The evaluation contract preserves the input row order and produces deterministic results for the same input, grouping configuration, and rule. *(S1)* [EVALUATION-GROUPS-2:REQ-002]
    For any: two evaluations with identical valid input, configuration, and rule
    Rule: their ordered result arrays are equal and result[i] corresponds to input row i

- Evaluation rejects malformed JSON, missing grouping keys or referenced fields, and wrong field types with a clear validation error; a valid empty input array returns an empty result. *(S2)* [EVALUATION-GROUPS-2:REQ-003]

- Maven tests and functional tests exercise the supported rule grammar and the observable grouped-evaluation outcomes, including valid, empty, and invalid-input cases. *(S1, S2)* [EVALUATION-GROUPS-2:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

- Determinism and input-order preservation are functional constraints covered by `EVALUATION-GROUPS-2:REQ-002`; no separate latency, throughput, availability, accessibility, privacy, or retention target is specified.

## Assumptions

- The rule grammar can represent field comparisons such as `balance > 100` and `status == active`, and can combine those comparisons with `AND`.
- The implementation exposes a testable evaluation entry point, but this specification does not prescribe whether it is a library, API, CLI, or other interface.

## Out of scope

- Inferring grouping keys from data rather than receiving them explicitly.
- `OR`, nested expressions, and operators beyond the initial field-comparison grammar.
- Partial success for a request containing invalid rows or invalid structure.
- Any performance target, persistence model, user interface, authorization model, or data migration behavior.

> Exact source expansion: `sfref:v1:story:evaluation-groups-2:cdd032c1f381215e8d7f01a18ba4f17045f68d91ac02eff1f0740eb154acabbd`. Use `singularity-flow show sfref:v1:story:evaluation-groups-2:cdd032c1f381215e8d7f01a18ba4f17045f68d91ac02eff1f0740eb154acabbd --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing interface should the implementation plan target for grouped evaluation? The repository currently exposes `/api/evaluate` for one rule and `/api/evaluate/batch` for multiple rules over a map. Extending an existing endpoint is the least disruptive option; a new endpoint or library-only surface would be a different contract. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

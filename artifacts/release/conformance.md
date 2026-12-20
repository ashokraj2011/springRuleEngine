<!-- singularity-flow:record-document sha256:b55afb72c9d1432f6ad607c82611261e72750d0dd049a36d34d24423c3c6fcba -->
# Release conformance — evaluation-groups-2

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `EVALUATION-GROUPS-2:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-60eefab0b8d70ee8e38f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java` | matched |
| `EVALUATION-GROUPS-2:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-60eefab0b8d70ee8e38f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `EVALUATION-GROUPS-2:REQ-003` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-60eefab0b8d70ee8e38f`: passed); source `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java` | matched |
| `EVALUATION-GROUPS-2:AC-001` | com.ruleengine.RuleEngineApiTest#groupedEvaluationPreservesMetadataOrderAndGrammarResults, run `TA-60eefab0b8d70ee8e38f`: passed; source no source path | matched |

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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=a220c63ddf3b497b13703266beb3d205cadd0e779fb36b7e5d799bae795b9597 status=captured projection=approved-summary representation-sha256=sha256:72ea3af990822d8e1e43a8bab7bde4935f2a05d8615b066419acc944214c71cc brief-sha256=4a997ecb365c465c0ba2802ed3bdc497a00ea0f84d233cf6f5c084d6d0423547 expansion=sfref:v1:story:evaluation-groups-2:cdd032c1f381215e8d7f01a18ba4f17045f68d91ac02eff1f0740eb154acabbd -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-2`
- Producer: `specification` generation 1
- Consumer: `release`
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

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing interface should the implementation plan target for grouped evaluation? The repository currently exposes `/api/evaluate` for one rule and `/api/evaluate/batch` for multiple rules over a map. Extending an existing endpoint is the least disruptive option; a new endpoint or library-only surface would be a different contract. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:evaluation-groups-2:cdd032c1f381215e8d7f01a18ba4f17045f68d91ac02eff1f0740eb154acabbd`. Use `singularity-flow show sfref:v1:story:evaluation-groups-2:cdd032c1f381215e8d7f01a18ba4f17045f68d91ac02eff1f0740eb154acabbd --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=3ca5f5a18eea8acc2586206f0cd465286d408e932d206cdd2a4b77a780ecc8ac status=captured projection=approved-summary representation-sha256=sha256:2854e6aea27ad033b9b89401de519501c292b7973cc1e8d81ebc352949ed93e7 brief-sha256=420dc4eb3b055e9b4729a4c0ceec2bd7f4d9961d30099c34f80b0eb4d7ec6431 expansion=sfref:v1:story:evaluation-groups-2:ee2c058d098ec7b0de65c99b6c866134b39aa132b228b32956e13e06527b812c -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-2`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `3ca5f5a18eea8acc2586206f0cd465286d408e932d206cdd2a4b77a780ecc8ac`

## Summary from “Agent brief”

Extend the existing `POST /api/evaluate` contract without removing legacy map evaluation. Add a grouped request shape containing a namespace/entity JSON array and explicitly configured grouping-key names, return ordered grouped results with key metadata and a boolean match, and validate malformed or incomplete grouped input before evaluation. Keep the supported grammar to field comparisons joined by `AND`. Implement the grouping boundary in the existing rule-evaluation service/engine, then prove it through the existing Maven/Surefire MockMvc suite, including exact threshold and status outcomes, ordering/determinism, empty input, and invalid-input rejection.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVALUATION-GROUPS-2:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven/Surefire functional tests exercise valid grouped rows, empty input, invalid input, and the supported comparison grammar. |
| `EVALUATION-GROUPS-2:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A grouped request returns one boolean result per input row with every configured grouping key retained in metadata. |
| `EVALUATION-GROUPS-2:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Results preserve input order and two identical requests produce equal ordered results. |
| `EVALUATION-GROUPS-2:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Empty arrays return empty results; malformed JSON, missing keys/fields, and wrong types return clear validation failures. |

## Risks and rollback

- **Risk:** Changing request/response model types could break existing legacy clients. Detect it with the existing API tests and retain legacy map fields/serialization; rollback by reverting only the grouped model and dispatch additions while leaving the prior evaluation path intact.
- **Risk:** Grouped validation could diverge from existing rule validation or comparison semantics. Detect it with shared helper usage plus boundary and grammar tests; rollback the grouped dispatch/evaluator method without altering existing helpers.
- **Risk:** A malformed grouped request could be mistaken for a legacy request. Detect it with explicit request-shape validation and invalid-input tests; rollback by disabling grouped dispatch while preserving legacy `/api/evaluate`.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing interface should the implementation plan target for grouped evaluation? The repository currently exposes `/api/evaluate` for one rule and `/api/evaluate/batch` for multiple rules over a map. Extending an existing endpoint is the least disruptive option; a new endpoint or library-only surface would be a different contract. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:evaluation-groups-2:ee2c058d098ec7b0de65c99b6c866134b39aa132b228b32956e13e06527b812c`. Use `singularity-flow show sfref:v1:story:evaluation-groups-2:ee2c058d098ec7b0de65c99b6c866134b39aa132b228b32956e13e06527b812c --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=2611fbadeda1c8bf609b83684ec112da397cea3595d21806eb58420652a91a6e status=captured projection=full representation-sha256=sha256:b39bca541be99aee5ef2c9c17ca4db4ac1634b9b672310757e69241595954052 expansion=sfref:v1:story:evaluation-groups-2:305dfcec1bab38f28d1d5f8024967d3d89d0686067250f97e48badfb7d3f5fd6 -->

# evaluation-groups-2 — Implementation Summary

## Agent brief

Extended the existing `/api/evaluate` contract with grouped JSON-array evaluation while preserving legacy map requests. Grouped rows are validated, evaluated in input order, and returned with configured key metadata and boolean results. Maven/Surefire passed 11 tests, including seeded property checks; no new dependency or configuration change was required.

## Changed components and decisions

- `src/main/java/com/ruleengine/model/EvaluationRequest.java` accepts legacy object data or grouped row arrays and carries grouping keys for `EVALUATION-GROUPS-2:REQ-001` and `EVALUATION-GROUPS-2:REQ-003`.
- `src/main/java/com/ruleengine/model/GroupedEvaluationResult.java` defines boolean grouped results with key metadata for `EVALUATION-GROUPS-2:REQ-001`.
- `src/main/java/com/ruleengine/model/EvaluationResponse.java` adds optional grouped results while preserving legacy response construction for `EVALUATION-GROUPS-2:REQ-001` and `EVALUATION-GROUPS-2:REQ-002`.
- `src/main/java/com/ruleengine/service/RuleService.java` dispatches grouped requests and rejects invalid legacy data shapes for `EVALUATION-GROUPS-2:REQ-001` and `EVALUATION-GROUPS-2:REQ-003`.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java` adds grouped validation/evaluation, supports only AND (`ALL`) grouped conditions, preserves ordering, and emits deterministic results for `EVALUATION-GROUPS-2:REQ-001`, `EVALUATION-GROUPS-2:REQ-002`, and `EVALUATION-GROUPS-2:REQ-003`.
- `src/main/java/com/ruleengine/engine/RuleValidator.java` retains the shared rule-validation boundary used before grouped evaluation for `EVALUATION-GROUPS-2:REQ-003`.
- `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` exposes grouped validation failures through the existing clear HTTP error response for `EVALUATION-GROUPS-2:REQ-003`.
- `src/test/java/com/ruleengine/RuleEngineApiTest.java` covers grouped grammar outcomes, exact threshold/status boundaries, metadata/order, empty input, invalid input, and seeded property checks for all approved clauses and `EVALUATION-GROUPS-2:AC-001`.
- The plan did not prescribe a separate response type, so grouped results are optional `groupedResults` on the existing `EvaluationResponse`; legacy clients retain their prior fields.

## Tests and operational notes

`mvn test` passed from the repository root with 11 tests, 0 failures, 0 errors, and 0 skipped. The grouped request uses `data` as an array of objects plus `groupingKeys`; legacy requests continue using `data` as an object. No migration, persistence, rollout flag, or new dependency is required.

## Learnings to carry forward

None.

## Code lessons addressed

- When changing a strict numeric predicate, test the exact boundary and both predicate outcomes; grouped API tests cover balance 100, balance 101 with active status, and inactive status.
- When grouped data references a missing candidate field, validate it before evaluation; grouped validation rejects missing grouping keys and referenced fields.
- The changed evaluator path is exercised by both grouped API tests and seeded property checks; the verified Maven run reached all 11 tests successfully.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing interface should the implementation plan target for grouped evaluation? The repository currently exposes `/api/evaluate` for one rule and `/api/evaluate/batch` for multiple rules over a map. Extending an existing endpoint is the least disruptive option; a new endpoint or library-only surface would be a different contract. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:evaluation-groups-2:305dfcec1bab38f28d1d5f8024967d3d89d0686067250f97e48badfb7d3f5fd6`. Use `singularity-flow show sfref:v1:story:evaluation-groups-2:305dfcec1bab38f28d1d5f8024967d3d89d0686067250f97e48badfb7d3f5fd6 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

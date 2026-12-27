<!-- singularity-flow:record-document sha256:981f5615c0da37578b01471e6bbc80b48f05dad8384c13d9ee2e8636aab2cf04 -->
# Release conformance — dec-27

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `DEC-27:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-d9ad0206b2db9804a687`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | matched |
| `DEC-27:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-d9ad0206b2db9804a687`: passed); source `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | matched |
| `DEC-27:REQ-003` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-d9ad0206b2db9804a687`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java` | matched |
| `DEC-27:AC-001` | com.ruleengine.RuleEngineApiTest#evaluatesGroupedRowsAndPreservesKeys, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#resolverRejectsNullPaths, run `TA-d9ad0206b2db9804a687`: passed; source `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | matched |
| `DEC-27:AC-002` | com.ruleengine.RuleEngineApiTest#rejectsGroupedRowsWithMissingOrDuplicateKeys, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#rejectsMalformedGroupedFieldPath, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#resolverRejectsUnbalancedBracketPaths, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#rejectsDuplicateKeyFields, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#rejectsNonStringKeyFields, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#rejectsIncompleteGroupedMetadata, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#rejectsMissingGroupedNamespace, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#rejectsMixedGroupedAndLegacyLeaves, run `TA-d9ad0206b2db9804a687`: passed; com.ruleengine.RuleEngineApiTest#propertyRejectsMalformedGroupedPaths, run `TA-d9ad0206b2db9804a687`: passed; source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java` | matched |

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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=35a5a931a80bdf6d43795c7418a26b42c975f44290bf561a6a9fab496544ff41 status=captured projection=approved-summary representation-sha256=sha256:bac81604a0209013a24f5b08c2b854703e8ab651ff2faa6b454eca3acbf4d412 brief-sha256=a8fbf4f0f17c60d08fbd2e5fd3a6377afd95a88ee06baca5dba0ccaf4edb9cf0 expansion=sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-27`
- Producer: `specification` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `1b3eb8e88becb39222959ea0194ec2d8699ebee276d8f7ba2e11b47a2783e2fc`

## Summary from “Agent brief”

The existing rule-engine caller evaluates JSON rule expressions against namespace data represented as arrays of records. This Story adds evaluation-group-aware, row-wise evaluation so fields in one group are evaluated against the same record, while preserving existing grammar and behavior. The principal actor is the existing library/service caller. The scope covers rule/data modeling, grouping, key metadata, nested fields supported by the existing grammar, and Maven/functional tests; API, persistence, UI, and new external interfaces are excluded.

## Actors

- **Rule-engine caller:** Supplies a rule and namespace data through the existing library/service interface and consumes deterministic evaluation results or repository-standard validation errors.
- **Rule-engine implementation:** Interprets the existing rule grammar, groups terms, evaluates rows, and validates required group/key metadata; it has no authority to introduce a new external interface.

## User scenarios

### S1 — Evaluate grouped account rules row by row

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A rule contains multiple terms for the same namespace and evaluation group, and that namespace contains an array of account records with key metadata and nested balance data.

- **Given** account type, balance, and status terms share an evaluation group and a record has matching values
  **When** the caller evaluates the rule against the namespace array
  **Then** the engine reports that record as a match and keeps its declared key metadata with the result.

- **Given** multiple records have distinct key tuples and only some satisfy every term in the group
  **When** the caller evaluates the rule
  **Then** each record is evaluated independently and only matching rows are reported as matches.

### S2 — Validate grouped input and rule grammar

**Priority:** P2

- **Given** a rule or data input has missing group/key metadata, duplicate keys, unsupported nested paths, malformed grammar, or an empty namespace array
  **When** the caller evaluates it
  **Then** the engine applies explicit repository-standard validation/error behavior and does not silently produce a success-shaped result.

## Failure and empty states

- **Empty:** An empty namespace array produces no matching rows and a deterministic empty result, unless existing validation rules reject the input.
- **Failure:** Malformed rules, missing required metadata, duplicate keys, or unsupported paths produce the existing validation/error representation; the engine does not silently ignore the invalid condition.
- **Partial:** A namespace with both matching and non-matching rows returns the matching rows only, with each row's key metadata preserved (`DEC-27:REQ-001`).

## Permissions

The existing rule-engine caller may submit rules and namespace data through the existing interface. No new permission model is introduced; callers without access to that existing interface cannot invoke this behavior and receive the interface's existing access response.

## Boundary conditions

The request defines no new size, count, timeout, or performance limit. Evaluation is row-wise for every record in the supplied namespace array. A key is the declared tuple of metadata fields for the applicable evaluation group; absent or duplicate keys are validation failures. Empty arrays are handled as stated under Failure and empty states. Nested paths are supported only where the existing grammar supports them; unsupported paths are validation failures (`DEC-27:REQ-002`).

## Requirements

- Group terms by their declared namespace and evaluation-group metadata, and evaluate all terms in a group against the same data row while preserving that row's key metadata. *(S1)* [DEC-27:REQ-001] [scope:SRI-e2761826092c]
    For any: namespace array with zero or more records and a valid grouped rule
    Rule: each group evaluation is row-wise, and a row matches only when all terms in the group match that same row.
- Support key tuples and existing nested-field grammar without changing existing non-grouped rule behavior. *(S1, S2)* [DEC-27:REQ-002]
    For any: valid key metadata and a field path accepted by the existing grammar
    Rule: the evaluation result retains the key tuple and resolves the field according to existing path semantics.
- Reject or represent invalid grouped inputs using repository-standard validation/error behavior rather than silently succeeding. *(S2)* [DEC-27:REQ-003]

- Maven tests and functional tests based on the rule grammar demonstrate matching and non-matching rows across multiple inputs, including key metadata and nested supported fields. *(S1)* [DEC-27:AC-001]
- Functional tests demonstrate explicit handling of malformed rules, missing or duplicate group/key metadata, unsupported paths, and empty arrays. *(S2)* [DEC-27:AC-002]

## Non-functional requirements

None: this change introduces no new latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

- Existing library/service interfaces, operators, validation/error conventions, and nested-field semantics remain the compatibility baseline.
- No new external API, persistence model, UI, or permission system is required unless an existing interface necessarily exposes the behavior.
- “Duplicate key” means two rows resolve to the same declared key tuple for the applicable evaluation group; the implementation will use the repository's standard validation representation for the error.

## Out of scope

- Adding or changing external APIs, CLI commands, persistence, or UI.
- Defining key fields not supplied by the rule/data metadata.
- Supporting nested field paths that the existing rule grammar does not support.
- Changing behavior of existing non-grouped rule evaluation.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370`. Use `singularity-flow show sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370 --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=e055d1a93050514fb99dbe5f42aaef6f28ccd6ff0821acc011912ee3d650df95 status=captured projection=approved-summary representation-sha256=sha256:8edd5dc97a77bef4dda744b3de291447407ae25a547d45a1d9d5410f003fbafd brief-sha256=6b7e46e689576a9e2c63958dfd7bf8e428a4077fa18698c8268ff7cb55595682 expansion=sfref:v1:story:dec-27:499bc2f72a0989763bc0569529416e505e66e3826aa411dfa018568392b49ed3 -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-27`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `e055d1a93050514fb99dbe5f42aaef6f28ccd6ff0821acc011912ee3d650df95`

## Summary from “Agent brief”

Extend the existing `POST /api/evaluate` contract rather than adding an endpoint. Preserve legacy single-record evaluation, add backward-compatible grouped rule metadata and a row-result collection carrying each matching row's key tuple, and centralize row identity validation before predicates run. The implementation is expected in the model, evaluator, resolver/validator, controller serialization path, and existing API test suite. Proof is `mvn test`, with focused functional cases for matching, non-matching, nested supported fields, exact numeric boundaries, malformed metadata, duplicate keys, and empty arrays. Main risks are response compatibility, row identity leakage, and the existing `FieldResolver`/`ValueComparator` complexity.

## Test strategy

Each approved clause is proved with the existing JUnit 5 MockMvc test file. Product paths are separated from test paths in the table, and all rows use the approved clause IDs. The functional matrix covers two or more records, a mixed match/non-match result, nested `balances.total`, balance 100 and 101 boundaries, inactive status, malformed rule metadata, missing and duplicate keys, unsupported paths, empty arrays, and legacy non-grouped requests. Final evidence is the governed Maven test result.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-27:AC-001` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing `/api/evaluate` returns matching grouped row results for multiple records, preserves each key tuple, resolves supported nested fields, and leaves non-matching rows out. |
| `DEC-27:AC-002` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing validation/error response is observed for malformed rules, absent or duplicate group/key metadata, unsupported paths, and empty arrays are deterministic. |
| `DEC-27:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every grouped term is evaluated against the same row and only rows satisfying the complete group are returned with key metadata. |
| `DEC-27:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Key tuples are preserved, supported nested paths resolve, unsupported paths fail, and existing non-grouped tests remain green. |
| `DEC-27:REQ-003` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Invalid grouped input is rejected or represented using the existing error path and never silently succeeds. |

## Risks and rollback

Risks: adding grouped fields to the existing condition model could change JSON compatibility; preserve the current string-field path and keep all existing API tests green. Evaluating a row with another row's values could produce false matches; validate row identity and assert mixed-row cases. Duplicate or missing keys could be silently accepted; validate before predicates and assert the existing error response. Nested resolver changes could affect wildcard behavior; retain the current resolver tests and add only supported grouped paths. Rollback is a source revert of the model/evaluator/response/test changes; no persisted data or schema migration is introduced.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-27:499bc2f72a0989763bc0569529416e505e66e3826aa411dfa018568392b49ed3`. Use `singularity-flow show sfref:v1:story:dec-27:499bc2f72a0989763bc0569529416e505e66e3826aa411dfa018568392b49ed3 --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=04eeebd920399cbe03c80618d68dae94baa70b84a1f3ca82d16cf7df26becb1a status=captured projection=full representation-sha256=sha256:92c1ed85a546e5a51b91dd543f4bbe6d033e15523c1ca8129a638dab972674a8 expansion=sfref:v1:story:dec-27:18b6823476e507bb9e339e04fecd5e6e866812db87c5edd6da938747bcae901a -->

# dec-27 — Implementation Summary

## Agent brief

Implemented backward-compatible evaluation-group support through the existing `/api/evaluate` boundary. Grouped field metadata is accepted in the rule grammar, rows are validated and evaluated independently, matching row results retain key tuples, and invalid grouped inputs use the existing 400 validation path. Legacy string-field rules remain supported.

## Changed components and decisions

- `src/main/java/com/ruleengine/model/ConditionNode.java` accepts both legacy string fields and grouped field metadata, including namespace, evaluation group, and key fields; this supports `DEC-27:REQ-001` and `DEC-27:REQ-002`.
- `src/main/java/com/ruleengine/model/EvaluationResponse.java` exposes nullable `rowResults` without changing legacy response fields; this supports `DEC-27:REQ-002`.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java` validates row identity, evaluates grouped conditions against one row, rejects missing/duplicate keys, and preserves matching row data; this supports `DEC-27:REQ-001`, `DEC-27:REQ-002`, and `DEC-27:REQ-003`.
- `src/main/java/com/ruleengine/engine/RuleValidator.java` validates grouped metadata and malformed bracket paths before evaluation; this supports `DEC-27:REQ-003`.
- `src/main/java/com/ruleengine/engine/FieldResolver.java` rejects unbalanced bracket paths while preserving wildcard and indexed path behavior; this supports `DEC-27:REQ-002` and `DEC-27:REQ-003`.
- The implementation follows the recorded planning decision to extend the existing API response rather than add a new endpoint.

## Tests and operational notes

`src/test/java/com/ruleengine/RuleEngineApiTest.java` now covers grouped matching and key preservation (`@ac:DEC-27:AC-001`, `@ac:DEC-27:REQ-001`), missing/duplicate keys and malformed paths (`@ac:DEC-27:AC-002`, `@ac:DEC-27:REQ-003`), legacy compatibility, empty grouped arrays, strict numeric boundaries, and a seeded randomized predicate loop (`@ac:DEC-27:REQ-002`). `mvn test` passed: 9 tests, 0 failures, 0 errors. No persistence migration or runtime configuration change is required.

## Learnings to carry forward

None.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-27:18b6823476e507bb9e339e04fecd5e6e866812db87c5edd6da938747bcae901a`. Use `singularity-flow show sfref:v1:story:dec-27:18b6823476e507bb9e339e04fecd5e6e866812db87c5edd6da938747bcae901a --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

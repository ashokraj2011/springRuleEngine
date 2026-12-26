# Implementation plan — dec-27

## Agent brief

Extend the existing `POST /api/evaluate` contract rather than adding an endpoint. Preserve legacy single-record evaluation, add backward-compatible grouped rule metadata and a row-result collection carrying each matching row's key tuple, and centralize row identity validation before predicates run. The implementation is expected in the model, evaluator, resolver/validator, controller serialization path, and existing API test suite. Proof is `mvn test`, with focused functional cases for matching, non-matching, nested supported fields, exact numeric boundaries, malformed metadata, duplicate keys, and empty arrays. Main risks are response compatibility, row identity leakage, and the existing `FieldResolver`/`ValueComparator` complexity.

## Approach

1. Extend condition field representation compatibly so the existing string field grammar continues to deserialize while grouped rules can carry namespace, datasource, evaluation-group, and key metadata. Keep the existing operators and non-grouped path semantics unchanged. *(DEC-27:REQ-001, DEC-27:REQ-002)*
2. Add a grouped evaluation path in `RuleEvaluator.evaluate(...)` that detects grouped terms, resolves the namespace array, validates declared key tuples before predicate evaluation, evaluates every group against one row, and emits deterministic row results with preserved key metadata. Keep the current path for rules without group metadata. *(DEC-27:REQ-001, DEC-27:REQ-003)*
3. Extend `EvaluationResponse` serialization with nullable grouped row results so existing clients retain their current fields and grouped callers receive matching rows. Use the existing controller and exception handler for validation failures; do not add persistence, UI, or a new endpoint. *(DEC-27:REQ-002, DEC-27:REQ-003)*
4. Add focused MockMvc functional tests to the existing API test class, then run the full Maven test suite. This approach reuses the current Spring Boot boundary and grammar tests while making row identity and error handling observable. *(DEC-27:AC-001, DEC-27:AC-002)*

## Affected surfaces

The product surface is the existing evaluation request/response path: `RuleController` delegates to `RuleService`, which delegates to `RuleEvaluator`. `ConditionNode` carries the rule grammar, `FieldResolver` resolves nested JSON fields, `RuleValidator` owns validation, and `EvaluationResponse` is the serialized result. The only planned test surface is the existing MockMvc functional test class; `pom.xml` remains unchanged.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ConditionNode.java` | Add backward-compatible field metadata representation for namespace, datasource, evaluation group, and declared key fields while retaining string paths. | `DEC-27:REQ-001`, `DEC-27:REQ-002` |
| `src/main/java/com/ruleengine/model/EvaluationResponse.java` | Add nullable grouped row-result data containing deterministic key metadata and matched-row information without changing legacy fields. | `DEC-27:REQ-002` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Detect grouped rules, validate row identity, evaluate terms against one row, preserve legacy evaluation, and build grouped results. | `DEC-27:REQ-001`, `DEC-27:REQ-003` |
| `src/main/java/com/ruleengine/engine/FieldResolver.java` | Reuse or extend supported nested path resolution for namespace records without silently accepting unsupported paths. | `DEC-27:REQ-002`, `DEC-27:REQ-003` |
| `src/main/java/com/ruleengine/engine/RuleValidator.java` | Validate grouped metadata and reject malformed or incomplete grouped rules through existing validation errors. | `DEC-27:REQ-003` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add API-level functional coverage for grouped matching, boundaries, row identity, invalid inputs, and empty arrays. | `DEC-27:AC-001`, `DEC-27:AC-002` |

## Sequencing

1. Extend model and validation types, preserving legacy JSON deserialization and existing validation behavior.
2. Implement row extraction, key-tuple validation, same-row group evaluation, deterministic result ordering, and response mapping in the evaluator.
3. Exercise the existing controller boundary with grouped JSON rules and data; correct serialization or exception handling issues revealed by tests.
4. Run focused tests while iterating, then `mvn test` as the final repository-declared check. No migration or rollback data step is required because persistence is out of scope.

## Test strategy

Each approved clause is proved with the existing JUnit 5 MockMvc test file. Product paths are separated from test paths in the table, and all rows use the approved clause IDs. The functional matrix covers two or more records, a mixed match/non-match result, nested `balances.total`, balance 100 and 101 boundaries, inactive status, malformed rule metadata, missing and duplicate keys, unsupported paths, empty arrays, and legacy non-grouped requests. Final evidence is the governed Maven test result.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-27:AC-001` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing `/api/evaluate` returns matching grouped row results for multiple records, preserves each key tuple, resolves supported nested fields, and leaves non-matching rows out. |
| `DEC-27:AC-002` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing validation/error response is observed for malformed rules, absent or duplicate group/key metadata, unsupported paths, and empty arrays are deterministic. |
| `DEC-27:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every grouped term is evaluated against the same row and only rows satisfying the complete group are returned with key metadata. |
| `DEC-27:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Key tuples are preserved, supported nested paths resolve, unsupported paths fail, and existing non-grouped tests remain green. |
| `DEC-27:REQ-003` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Invalid grouped input is rejected or represented using the existing error path and never silently succeeds. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `DEC-27:AC-002` | property | grouped rules with valid, missing, duplicate, unsupported, and empty metadata/data cases | `RuleEvaluator.evaluate` | invalid-input-rejection: invalid grouped inputs use the repository validation/error path; empty arrays produce deterministic empty results. |
| P2 | `DEC-27:REQ-001` | property | namespace arrays of zero or more JSON records and valid grouped rules | `RuleEvaluator.evaluate` | invariant: each returned row matches every term in its group against that same row, and no non-matching row is returned. |
| P3 | `DEC-27:REQ-002` | property | valid key tuples and field paths accepted by the existing grammar | `FieldResolver.resolve` | invariant: supported paths resolve according to existing semantics and every grouped result retains the source row's key tuple. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluate"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-27:AC-001` | grouped-row-results | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-27:AC-002` | grouped-input-validation | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

- `pom.xml` — existing Maven test/build configuration; no dependency change is planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Risks: adding grouped fields to the existing condition model could change JSON compatibility; preserve the current string-field path and keep all existing API tests green. Evaluating a row with another row's values could produce false matches; validate row identity and assert mixed-row cases. Duplicate or missing keys could be silently accepted; validate before predicates and assert the existing error response. Nested resolver changes could affect wildcard behavior; retain the current resolver tests and add only supported grouped paths. Rollback is a source revert of the model/evaluator/response/test changes; no persisted data or schema migration is introduced.

## Prior lessons addressed

- **K-54ac100b4307:** The planned grouped evaluator tests include exact numeric threshold cases, including balance 100 failing and balance 101 with active status passing, so arithmetic/predicate mutations are observable.
- **K-f9a688f88036:** Row identity validation is an explicit evaluator step before any grouped predicate evaluation, with mixed-row and duplicate-key tests in `RuleEngineApiTest`.
- **K-1a198fdd56d5:** The functional test matrix covers the strict numeric boundary and both predicate outcomes (matching active, boundary/non-matching, and inactive status).

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=1b3eb8e88becb39222959ea0194ec2d8699ebee276d8f7ba2e11b47a2783e2fc status=captured projection=approved-summary representation-sha256=sha256:5665638eb534f822b905bb2f18403706d6151e9a394a0e170c90454907b718ef brief-sha256=5665638eb534f822b905bb2f18403706d6151e9a394a0e170c90454907b718ef expansion=sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-27`
- Producer: `specification` generation 1
- Consumer: `planning`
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

> Exact source expansion: `sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370`. Use `singularity-flow show sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

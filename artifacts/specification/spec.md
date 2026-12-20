# Specification — evaluation-groups-2

## Agent brief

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

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `EVALUATION-GROUPS-2:REQ-001` | S1 | success |
| `EVALUATION-GROUPS-2:REQ-002` | S1 | success |
| `EVALUATION-GROUPS-2:REQ-003` | S2 | failure |
| `EVALUATION-GROUPS-2:REQ-003` | S2 | empty |
| `EVALUATION-GROUPS-2:AC-001` | S1 | success |
| `EVALUATION-GROUPS-2:AC-001` | S2 | failure |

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

## Executable rules

| Clause | Balance | Status | Expected |
|---|---:|---|---|
| `EVALUATION-GROUPS-2:REQ-001` | 150 | "active" | true |
| `EVALUATION-GROUPS-2:REQ-001` | 80 | "active" | false |
| `EVALUATION-GROUPS-2:REQ-001` | 150 | "inactive" | false |
| `EVALUATION-GROUPS-2:REQ-002` | 150 | "active" | true |

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `EVALUATION-GROUPS-2:REQ-001` | test | - |
| `EVALUATION-GROUPS-2:REQ-002` | test | - |
| `EVALUATION-GROUPS-2:REQ-003` | test | - |
| `EVALUATION-GROUPS-2:AC-001` | test | `EVALUATION-GROUPS-2:AC-001` |

## Non-functional requirements

- Determinism and input-order preservation are functional constraints covered by `EVALUATION-GROUPS-2:REQ-002`; no separate latency, throughput, availability, accessibility, privacy, or retention target is specified.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The rule grammar can represent field comparisons such as `balance > 100` and `status == active`, and can combine those comparisons with `AND`.
- The implementation exposes a testable evaluation entry point, but this specification does not prescribe whether it is a library, API, CLI, or other interface.

## Out of scope

- Inferring grouping keys from data rather than receiving them explicitly.
- `OR`, nested expressions, and operators beyond the initial field-comparison grammar.
- Partial success for a request containing invalid rows or invalid structure.
- Any performance target, persistence model, user interface, authorization model, or data migration behavior.

## Sources

- Pinned Story source: `evaluation-groups-2` (manual request and acceptance criterion).
- Recorded clarification responses for specification generation 1.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing interface should the implementation plan target for grouped evaluation? The repository currently exposes `/api/evaluate` for one rule and `/api/evaluate/batch` for multiple rules over a map. Extending an existing endpoint is the least disruptive option; a new endpoint or library-only surface would be a different contract. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

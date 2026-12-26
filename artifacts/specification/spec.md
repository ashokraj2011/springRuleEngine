# Specification — dec-27

## Agent brief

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

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `DEC-27:REQ-001` | S1 | success |
| `DEC-27:REQ-002` | S1 | boundary |
| `DEC-27:REQ-003` | S2 | failure |
| `DEC-27:AC-001` | S1 | success |
| `DEC-27:AC-002` | S2 | failure |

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

## Executable rules

- `DEC-27:REQ-001`
- `DEC-27:REQ-002`
- `DEC-27:REQ-003`

| all group terms match the row | expected row match |
|---|---|
| true | true |
| false | false |

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-27:REQ-001` | test | - |
| `DEC-27:REQ-002` | test | - |
| `DEC-27:REQ-003` | test | - |
| `DEC-27:AC-001` | test | `DEC-27:AC-001` |
| `DEC-27:AC-002` | test | `DEC-27:AC-002` |

## Non-functional requirements

None: this change introduces no new latency, throughput, availability, accessibility, privacy, or retention target.

## Constitution articles

- None: this Story pinned no constitution.

## Assumptions

- Existing library/service interfaces, operators, validation/error conventions, and nested-field semantics remain the compatibility baseline.
- No new external API, persistence model, UI, or permission system is required unless an existing interface necessarily exposes the behavior.
- “Duplicate key” means two rows resolve to the same declared key tuple for the applicable evaluation group; the implementation will use the repository's standard validation representation for the error.

## Out of scope

- Adding or changing external APIs, CLI commands, persistence, or UI.
- Defining key fields not supplied by the rule/data metadata.
- Supporting nested field paths that the existing rule grammar does not support.
- Changing behavior of existing non-grouped rule evaluation.

## Sources

- No supporting documents; the pinned Story source and recorded clarification responses are the governing evidence.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

# Specification — eval-groups

## Agent brief

This change adds **evaluation group** support to the Spring Rule Engine so rules can evaluate a collection of structured row/tuple objects (such as a customer's `accounts`, where each account object has attributes like `id`, `balance`, and `status`) **row-wise** rather than via independent wildcard projections.

- **Problem:** Existing wildcard paths (`accounts[*].balance`, `accounts[*].status`) project each attribute into a separate list, which cannot express correlated per-row predicates (e.g., an account having *both* `balance > 100` *and* `status == "ACTIVE"` on the same account tuple).
- **Intended outcome:** A `ConditionNode` can declare an evaluation group over a list of map/object rows using dedicated group fields (`group`, `matchMode` in `{ALL, ANY, NONE}`, and `conditions`), evaluating child predicates row-by-row with row-relative field resolution.
- **Principal actors:** Rule Author (defines evaluation-group rules in JSON), Rule Engine Caller (submits evaluation requests with object-list data via `/api/evaluate` or `RuleEvaluator`).
- **Key scenarios:** `S1` (correlated row-wise tuple matching), `S2` (`ALL` / `NONE` quantifiers), `S3` (empty/missing collection handling), `S4` (invalid grammar or non-object row rejection).
- **Hard constraints & exclusions:** Row data is a list of objects/maps; field resolution inside a group is row-relative only (no outer `$.` references or nested evaluation groups); empty/null collections evaluate `ANY=false`, `ALL=false` (vacuous guard), `NONE=true`; standard boolean match and summary `ConditionTrace` only (no per-row indices in output templates).

## Actors

- **Rule Author:** Defines and validates `RuleDefinition` JSON payloads containing evaluation-group `ConditionNode`s (via `/api/rules` or `/api/evaluate`). Authority: can author any valid rule grammar supported by `RuleValidator`.
- **Rule Engine Caller:** Invokes rule evaluation endpoints (`/api/evaluate`, `/api/evaluate/batch`, `/api/rules/{id}/evaluate`) or `RuleEvaluator` directly with `EvaluationRequest.data`. Authority: supplies input data and receives `EvaluationResponse`.

## User scenarios

### S1 — Row-wise evaluation of correlated tuple attributes

**Priority:** P1
**Actor:** Rule Engine Caller
**Context:** A customer payload contains an `accounts` list of account objects, each with `id`, `balance`, and `status`.

- **Given** a rule with an evaluation group on `accounts`, `matchMode: "ANY"`, and child conditions `balance > 100` and `status == "ACTIVE"`, and input data where account `A1` has `{balance: 200, status: "CLOSED"}` and account `A2` has `{balance: 50, status: "ACTIVE"}`
  **When** the rule is evaluated via `RuleEvaluator` or `POST /api/evaluate`
  **Then** the rule returns `matched: false` because no single row satisfies both conditions simultaneously.

- **Given** the same rule and input data where account `A1` has `{balance: 200, status: "ACTIVE"}` and account `A2` has `{balance: 50, status: "CLOSED"}`
  **When** the rule is evaluated via `RuleEvaluator` or `POST /api/evaluate`
  **Then** the rule returns `matched: true` and resolves `onMatch` output templates with a summary `ConditionTrace` if `includeTrace` is `true`.

### S2 — Quantifier modes ALL and NONE across rows

**Priority:** P1
**Actor:** Rule Author
**Context:** A rule author wants to verify whether all rows or no rows in a collection satisfy a set of predicates.

- **Given** a rule with `group: "accounts"`, `matchMode: "ALL"`, and `status == "ACTIVE"`
  **When** evaluated against `accounts` where every row has `status: "ACTIVE"`
  **Then** the rule returns `matched: true`; if any row has `status: "CLOSED"`, it returns `matched: false`.

- **Given** a rule with `group: "accounts"`, `matchMode: "NONE"`, and `status == "SUSPENDED"`
  **When** evaluated against `accounts` where no row has `status: "SUSPENDED"`
  **Then** the rule returns `matched: true`; if any row has `status: "SUSPENDED"`, it returns `matched: false`.

### S3 — Empty or missing evaluation-group collection

**Priority:** P2
**Actor:** Rule Engine Caller
**Context:** Input data has an empty list `accounts: []`, `accounts: null`, or omits the `accounts` key.

- **Given** a rule with `group: "accounts"` and `matchMode: "ANY"` or `matchMode: "ALL"`
  **When** evaluated against missing, `null`, or empty `accounts`
  **Then** the rule returns `matched: false` (vacuous guard for `ALL`).

- **Given** a rule with `group: "accounts"` and `matchMode: "NONE"`
  **When** evaluated against missing, `null`, or empty `accounts`
  **Then** the rule returns `matched: true`.

### S4 — Invalid evaluation-group grammar or malformed row data

**Priority:** P2
**Actor:** Rule Author / Rule Engine Caller
**Context:** A rule mixes evaluation-group fields with leaf/logical fields, omits `conditions`, uses an invalid `matchMode`, or input data supplies a non-list or non-object row element.

- **Given** a `ConditionNode` that mixes `group` with `field`/`operator` or `logic`, or specifies `group` with empty/null `conditions`
  **When** validated by `RuleValidator` or submitted to `/api/evaluate`
  **Then** validation fails with a `RuleValidationException` (HTTP 400).

- **Given** a valid evaluation-group rule and input data where `accounts` is a scalar (not a list) or contains a non-object element (e.g., a primitive instead of a map/object)
  **When** evaluated by `RuleEvaluator`
  **Then** evaluation fails with a `RuleValidationException` (HTTP 400) rather than silently matching.

## Failure and empty states

- **Empty:** When the `group` path resolves to `[]`, `null`, or a missing key, `ANY` returns `false`, `ALL` returns `false` (vacuous guard), and `NONE` returns `true`.
- **Failure:** When `ConditionNode` grammar is invalid (missing `conditions`, invalid `matchMode`, mixed node types) or runtime `group` data is not a list of map/object rows, `RuleValidator` / `RuleEvaluator` throws `RuleValidationException` (HTTP 400).
- **Partial:** If `ANY` short-circuits on a matching row or `ALL`/`NONE` short-circuits on a failing row, the group returns its boolean result and summary `ConditionTrace` without mutating input data.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `EVAL-GROUPS:REQ-001` | S4 | failure |
| `EVAL-GROUPS:REQ-002` | S1 | success |
| `EVAL-GROUPS:REQ-003` | S2 | success |
| `EVAL-GROUPS:REQ-004` | S3 | empty |
| `EVAL-GROUPS:REQ-004` | S4 | failure |
| `EVAL-GROUPS:REQ-005` | S1 | success |
| `EVAL-GROUPS:AC-001` | S1 | success |
| `EVAL-GROUPS:AC-002` | S2 | success |
| `EVAL-GROUPS:AC-002` | S3 | empty |
| `EVAL-GROUPS:AC-002` | S4 | failure |
| `EVAL-GROUPS:AC-003` | S1 | success |

## Permissions

Not applicable: the Spring Rule Engine is an in-memory rule evaluation library and REST API without user authentication or role-based access control.

## Boundary conditions

- **Empty or missing collection (`[]`, `null`, missing key):** `ANY` -> `false`, `ALL` -> `false`, `NONE` -> `true`.
- **Single-row collection:** `ANY` and `ALL` both equal the single row's match result; `NONE` equals its negation.
- **Non-collection or non-object row element:** Raises `RuleValidationException` (HTTP 400).
- **Nesting depth:** Evaluation-group child `conditions` count toward `rule-engine.max-nesting-depth` (default `20`) in `RuleValidator`.
- **Field resolution scope:** Child conditions inside an evaluation group resolve fields strictly relative to the current row map; outer/root fields are not visible inside the group.

## Requirements

- `ConditionNode` and `RuleValidator` shall support dedicated evaluation-group fields (`group` path string, `matchMode` supporting `ALL`, `ANY`, and `NONE`, and non-empty `conditions` list) and reject nodes that mix `group` with `logic` or leaf (`field`/`operator`) properties or omit required group fields. *(S4)* [EVAL-GROUPS:REQ-001]
- `RuleEvaluator` shall resolve the collection at `group` from `EvaluationRequest.data` as a list of object/map rows and evaluate each row independently against the group's `conditions` (conjunction of child conditions per row) using row-relative field resolution only. *(S1)* [EVAL-GROUPS:REQ-002]
- `RuleEvaluator` shall apply quantifier semantics across evaluated rows such that `ANY` matches when at least one row satisfies `conditions`, `ALL` matches when every row satisfies `conditions`, and `NONE` matches when zero rows satisfy `conditions`. *(S2)* [EVAL-GROUPS:REQ-003]
- When the `group` path is missing, `null`, or resolves to an empty list, `RuleEvaluator` shall return `false` for `ANY`, `false` for `ALL` (vacuous guard), and `true` for `NONE`; when the `group` value is not a list/collection or contains a non-map/non-object element, evaluation shall fail with `RuleValidationException`. *(S3, S4)* [EVAL-GROUPS:REQ-004]
- `RuleEvaluator` shall return standard boolean `matched` results, resolve `onMatch` / `onNoMatch` templates against `EvaluationRequest.data`, and emit a summary `ConditionTrace` for the evaluation-group node when `includeTrace=true` without exposing per-row matched indices in output templates. *(S1)* [EVAL-GROUPS:REQ-005]
- Evaluating a rule with `group: "accounts"`, `matchMode: "ANY"`, and predicates `balance > 100` and `status == "ACTIVE"` returns `matched: true` when one account row satisfies both predicates and `matched: false` when the predicates are satisfied only across different rows. *(S1)* [EVAL-GROUPS:AC-001]
- Evaluating `ALL`, `ANY`, and `NONE` evaluation-group rules against matching, non-matching, empty/null (`ANY=false`, `ALL=false`, `NONE=true`), and malformed/non-object group inputs produces the specified boolean outcomes and `RuleValidationException` (HTTP 400) errors. *(S2, S3, S4)* [EVAL-GROUPS:AC-002]
- Maven unit tests and Spring Boot MockMvc functional tests (`mvn test`) verify the evaluation-group rule grammar across `RuleValidator`, `RuleEvaluator`, and `/api/evaluate` endpoints. *(S1)* [EVAL-GROUPS:AC-003] [scope:SRI-e2761826092c]

## Executable rules

None: evaluation-group rules operate on collections of row maps, which cannot be expressed as scalar Java property-check inputs.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `EVAL-GROUPS:REQ-001` | test | - |
| `EVAL-GROUPS:REQ-002` | test | - |
| `EVAL-GROUPS:REQ-003` | test | - |
| `EVAL-GROUPS:REQ-004` | test | - |
| `EVAL-GROUPS:REQ-005` | test | - |
| `EVAL-GROUPS:AC-001` | test | `EVAL-GROUPS:AC-001` |
| `EVAL-GROUPS:AC-002` | test | `EVAL-GROUPS:AC-002` |
| `EVAL-GROUPS:AC-003` | test | `EVAL-GROUPS:AC-003` |

## Non-functional requirements

None: no specific latency, throughput, or retention targets were requested for this change.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- Evaluation-group collections are represented as JSON arrays of objects (lists of key-value maps) under `EvaluationRequest.data`.
- When `matchMode` is omitted on an evaluation-group `ConditionNode`, `ANY` is used as the default quantifier (or if explicitly provided, must be one of `ALL`, `ANY`, `NONE`).
- Nested evaluation groups (an evaluation group inside another evaluation group) are not required in this Story.

## Out of scope

- Parallel/columnar list zipping (e.g., separate `balances: [...]` and `statuses: [...]` arrays).
- Outer/root field access (`$.field`) from inside an evaluation group's row-relative conditions.
- Nested evaluation groups inside evaluation groups.
- Exposing matched row indices or matched row payloads in `onMatch` / `onNoMatch` output templates.

## Sources

- Pinned Story source: `.sflow-state/source.json` (`eval-groups` request and acceptance criteria).
- Recorded clarification responses: `.sflow-state/context/clarifications-specification-gen1.json` (5 answered questions).

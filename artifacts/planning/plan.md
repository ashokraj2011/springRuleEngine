# Implementation plan — eval-groups

## Agent brief

Add **evaluation group** support to `ConditionNode`, `RuleValidator`, and `RuleEvaluator` so rules can evaluate a list of row/tuple objects (e.g., `accounts: [{id, balance, status}]`) row-by-row using `group`, `matchMode` (`ALL`, `ANY`, `NONE`, defaulting to `ANY`), and `conditions` with row-relative field resolution.

- **Affected surfaces:** `GroupMatchMode` (new enum), `ConditionNode` (group fields & factory), `RuleValidator` (group grammar & depth validation), `RuleEvaluator` (row-wise collection resolution, quantifier evaluation, error handling, summary `ConditionTrace`), plus unit and MockMvc functional tests.
- **Proof strategy:** JUnit 5 unit tests in `src/test/java/com/ruleengine/EvaluationGroupTest.java` and Spring Boot MockMvc functional tests in `src/test/java/com/ruleengine/RuleEngineApiTest.java` executed via `mvn test`.
- **Principal risks:** Accidental mixing of group/leaf/logical properties on `ConditionNode`, vacuous-truth confusion on empty `ALL` collections, and non-map elements in runtime `group` data.

## Approach

1. Introduce `GroupMatchMode` (`ALL`, `ANY`, `NONE`) in `com.ruleengine.model`.
2. Extend `ConditionNode` with `group` (String path), `matchMode` (`GroupMatchMode`), `isGroupNode()`, and a `ConditionNode.group(...)` factory helper, reusing `conditions` for the row-level predicates.
3. Update `RuleValidator` so every `ConditionNode` must be exactly one of: logical (`logic`), leaf (`field`/`operator`), or evaluation group (`group`). Group nodes require non-blank `group` and non-empty `conditions`; child conditions are validated recursively against `maxNestingDepth`.
4. Update `RuleEvaluator` to dispatch `isGroupNode()` before logical/leaf evaluation:
   - Resolve `group` via `FieldResolver` against the current `data` map.
   - If missing or `null` or an empty `Collection`: return `false` for `ANY`, `false` for `ALL` (vacuous guard), and `true` for `NONE`.
   - If present and not a `Collection`, or if any element is not a `Map`, throw `RuleValidationException` (HTTP 400 via `GlobalExceptionHandler`).
   - For each row `Map`, evaluate all child `conditions` as a conjunction (`ALL` of the group's child conditions) using only that row map (row-relative scoping), short-circuiting per `matchMode` (`ANY` on first match, `ALL` on first non-match, `NONE` on first match).
   - Emit a summary `ConditionTrace` when `includeTrace=true` and return standard boolean `matched` with existing `onMatch`/`onNoMatch` template resolution.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/GroupMatchMode.java` | New enum (`ALL`, `ANY`, `NONE`) | [EVAL-GROUPS:REQ-001], [EVAL-GROUPS:REQ-003] |
| `src/main/java/com/ruleengine/model/ConditionNode.java` | Add `group`, `matchMode`, `isGroupNode()`, `group(...)` factory | [EVAL-GROUPS:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleValidator.java` | Validate evaluation-group nodes, reject mixed node types, enforce nesting depth | [EVAL-GROUPS:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Resolve `group` rows, evaluate row-wise with row-relative scope, enforce empty/invalid rules, emit summary `ConditionTrace` | [EVAL-GROUPS:REQ-002], [EVAL-GROUPS:REQ-003], [EVAL-GROUPS:REQ-004], [EVAL-GROUPS:REQ-005] |
| `src/test/java/com/ruleengine/EvaluationGroupTest.java` | Unit tests for `RuleValidator` and `RuleEvaluator` evaluation groups | [EVAL-GROUPS:AC-001], [EVAL-GROUPS:AC-002], [EVAL-GROUPS:AC-003] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Functional MockMvc tests for `/api/evaluate` evaluation-group grammar | [EVAL-GROUPS:AC-001], [EVAL-GROUPS:AC-002], [EVAL-GROUPS:AC-003] |

## Sequencing

1. Add `GroupMatchMode` and extend `ConditionNode` with `group` and `matchMode` (`EVAL-GROUPS:REQ-001`).
2. Add evaluation-group validation in `RuleValidator` (`EVAL-GROUPS:REQ-001`) so invalid rules fail fast.
3. Implement row-wise evaluation, quantifier semantics, empty/invalid handling, and summary `ConditionTrace` in `RuleEvaluator` (`EVAL-GROUPS:REQ-002`, `EVAL-GROUPS:REQ-003`, `EVAL-GROUPS:REQ-004`, `EVAL-GROUPS:REQ-005`).
4. Add unit tests in `EvaluationGroupTest` and MockMvc functional tests in `RuleEngineApiTest`, then run `mvn test` (`EVAL-GROUPS:AC-001`, `EVAL-GROUPS:AC-002`, `EVAL-GROUPS:AC-003`).

## Test strategy

Every approved clause is verified by JUnit 5 unit tests and Spring Boot MockMvc functional tests run via `mvn test`:

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVAL-GROUPS:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Returns `matched=true` when one account row satisfies `balance > 100` and `status == "ACTIVE"`, and `matched=false` when predicates only match across separate rows. |
| `EVAL-GROUPS:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Returns expected booleans for `ALL`/`ANY`/`NONE`, `ANY=false`/`ALL=false`/`NONE=true` on empty/null, and HTTP 400 / `RuleValidationException` on malformed group data. |
| `EVAL-GROUPS:AC-003` | `src/main/java/com/ruleengine/model/ConditionNode.java` `src/main/java/com/ruleengine/model/GroupMatchMode.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | `mvn test` passes unit and MockMvc functional tests covering the evaluation-group rule grammar. |
| `EVAL-GROUPS:REQ-001` | `src/main/java/com/ruleengine/model/GroupMatchMode.java` `src/main/java/com/ruleengine/model/ConditionNode.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | new | `RuleValidator` accepts valid evaluation-group nodes and rejects mixed `group`/`logic`/`field` nodes or empty `conditions`. |
| `EVAL-GROUPS:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | `RuleEvaluator` evaluates each row map independently using row-relative field resolution only. |
| `EVAL-GROUPS:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | `ANY`, `ALL`, and `NONE` quantifiers evaluate according to row match counts across non-empty row lists. |
| `EVAL-GROUPS:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Missing/null/empty collections return `ANY=false`, `ALL=false`, `NONE=true`; non-list or non-map row elements throw `RuleValidationException`. |
| `EVAL-GROUPS:REQ-005` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | `EvaluationResponse` returns standard boolean `matched`, resolves `onMatch`/`onNoMatch` templates, and emits a summary `ConditionTrace` when `includeTrace=true`. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `EVAL-GROUPS:AC-002` | example: finite quantifier, empty/null, and malformed-input cases are exhaustively covered by unit and MockMvc tests | `ALL`/`ANY`/`NONE` group rules with matching, non-matching, empty, null, and malformed collections | `RuleEvaluator.evaluate` | Returns exact quantifier boolean for valid collections and throws `RuleValidationException` for invalid inputs |
| P2 | `EVAL-GROUPS:REQ-001` | example: finite node-combination matrix (valid group, mixed group+logic, mixed group+leaf, empty conditions) suffices | `ConditionNode` with `group`, `matchMode`, `conditions`, `logic`, `field`, `operator` | `RuleValidator.validate` | Accepts valid evaluation-group nodes and rejects mixed or incomplete group nodes |
| P3 | `EVAL-GROUPS:REQ-002` | example: correlated vs cross-row tuple test cases prove row-relative evaluation | List of account row maps with `balance` and `status` | `RuleEvaluator.evaluate` | Evaluates child `conditions` per row map using row-relative fields only |
| P4 | `EVAL-GROUPS:REQ-003` | example: quantifier truth-table cases for `ANY`, `ALL`, `NONE` prove quantifier semantics | Non-empty list of row maps and row predicates | `RuleEvaluator.evaluate` | `ANY` requires >= 1 matching row, `ALL` requires all rows to match, `NONE` requires 0 matching rows |
| P5 | `EVAL-GROUPS:REQ-004` | example: boundary cases for missing, `null`, `[]`, scalar, and non-map elements prove boundary behavior | Missing key, `null`, `[]`, scalar, and list with primitive element | `RuleEvaluator.evaluate` | Empty/null returns `ANY=false`, `ALL=false`, `NONE=true`; non-list or non-map row throws `RuleValidationException` |

## Independent check

None: the approved Specification states no executable scalar rules.

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `EVAL-GROUPS:AC-001` | unit | test | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | primary | exact-local-observed |
| `EVAL-GROUPS:AC-001` | api | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | supporting | exact-local-observed |
| `EVAL-GROUPS:AC-002` | unit | test | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | primary | exact-local-observed |
| `EVAL-GROUPS:AC-003` | api | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | exact-local-observed |

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Risk:** Existing `ConditionNode` deserialization or `RuleValidator` checks could misclassify a group node as an invalid leaf/logical node. **Detection:** Existing `RuleEngineApiTest` suite and new `EvaluationGroupTest` cases in `mvn test`. **Rollback:** Revert the commits touching `GroupMatchMode`, `ConditionNode`, `RuleValidator`, and `RuleEvaluator`.
- **Risk:** Outer-scope field leakage or silent ignoring of non-map elements in `group` data. **Detection:** Explicit negative tests in `EvaluationGroupTest` asserting `matched=false` when outer fields are referenced and `RuleValidationException` on non-map elements. **Rollback:** Revert `RuleEvaluator` evaluation-group helper methods.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=00f447e039d1f5819a7c16c7fa3fcd3e45e5820c9be95ef3fa698948f3e58db1 status=captured projection=approved-summary representation-sha256=sha256:26ce5d19dafd25303e4a10be71315bf73fb903897014f71af6a2482341ade931 brief-sha256=26ce5d19dafd25303e4a10be71315bf73fb903897014f71af6a2482341ade931 expansion=sfref:v1:story:eval-groups:0b3da14bf5e5ef16c42de08d2083c76fc90e209bef0f6644ac5d2ff98d6bfa6b -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `eval-groups`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `00f447e039d1f5819a7c16c7fa3fcd3e45e5820c9be95ef3fa698948f3e58db1`

## Summary from “Agent brief”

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

## Non-functional requirements

None: no specific latency, throughput, or retention targets were requested for this change.

## Assumptions

- Evaluation-group collections are represented as JSON arrays of objects (lists of key-value maps) under `EvaluationRequest.data`.
- When `matchMode` is omitted on an evaluation-group `ConditionNode`, `ANY` is used as the default quantifier (or if explicitly provided, must be one of `ALL`, `ANY`, `NONE`).
- Nested evaluation groups (an evaluation group inside another evaluation group) are not required in this Story.

## Out of scope

- Parallel/columnar list zipping (e.g., separate `balances: [...]` and `statuses: [...]` arrays).
- Outer/root field access (`$.field`) from inside an evaluation group's row-relative conditions.
- Nested evaluation groups inside evaluation groups.
- Exposing matched row indices or matched row payloads in `onMatch` / `onNoMatch` output templates.

> Exact source expansion: `sfref:v1:story:eval-groups:0b3da14bf5e5ef16c42de08d2083c76fc90e209bef0f6644ac5d2ff98d6bfa6b`. Use `singularity-flow show sfref:v1:story:eval-groups:0b3da14bf5e5ef16c42de08d2083c76fc90e209bef0f6644ac5d2ff98d6bfa6b --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

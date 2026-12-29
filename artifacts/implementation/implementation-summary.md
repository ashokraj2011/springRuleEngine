# TASK-1 — Implementation Summary

## Agent brief

Added an additive `POST /api/evaluate/filtered` API for selecting and evaluating records without changing the existing single-record endpoint. The request carries sorting and selection controls, and the response contains one evaluation result per selected record. Unorderable sort values return a validation error; N must be positive, and an N larger than the input selects all available records.

## Changed components and decisions

`src/main/java/com/ruleengine/model/RuleDefinition.java` adds the optional `sortField` used by filtered evaluation (`@clause:TASK-1:REQ-001`). `src/main/java/com/ruleengine/engine/RuleEvaluator.java` orders and selects records with stable input-order tie handling, then evaluates each selected record independently (`@clause:TASK-1:REQ-001`, `@clause:TASK-1:REQ-002`). `src/main/java/com/ruleengine/service/RuleService.java` and `src/main/java/com/ruleengine/api/RuleController.java` expose the ad-hoc operation and return the per-record results (`@clause:TASK-1:REQ-002`). Existing `POST /api/evaluate` behavior is unchanged.

The approved clarifications determine that missing, null, or unorderable sort values reject the request; N must be positive and values greater than the available record count select all records; filtering is limited to ad-hoc evaluation. Sorting uses the engine's existing type-aware comparator with its default case-insensitive string comparison. The new endpoint returns the result array in selection order.

### Changes outside the plan

- `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java` adds a separate validated request model so the existing single-record request and response contract remain unchanged.
- `README.md` documents the new public endpoint. Not applicable: documentation-only change; endpoint behavior is covered by API tests.

## Tests and operational notes

`src/test/java/com/ruleengine/RuleEngineApiTest.java` adds tagged API coverage for all sort-order/selection-end combinations, per-record results, stable ties, invalid sort values, N=0 rejection, and N greater than the record count. `singularity-flow tests run --for-agent --json --work-id TASK-1` passed 9 of 9 tests; this local run is diagnostic and publication will perform the governed check.

## Learnings to carry forward

None.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: intake

<!-- source=.sflow-state/artifacts/intake/intake.md sha256=60ef6e1ff0d47cdec3652d7e22d10180587e05c8a8e2c9e0ba4765dc3699cf1e status=captured projection=full representation-sha256=sha256:60ef6e1ff0d47cdec3652d7e22d10180587e05c8a8e2c9e0ba4765dc3699cf1e expansion=sfref:v1:story:TASK-1:8636c89029957c1c1a05ca39b806988cf2f2068314d61d825e764e81afbbdb61 -->

# TASK-1 — Intake

## Request

Create a backend rule-evaluation capability that selects a first or last N records from a request's input collection, ordered by a field named in the rule definition, and evaluates the rule independently for every selected record.

The initial pinned request asks to start a Story from the current branch but does not state the feature details. The Filter intent is taken from the immediately preceding specification discussion and was narrowed by the recorded intake answers Q-001 through Q-005. Those answers confirm that the input is multiple records; the rule supplies the sort field; each request supplies N, whether to select the first or last records, and ascending or descending sort order; equal sort values retain their input order; and the rule is evaluated once per selected record with one result per record.

The intended user is a client of the Spring Rule Engine evaluation API. The current API accepts one data object for ad-hoc evaluation, so the desired outcome is to support record-level selection before rule evaluation without assuming a browser interface.

## Scope and urgency

In scope: request-level selection of multiple input records using the rule-defined sort field and request-supplied ordering, selection end, and N; stable input order for equal sort values; independent rule evaluation for each selected record; and one result per selected record.

Out of scope: no browser UI is requested. No persistence or database change is currently indicated. The endpoint and response-envelope design remain technical choices for planning.

Urgency: not specified.

Dependencies: the evaluation request and rule definition must express the confirmed selection inputs. The evaluation path must accept each selected record and produce a per-record result.

## Initial evidence

### Confirmed behavior

- Q-001: order and limit multiple input records before rule evaluation.
- Q-002: each evaluation request supplies the first/last choice and N.
- Q-003: the rule definition supplies the sort field; each request supplies ascending or descending sort order.
- Q-004: evaluate once per selected record and return one result per record.
- Q-005: preserve input order for equal sort-field values.
- Scope inventory for the pinned Story source contains no SRI items or source statements; there are no `[scope:SRI-…]` citations to attach.

### Repository evidence

- `README.md:12` documents `POST /api/evaluate`; `README.md:42` documents `/api/evaluate/batch` as batching rules, not records.
- `src/main/java/com/ruleengine/api/RuleController.java:22-24` maps `/evaluate` to a single `EvaluationResponse`.
- `src/main/java/com/ruleengine/model/EvaluationRequest.java:8-15` contains one data map.
- `src/main/java/com/ruleengine/service/RuleService.java:39-40` forwards that one data map to the evaluator.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java:44` evaluates a rule against one data map.
- `src/main/java/com/ruleengine/model/RuleDefinition.java:10-26` defines the rule fields; it currently has no sort-field property.
- `src/test/java/com/ruleengine/RuleEngineApiTest.java:16` contains the API integration tests.
- `README.md` is the available repository usage brief; it describes this as a Spring Boot JSON service.

## Requirements and acceptance

1. For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order. [TASK-1:REQ-001]
   - Test: submit records with distinct sort values and assert that each ascending/descending and first/last case selects the expected records and no others.
   - Test: submit records with equal sort values across the selection boundary and assert that their original input order determines which tied records are selected.
2. The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record. [TASK-1:REQ-002]
   - Test: use selected records that produce different rule outcomes and assert that the response contains one corresponding result per selected record.

| Clause | Expected paths | Planned tests |
| --- | --- | --- |
| `TASK-1:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` |
| `TASK-1:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` |

## Technical impact and size

Likely files and areas:

- API contract: `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java`, and `src/main/java/com/ruleengine/model/EvaluationResponse.java` (or a new collection response model).
- Rule model and evaluation: `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/service/RuleService.java`, and `src/main/java/com/ruleengine/engine/RuleEvaluator.java`.
- Verification: `src/test/java/com/ruleengine/RuleEngineApiTest.java`.

No persisted-data schema change is evident from the requested behavior. The request and response are public API contracts and will need to change or be extended. The principal risks are sorting/selection edge cases and keeping per-record results correctly associated with their input records. The endpoint and response envelope are not selected by this requirement and should be resolved during technical design.

Size: big change because the likely work spans more than five files and multiple areas, and changes the public request/response contract.

## Open questions

- What should happen when a record lacks the configured sort field, or its value is null or cannot be ordered?
- How should N values outside the available record count be handled, including zero or negative N?
- Should the confirmed behavior apply only to ad-hoc evaluation or also to stored-rule evaluation endpoints?

These behaviors are not established by the recorded answers or repository evidence; do not silently choose defaults.

## Constitution articles

None: this Story pinned no constitution.

## Agent brief

This is a backend API feature, not a browser UI task. Implement no code in intake. Preserve the confirmed request/rule split, first/last selection, ascending/descending order, stable input order for ties, and one evaluation result per selected record. Resolve the open questions before treating the selection behavior as complete. Keep endpoint and response-model choices in technical design rather than presenting them as settled business requirements.

> Exact source expansion: `sfref:v1:story:TASK-1:8636c89029957c1c1a05ca39b806988cf2f2068314d61d825e764e81afbbdb61`. Use `singularity-flow show sfref:v1:story:TASK-1:8636c89029957c1c1a05ca39b806988cf2f2068314d61d825e764e81afbbdb61 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

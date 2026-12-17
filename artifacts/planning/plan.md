# Implementation plan — dec-17-1

## Agent brief

Add an additive grouped-evaluation contract rather than changing the existing
`POST /api/evaluate` payload. Introduce request/response models carrying a rule,
rows, and configurable grouping keys; expose them through
`POST /api/evaluate/grouped`; and keep the existing evaluator path unchanged.
The evaluator will validate key metadata before evaluating the rule once per row,
retain key metadata in row results, and derive the group result from all row
matches. Functional MockMvc tests will prove the grammar example, boundary and
rejection cases, empty input, and non-grouped regression behavior. No UI,
persistence, batch integration, or new performance target is planned.

## Approach

1. Add validated grouped request and response records/models without altering
   `EvaluationRequest` or `BatchEvaluationRequest`.
2. Add a grouped service/controller operation at `/api/evaluate/grouped`.
3. Implement validation and row iteration in `RuleEvaluator`, reusing the
   existing `RuleDefinition`, `FieldResolver`, `ValueComparator`, and rule
   grammar. Reject missing/null/duplicate configured keys and invalid row data
   before returning results.
4. Add focused API functional tests, including balance `100` failing, balance
   `101` with active status passing, inactive status failing, configurable keys,
   metadata preservation, empty input, and each explicit rejection.
5. Run the repository Maven test command and retain the governed test output.
This additive endpoint is selected because the existing endpoint requires a map
and its compatibility behavior is explicitly approved by the planning
clarification `clarification:planning:Q-001`.

## Affected surfaces

The observed entry point is `RuleController` -> `RuleService` ->
`RuleEvaluator`; existing field resolution and comparison semantics are reused.
The new request accepts a rule, a non-null list of row maps, and a non-empty
configured key list. The response contains one row result with key metadata for
each input row plus a group pass/fail value. Validation errors use the existing
`RuleValidationException`/global exception handling path.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java` | Add the grouped rule, row list, grouping-key list, and trace option contract. | `DEC-17-1:REQ-001`, `DEC-17-1:REQ-003`, `DEC-17-1:REQ-004` |
| `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` | Return row results and the derived group outcome. | `DEC-17-1:REQ-002` |
| `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java` | Return each row's pass/fail result and configured key metadata. | `DEC-17-1:REQ-001`, `DEC-17-1:REQ-002` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Validate grouped rows, evaluate the existing rule per row, and aggregate results. | `DEC-17-1:REQ-001` through `DEC-17-1:REQ-005` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Delegate the grouped operation to the evaluator. | `DEC-17-1:REQ-001` |
| `src/main/java/com/ruleengine/api/RuleController.java` | Add `POST /api/evaluate/grouped` while preserving current routes. | `DEC-17-1:REQ-005` |
| `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | Functional grammar, grouping, rejection, empty-input, and boundary tests. | `DEC-17-1:AC-001`, `DEC-17-1:AC-002` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Preserve existing non-grouped API behavior as a regression check. | `DEC-17-1:REQ-005` |

## Sequencing

1. Add request/response models and validation rules; this establishes the HTTP
   contract.
2. Add evaluator grouping/validation and service/controller delegation; this
   enables the endpoint.
3. Add functional tests and the independent holdout target; this proves all
   approved clauses and the strict numeric boundary.
4. Run Maven tests and reconcile the changed paths and retained evidence.

## Test strategy

Each authoritative clause is proved by the exact test paths listed below. `Expected paths` contains product source only and `Planned tests` contains test files only; test-only obligations use an unquoted dash in Expected paths. The implementation phase will retain runner output as governed evidence. The plan inherits the approved test methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-17-1:AC-001` | - | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | test-only | Maven functional tests exercise the grammar and grouped account example. |
| `DEC-17-1:AC-002` | - | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | test-only | Maven functional tests verify explicit rejection of all listed invalid inputs. |
| `DEC-17-1:REQ-001` | `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | modified | Each valid input row yields exactly one rule result. |
| `DEC-17-1:REQ-002` | `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | new | Key metadata is returned per row and group pass is true only when every row passes. |
| `DEC-17-1:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | modified | Invalid keys, balance data, and unknown fields return explicit HTTP errors. |
| `DEC-17-1:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | new | Empty grouped input returns no row results and no passing group. |
| `DEC-17-1:REQ-005` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | modified | Existing non-grouped requests and grammar behavior remain passing. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `DEC-17-1:REQ-001` | property | non-empty list of valid row maps with a configured non-null key list | `RuleEvaluator.evaluateGrouped` | invariant: result row count equals input row count and each result is pass or fail |
| P2 | `DEC-17-1:REQ-002` | property | non-empty valid groups with boolean row outcomes | `RuleEvaluator.evaluateGrouped` | invariant: group pass equals every row outcome passing and key metadata is preserved |
| P3 | `DEC-17-1:REQ-004` | example: empty input is a specified boundary | `RuleEvaluator.evaluateGrouped` | invariant: empty input yields zero row results and no passing group |
| P4 | `DEC-17-1:REQ-005` | example: existing endpoint regression | `RuleEvaluator.evaluate` | invariant: existing non-grouped request behavior remains unchanged |
| P5 | `DEC-17-1:AC-001` | property | valid grouped account rows with balance and status fields | `RuleEvaluator.evaluateGrouped` | invariant: every row is evaluated using the existing grammar and produces the expected pass/fail outcome |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateGrouped"}
```
The public function the independent check calls, so the Specification's rules run against the code outside its own tests. Name it in a fenced block tagged sflow-holdout holding one JSON object: target (node-test, pytest, junit5, go-test, cargo-test or swift-test), source (the product file that declares it) and function (`price` for node-test, `Class.method` for junit5, `package.Function` for go-test). When the Specification states no executable rule, write `None: <reason>` instead, and Ready for review says the independent check did not run. An example of the JSON, in a text block SFlow never runs:
```text
{"target": "junit5", "source": "src/main/java/demo/MathUtil.java", "function": "MathUtil.cos"}
```
-->

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-17-1:AC-001` | grouped-grammar | test | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | primary | module-observed |
| `DEC-17-1:AC-002` | grouped-rejections | test | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | primary | module-observed |

## Supporting files

## Prior lessons addressed

- `K-1a198fdd56d5`: Add exact boundary assertions for balance 100 (fail), balance
  101 with active status (pass), and inactive status (fail) in
  `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java`.
- `K-001fd56e5fca`: Does not apply because this Story does not change
  `SqlLikePredicateParser.java` or its `parseString` method.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Risks: changing evaluator iteration or validation could alter existing rule
behavior, and a response-shape mistake could break clients of the new route.
Detection is through the existing API regression tests, grouped functional tests,
and Maven test execution. Rollback is to remove the additive grouped models,
service/controller route, evaluator method, and grouped tests; existing
non-grouped files remain the compatibility baseline.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=43610e5d8db0e7d02c9a006f59a9dad54da74ec3f05aaffec2762aaea3b469e4 status=captured projection=approved-summary representation-sha256=sha256:8f861a3d5aa54783be390d49a3b11604c5fa9f40bd053842b840788dc3cd2d49 brief-sha256=8f861a3d5aa54783be390d49a3b11604c5fa9f40bd053842b840788dc3cd2d49 expansion=sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-17-1`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `43610e5d8db0e7d02c9a006f59a9dad54da74ec3f05aaffec2762aaea3b469e4`

## Summary from “Agent brief”

Extend the rule-evaluation library/API so callers can evaluate rules row by row for
multiple accounts belonging to a customer (or an equivalent configurable grouping).
Each row contains business fields and the configured grouping keys as metadata. The
rule grammar must support the existing syntax for field access and comparisons, with
functional tests proving a balance-greater-than-100 and active-status example.
Evaluation returns one pass/fail result per row and a group passes only when every row
passes. This Story excludes UI, persistence, and batch integration; existing
non-grouped rule behavior remains unchanged.

## Actors

- **Rule-evaluation caller:** Supplies rows, the configured grouping-key names, and a
  rule expressed in the existing rule grammar.
- **Rule engine:** Validates row metadata, evaluates the rule for each row, and
  returns row results together with the derived group outcome.

## User scenarios

### S1 — Evaluate grouped account rows

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** A caller has customer/account rows containing `customerId`,
`accountNumber`, `balance`, and `status`, and configures the first two fields as
grouping keys.

- **Given** each row has non-null values for every configured key and the rule
  requires `balance > 100` and `status == active`  
  **When** the caller submits the grouped rows for evaluation  
  **Then** the engine evaluates the rule independently for each row, returns one
  pass/fail result per row, preserves the configured key metadata in each result,
  and reports a group pass only if every row passes.

- **Given** equivalent rows use a different set of configured grouping keys  
  **When** the caller submits them with those keys in row metadata  
  **Then** grouping is based on the configured keys rather than a hard-coded
  customer/account key pair.

### S2 — Reject invalid grouped input

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** The caller submits grouped rows that may have missing or duplicate key
  values, invalid balance data, or unknown rule fields.

- **Given** a row is missing a configured key, has a null key, or duplicates another
  row's configured key values  
  **When** the caller submits the rows  
  **Then** evaluation is rejected with an explicit error and no misleading
  pass/fail result is returned for the invalid input.

- **Given** a row has a missing or non-numeric balance, or the rule references an
  unknown field  
  **When** the caller submits the rows  
  **Then** evaluation is rejected with an explicit error.

### S3 — Preserve empty and non-grouped behavior

**Priority:** P2  
**Actor:** Rule-evaluation caller  
**Context:** The caller either submits no rows or invokes an existing non-grouped
  rule evaluation.

- **Given** the grouped input is empty  
  **When** evaluation is requested  
  **Then** the engine returns no row results and does not report a passing group.

- **Given** a non-grouped rule uses the existing API and grammar  
  **When** it is evaluated  
  **Then** its pre-existing behavior is preserved.

## Failure and empty states

- **Empty:** Empty grouped input produces no row results and no passing group result.
- **Failure:** Missing/null/duplicate grouping keys, invalid balance data, and
  unknown fields produce explicit evaluation errors.
- **Partial:** A valid non-empty group returns the result for every row; the group
  outcome is pass only if all returned row results pass.

## Permissions

Not applicable: this is a library/API evaluation operation with no stated
authorization model.

## Boundary conditions

- Grouping keys are caller-configured; no fixed key names are required.
- Every configured key must be present and non-null in every row.
- Configured key values must be unique for the rows submitted to a group.
- Balance must be present and numeric when the rule compares it numerically.
- A rule field not present in the row is invalid input and is rejected explicitly.
- Empty input produces no row results.
- No new performance, ordering, persistence, UI, or batch guarantees are defined.

## Requirements

- The engine shall accept a caller-configured set of grouping keys and evaluate the
  supplied rule independently against each row, using each row's business fields
  and key metadata. *(S1)* [DEC-17-1:REQ-001] [scope:SRI-db2e010ed68b]
    For any: non-empty list of rows with a configured grouping-key set and valid
    fields
    Rule: exactly one pass/fail result is produced for each input row.

- The engine shall retain the configured grouping-key values as metadata on each
  row result and derive the group result from the row results. *(S1)* [DEC-17-1:REQ-002]
    For any: boolean groupResult and boolean rowResults for every row in a
    non-empty valid group
    Rule: groupResult == everyRowPasses(rowResults)

- The engine shall reject missing, null, or duplicate configured key values and
  invalid rule data with explicit errors rather than returning success-shaped
  results. *(S2)* [DEC-17-1:REQ-003]

- The engine shall return no row results for empty grouped input. *(S3)*
  [DEC-17-1:REQ-004]

- The engine shall preserve existing behavior for non-grouped rule evaluation and
  use the existing rule grammar, extended only as needed for row-wise field access
  and comparisons. *(S3)* [DEC-17-1:REQ-005]

- Maven tests and functional tests shall exercise the rule grammar and demonstrate
  grouped row-wise evaluation for the balance-greater-than-100 and active-status
  example. *(S1)* [DEC-17-1:AC-001] [scope:SRI-e2761826092c]

- The functional test suite shall verify explicit rejection of missing/null or
  duplicate keys, invalid balance data, and unknown fields. *(S2)*
  [DEC-17-1:AC-002]

## Non-functional requirements

None for this change: the pinned request requires Maven and functional test
validation but specifies no new performance, availability, or ordering target.

## Assumptions

- The existing rule grammar and non-grouped evaluation API are the compatibility
  baseline; this specification does not define a replacement grammar.
- The caller supplies row fields and grouping metadata in the library/API's
  established input representation.

## Out of scope

- User-facing UI or configuration screens.
- Persistence or data migration.
- Batch-job integration.
- A fixed universal choice of grouping keys.
- New performance targets or guarantees.

> Exact source expansion: `sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b`. Use `singularity-flow show sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

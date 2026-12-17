<!-- singularity-flow:record-document sha256:cfd2d7061f87db5e8e3be26325b330a1cbe6d98e3fc82fd139ba9f4c95242757 -->
# Release conformance — dec-17-1

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `DEC-17-1:REQ-001` | planned test `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` (run `TA-dea35d0445f2c3f44d7e`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java` | matched |
| `DEC-17-1:REQ-002` | planned test `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` (run `TA-dea35d0445f2c3f44d7e`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java` | matched |
| `DEC-17-1:REQ-003` | planned test `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` (run `TA-dea35d0445f2c3f44d7e`: passed); source `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | matched |
| `DEC-17-1:REQ-004` | planned test `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` (run `TA-dea35d0445f2c3f44d7e`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` | matched |
| `DEC-17-1:REQ-005` | planned tests `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` (run `TA-dea35d0445f2c3f44d7e`: passed), `src/test/java/com/ruleengine/RuleEngineApiTest.java`; source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `DEC-17-1:AC-001` | com.ruleengine.GroupedEvaluationApiTest#evaluatesAccountRowsAndPreservesKeyMetadata, run `TA-dea35d0445f2c3f44d7e`: passed; com.ruleengine.GroupedEvaluationApiTest#propertyEvaluatesBalanceAndStatusGrammarForEveryRow, run `TA-dea35d0445f2c3f44d7e`: passed; com.ruleengine.GroupedEvaluationApiTest#emptyGroupedInputHasNoPassingGroup, run `TA-dea35d0445f2c3f44d7e`: passed; source no source path | matched |
| `DEC-17-1:AC-002` | com.ruleengine.GroupedEvaluationApiTest#rejectsMissingNullDuplicateAndInvalidRuleFields, run `TA-dea35d0445f2c3f44d7e`: passed; com.ruleengine.GroupedEvaluationApiTest#rejectsDuplicateGroupingKeyNames, run `TA-dea35d0445f2c3f44d7e`: passed; source no source path | matched |

## Constitution conformance

No constitution article requires evidence in this Story.

## Exceptions

None recorded.

## Deviations

None accepted at convergence.

## Self-approval disclosures

Recorded from the retained approvals. Keep every line.

- `planning`: self-approved by ashokraj2011; not an independent review.
- `implementation`: self-approved by ashokraj2011; not an independent review.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=951359189af963e7a215e56443fd7fec0b16a3cbef97348b3675607408654a02 status=captured projection=approved-summary representation-sha256=sha256:ee4694ac6fd287b9ecbdde86f82a4b0e3bc1639cfaf2e714c7fc7f0f8eec5f36 brief-sha256=6520c8558bddedfe5332e22e2c8c66ee6c7319839ea3bc2c7e528e3f3d00a5ac expansion=sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-17-1`
- Producer: `specification` generation 1
- Consumer: `release`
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

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b`. Use `singularity-flow show sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=9f281a839791da07e7fdc17be30b0f35c32e7f4a1efedbaa3493ddbb7fe757ac status=captured projection=approved-summary representation-sha256=sha256:123b4bbe3b8fda8c7fa5c96546c037403bbd7bae4bcf7508df3facc04908c3ca brief-sha256=4e05d46c35a36e3205c62ca6b7af8f657f9f0426156b3c2f0f40d24beb38a3bc expansion=sfref:v1:story:dec-17-1:5866040f3219c311644ca10b64784936882eb4ff59d49b731f22d3792f6c1bed -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-17-1`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `9f281a839791da07e7fdc17be30b0f35c32e7f4a1efedbaa3493ddbb7fe757ac`

## Summary from “Agent brief”

Add an additive grouped-evaluation contract rather than changing the existing
`POST /api/evaluate` payload. Introduce request/response models carrying a rule,
rows, and configurable grouping keys; expose them through
`POST /api/evaluate/grouped`; and keep the existing evaluator path unchanged.
The evaluator will validate key metadata before evaluating the rule once per row,
retain key metadata in row results, and derive the group result from all row
matches. Functional MockMvc tests will prove the grammar example, boundary and
rejection cases, empty input, and non-grouped regression behavior. No UI,
persistence, batch integration, or new performance target is planned.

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

## Risks and rollback

Risks: changing evaluator iteration or validation could alter existing rule
behavior, and a response-shape mistake could break clients of the new route.
Detection is through the existing API regression tests, grouped functional tests,
and Maven test execution. Rollback is to remove the additive grouped models,
service/controller route, evaluator method, and grouped tests; existing
non-grouped files remain the compatibility baseline.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-17-1:5866040f3219c311644ca10b64784936882eb4ff59d49b731f22d3792f6c1bed`. Use `singularity-flow show sfref:v1:story:dec-17-1:5866040f3219c311644ca10b64784936882eb4ff59d49b731f22d3792f6c1bed --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=d7b8b25e3ca5d547c8c2ba874b4c86d3e1043e5757655069b3bf102253382a87 status=captured projection=full representation-sha256=sha256:27e786c21710d6bf73ed95fe6ca6779331b9627cbc6ef68c3cd0cdcc5d0484e1 expansion=sfref:v1:story:dec-17-1:55dbcc6a1d14d0400b554dba556ba556cdded43ee33f86c4f31458148ab72b8f -->

# dec-17-1 — Implementation Summary

## Agent brief

Added an additive grouped-evaluation endpoint and evaluator path that validates configurable key metadata, evaluates each row with the existing rule grammar, and returns row outcomes plus a derived group outcome. Existing non-grouped evaluation remains on its original request and response path. Functional tests cover the account balance/status example, empty input, invalid fields and key failures, and a seeded invariant loop covers row-count and group-result behavior.

## Changed components and decisions

The new grouped request and response models carry the rule, rows, configured grouping keys, row key metadata, and outcomes. `RuleEvaluator.evaluateGrouped` validates the rule, rejects null or duplicate key metadata and missing/incompatible rule fields, then delegates each valid row to the existing evaluator; this fulfills `@clause:DEC-17-1:REQ-001`, `@clause:DEC-17-1:REQ-002`, `@clause:DEC-17-1:REQ-003`, and `@clause:DEC-17-1:REQ-004`. `RuleController` and `RuleService` expose `/api/evaluate/grouped` without changing the existing endpoint, fulfilling `@clause:DEC-17-1:REQ-005`. No plan decisions were left open.

## Constitution articles

None: this Story pinned no constitution.

## Tests and operational notes

`GroupedEvaluationApiTest` verifies the balance-greater-than-100 and active-status grammar example, preserves configured key metadata, checks empty input, rejects missing/null/duplicate keys and invalid or unknown rule fields, and retains non-grouped compatibility through the existing suite. Tests are tagged `@ac:DEC-17-1:AC-001` and `@ac:DEC-17-1:AC-002`; the seeded property-style test runs 200 valid inputs through `RuleEvaluator.evaluateGrouped`. The endpoint is additive at `POST /api/evaluate/grouped`; no UI, persistence, or batch integration is included.

## Learnings to carry forward

None.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-17-1:55dbcc6a1d14d0400b554dba556ba556cdded43ee33f86c4f31458148ab72b8f`. Use `singularity-flow show sfref:v1:story:dec-17-1:55dbcc6a1d14d0400b554dba556ba556cdded43ee33f86c4f31458148ab72b8f --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

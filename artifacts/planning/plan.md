# Implementation plan — dec-17-2

## Agent brief

Implement evaluation groups as a rule-grammar extension and HTTP batch-evaluation capability. The code will add a row-list data shape with primary-key metadata, evaluate each row through the existing `RuleEvaluator`, preserve independent outcomes and metadata, and add Maven functional tests for match, no-match, boundary, and metadata cases.

## Approach

Extend the existing model grammar through `RuleDefinition` and `ConditionNode`, then add dedicated evaluation-group request and response models for grouped HTTP input. Route the new request through `RuleController` and `RuleService` into `RuleEvaluator.evaluate`, preserving existing single-row and batch-rule behavior. Do not infer primary keys automatically; carry the clarified customer ID and account number fields as row metadata.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/RuleDefinition.java` | Add or expose evaluation-group grammar fields in the existing rule model. | [DEC-17-2:REQ-001] |
| `src/main/java/com/ruleengine/model/ConditionNode.java` | Extend condition modeling only if required to represent the evaluation-group construct; retain existing ALL, ANY, and NOT behavior. | [DEC-17-2:REQ-001] |
| `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | Add grouped rows and primary-key metadata without changing existing batch-rule validation. | [DEC-17-2:REQ-003] |
| `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | Return independent outcomes for each evaluated row. | [DEC-17-2:REQ-002] |
| `src/main/java/com/ruleengine/api/RuleController.java` | Expose an HTTP evaluation-group endpoint using validated grouped request models. | [DEC-17-2:REQ-001] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Delegate grouped evaluation while preserving existing service behavior. | [DEC-17-2:REQ-002] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate each row independently and retain row metadata in the result data. | [DEC-17-2:REQ-002], [DEC-17-2:REQ-003] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add Maven functional tests for matching, no-match, inactive, boundary, and metadata outcomes. | [DEC-17-2:REQ-004], [DEC-17-2:AC-001], [DEC-17-2:AC-002], [DEC-17-2:AC-003], [DEC-17-2:AC-004] |

## Sequencing

1. Extend and validate the rule and evaluation-group models.
2. Add row-wise delegation in `RuleEvaluator` while preserving existing evaluation semantics.
3. Add the HTTP grouped endpoint and independent result response.
4. Add Maven functional tests at exact balance and status boundaries.
5. Run the Maven suite and reconcile implementation paths only after evidence is available.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-17-2:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A row with balance 101 and active status matches; balance 100 or inactive status does not. |
| `DEC-17-2:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Balance 100 and inactive status produce normal no-match outcomes rather than failures. |
| `DEC-17-2:AC-003` | `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Rows retain distinct customer ID and account number metadata and independent matched flags. |
| `DEC-17-2:AC-004` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven runs functional HTTP cases for matching, no-match, boundary, and metadata behavior. |
| `DEC-17-2:REQ-001` | `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The grammar accepts an evaluation-group construct and the HTTP endpoint accepts and evaluates it. |
| `DEC-17-2:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A mixed group returns separate outcomes for matching and non-matching rows. |
| `DEC-17-2:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Customer ID and account number remain in each row's response metadata. |
| `DEC-17-2:REQ-004` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | The Maven test suite directly exercises the rule grammar and grouped HTTP behavior. |

## Prior lessons addressed

- `K-1a198fdd56d5`: `src/test/java/com/ruleengine/RuleEngineApiTest.java` will assert balance 100 fails, balance 101 passes, and inactive status fails.
- `K-001fd56e5fca`: `src/test/java/com/ruleengine/RuleEngineApiTest.java` will include an exact boundary test for the strict greater-than comparison.

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `DEC-17-2:AC-001` | property | balance values 100 and 101; status active and inactive | `RuleEvaluator.evaluate` | A row matches exactly when status is active and balance is greater than 100. |
| P2 | `DEC-17-2:AC-002` | example: exact boundary and inactive combinations are finite and sufficient | balance 100, balance 99, balance 101, status active and inactive | `RuleEvaluator.evaluate` | No-match remains a normal response and inactive status never produces a match for this predicate. |
| P3 | `DEC-17-2:AC-003` | property | distinct account-number rows sharing one customer ID | `RuleEvaluator.evaluateBatch` | Each output preserves its own customer ID and account number and its own matched flag. |
| P4 | `DEC-17-2:REQ-002` | property | evaluation groups containing matching and non-matching rows | `RuleEvaluator.evaluateBatch` | The result count and each result position correspond independently to the input row sequence. |
| P5 | `DEC-17-2:REQ-003` | property | rows with customer ID and account number metadata | `RuleEvaluator.evaluateBatch` | Primary-key metadata is neither removed nor shared across rows. |
| P6 | `DEC-17-2:REQ-004` | example: Maven functional coverage can exercise the complete HTTP and grammar surface | matching, no-match, boundary, and mixed metadata fixtures | `RuleEngineApiTest` | The functional suite distinguishes all four authoritative cases. |
| P7 | `DEC-17-2:AC-004` | example: the Maven functional suite covers the complete finite set of required grouped scenarios | matching, no-match, balance-boundary, inactive-status, and metadata fixtures | `RuleEngineApiTest` | The suite distinguishes matching, no-match, and metadata-preserving cases. |

## Independent check

None: the specification has no standalone executable rule expression; Maven functional tests are the authoritative independent check for the HTTP/grammar behavior.

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-17-2:AC-001` | balance-status | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-17-2:AC-002` | boundary | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-17-2:AC-003` | metadata | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-17-2:AC-004` | maven-functional | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | exact-local-observed |

## Supporting files

No supporting files are planned because all behavior and tests are Java application source and Maven test source.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- Risk: A grouped response could accidentally apply one row outcome to the whole group. Detection: mixed-row functional tests assert independent matched flags. Rollback: retain the existing batch evaluator and expose the new endpoint only after the grouped tests pass.
- Risk: Strict balance boundary could regress to greater-than-or-equal. Detection: exact tests for 100 and 101. Rollback: remove or disable the grouped grammar endpoint while retaining existing rule behavior.
- Risk: Metadata could be lost or copied across rows. Detection: two rows with the same customer ID and distinct account numbers assert separate metadata. Rollback: revert the grouped response model and keep customer/account fields outside public model changes.

## Clarification record

- Planning interface: add the evaluation-group construct to rule grammar and expose row groups through the HTTP API.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=872b3ca3c9b641629a87c311c0edb7a12e4657215da7cad54e2e7f11eb20495c status=captured projection=approved-summary representation-sha256=sha256:8bead9cde2347cd6d7e7a808a9e95936f5de586c36f356b57acb76b8d9756185 brief-sha256=8bead9cde2347cd6d7e7a808a9e95936f5de586c36f356b57acb76b8d9756185 expansion=sfref:v1:story:dec-17-2:28ceb288b3a10cb8c55cacb1f99d7ab8e472840e2fda30b696a3b511deac641a -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-17-2`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `872b3ca3c9b641629a87c311c0edb7a12e4657215da7cad54e2e7f11eb20495c`

## Summary from “Agent brief”

Add evaluation-group support to the rule engine so each evaluation row is checked against an explicit rule-grammar construct. An evaluation group carries account/tuple rows for a customer, and each row is evaluated independently while customer ID and account number remain primary-key metadata. Maven functional tests must cover matching, no-match, and metadata behavior based on the rule grammar.

## Actors

- Product owner: approves the requested behavior and review scope.
- Rule author: defines evaluation-group rules in the supported grammar.
- Java application caller: supplies row tuples and receives row-wise evaluation results.

## User scenarios

### S1 - Evaluate a matching account row

**Priority:** P1
**Actor:** Java application caller
**Context:** An evaluation group contains one or more account rows with customer ID and account number metadata.

- **Given** an account row has balance greater than 100 and status active
  **When** the caller evaluates that row with an evaluation-group rule
  **Then** the row is accepted as a successful rule evaluation.

- **Given** an account row has balance equal to 100 and status active
  **When** the caller evaluates that row with an evaluation-group rule
  **Then** the row does not satisfy the balance condition.

- **Given** an account row has balance greater than 100 and status inactive
  **When** the caller evaluates that row with an evaluation-group rule
  **Then** the row does not satisfy the active-status condition.

### S2 - Preserve primary-key metadata while evaluating rows

**Priority:** P1
**Actor:** Java application caller
**Context:** Account rows include customer ID and account number as metadata.

- **Given** multiple account rows share the same customer ID but have different account numbers
  **When** the rows are evaluated independently
  **Then** each row retains its customer ID and account number in the evaluation metadata.

- **Given** an evaluation group contains multiple rows
  **When** one row matches and another row does not match
  **Then** the engine reports each row's outcome independently.

### S3 - Create Maven functional tests from the rule grammar

**Priority:** P1
**Actor:** Rule author
**Context:** The rule grammar includes an evaluation-group construct.

- **Given** a Maven test fixture contains matching and non-matching account rows
  **When** the functional test suite runs the rule grammar scenarios
  **Then** the suite verifies row-wise match, no-match, and primary-key metadata behavior.

## Failure and empty states

- **Empty:** An evaluation group with no rows produces no row outcomes and does not change the supplied primary-key metadata.
- **Failure:** A row that does not match the evaluation predicate is a normal no-match outcome, not an execution failure.
- **Partial:** In a group containing matching and non-matching rows, the engine returns independent outcomes for each row rather than collapsing the group to one result.

## Permissions

- Rule authors may define evaluation-group constructs in rule grammar and application callers may evaluate rows.
- No user-interface roles or elevated permissions are introduced by this Story.

## Boundary conditions

- A balance of 100 does not satisfy a greater-than-100 rule.
- A balance greater than 100 satisfies the balance condition only when the row also has active status.
- Each row is evaluated independently; another row's outcome does not change the row being evaluated.
- Customer ID and account number are primary-key metadata for the example domain.

## Requirements

- The rule engine shall provide an evaluation-group construct in the rule grammar. *(S1, S2, S3)* [DEC-17-2:REQ-001]
- The engine shall evaluate each row in an evaluation group independently against the row's balance and status values. *(S1, S2)* [DEC-17-2:REQ-002]
- The engine shall retain customer ID and account number as metadata for each evaluated row. *(S2)* [DEC-17-2:REQ-003]
- Maven functional tests shall exercise the rule grammar, including matching rows, no-match rows, and primary-key metadata. *(S3)* [scope:SRI-e2761826092c] [DEC-17-2:REQ-004]

- An evaluation row shall succeed only when balance is greater than 100 and status is active. *(S1)* [DEC-17-2:AC-001]
- A row with balance equal to 100 or inactive status shall fail its corresponding predicate and remain a normal no-match outcome. *(S1)* [DEC-17-2:AC-002]
- For rows with the same customer ID and different account numbers, each row's account-number metadata shall remain distinct and each outcome shall be reported independently. *(S2)* [DEC-17-2:AC-003]
- The Maven test suite shall include functional tests for the evaluation-group rule grammar that distinguish matching, no-match, and metadata-preserving cases. *(S3)* [DEC-17-2:AC-004]

## Non-functional requirements

None: the pinned request defines functional behavior and Maven test coverage without measurable latency, throughput, availability, accessibility, privacy, or retention requirements.

## Assumptions

- The example primary key is the customer ID and account number. This assumption is evidence-supported by the pinned clarification answer and applies only to the example domain.
- Primary-key fields are carried as metadata rather than replaced or removed during row evaluation.

## Out of scope

- UI controls for creating or editing evaluation groups.
- A general configurable primary-key framework that differs by data model.
- Publishing or running application code changes; this phase authoring scope is limited to the specification artifact.

> Exact source expansion: `sfref:v1:story:dec-17-2:28ceb288b3a10cb8c55cacb1f99d7ab8e472840e2fda30b696a3b511deac641a`. Use `singularity-flow show sfref:v1:story:dec-17-2:28ceb288b3a10cb8c55cacb1f99d7ab8e472840e2fda30b696a3b511deac641a --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The specification requires an evaluation-group construct, but the repository has no existing group surface in the inspected code. Which interface should the implementation plan target? _(version 1)_
  - **Answer:** Both: add the construct to rule grammar and expose row groups through the HTTP API
<!-- singularity-flow:planning-clarifications:end -->

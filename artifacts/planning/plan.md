# Implementation plan — x99

## Agent brief

Extend the existing batch evaluation request and service path with namespace-array row evaluation and configurable primary-key metadata. The implementation will validate namespace data, evaluate each row independently through the existing rule evaluator, and return per-row pass/fail results identified by primary-key metadata. Maven functional tests will cover the exact balance boundary, inactive status, multiple rows, empty arrays, and invalid metadata.

## Approach

Keep `POST /api/evaluate/batch` as the integration surface. Add namespace and primary-key configuration to `BatchEvaluationRequest`, retain the existing `rules` and `data` fields, and treat `data` as the namespace-to-row-array container. Add a row-evaluation loop in `RuleEvaluator` that creates row data for each namespace entry, invokes the existing rule evaluation logic, and attaches configured primary-key values to the corresponding `EvaluationResponse`.

This approach reuses the existing rule grammar, validation, batch sorting, and output-template behavior instead of introducing a separate evaluator or endpoint. Primary-key fields are configuration, not fixed customer/account names. Missing namespace arrays or required metadata are rejected before rule evaluation.

## Affected surfaces

The batch request and response models, REST routing, service, evaluator, and API tests are the affected product surfaces.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | Add namespace and primary-key configuration while retaining existing rules and data fields. | `X99:REQ-001`, `X99:REQ-004` |
| `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | Represent batch row results with primary-key metadata attached to each row evaluation. | `X99:REQ-003`, `X99:AC-002` |
| `src/main/java/com/ruleengine/model/EvaluationResponse.java` | Add metadata for configured primary-key values when row evaluation is used. | `X99:REQ-001`, `X99:REQ-003` |
| `src/main/java/com/ruleengine/api/RuleController.java` | Preserve the existing batch route and validate the expanded batch request contract. | `X99:REQ-001`, `X99:REQ-004` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Pass namespace and primary-key configuration into row evaluation. | `X99:REQ-001`, `X99:REQ-003` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Add namespace-row iteration, validation, independent evaluation, and metadata attachment. | `X99:REQ-002`, `X99:REQ-003`, `X99:REQ-004`, `X99:AC-001`, `X99:AC-002`, `X99:AC-003`, `X99:AC-004` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add batch API functional tests for grammar rules and row boundaries. | `X99:REQ-005`, `X99:AC-001`, `X99:AC-002`, `X99:AC-003`, `X99:AC-004` |

## Sequencing

1. Extend the batch request and response models so namespace, primary-key configuration, row data, and row metadata have stable JSON contracts.
2. Add namespace-row validation and independent row evaluation in `RuleEvaluator`, preserving existing batch rule validation and priority behavior.
3. Pass the expanded request fields through `RuleService` and `RuleController` without changing the existing `/api/evaluate/batch` route.
4. Add API functional tests and run the Maven test suite as proof.

## Test strategy

Each approved clause is proved by the Maven functional test witness below, with exact product and test paths.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `X99:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Balance 100 fails and balance 101 with active status passes. |
| `X99:AC-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | One pass/fail result is returned for every namespace row. |
| `X99:AC-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Empty namespace arrays produce no row results. |
| `X99:AC-004` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Missing primary-key metadata or rule attributes return HTTP 400 validation failure and no partial results. |
| `X99:REQ-001` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Namespace rows carry configurable metadata and row-level rule attributes. |
| `X99:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every row is evaluated independently with AND conditions. |
| `X99:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each valid row has a pass/fail result identified by primary-key metadata. |
| `X99:REQ-004` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Invalid namespace input fails validation without partial results. |
| `X99:REQ-005` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven functional tests prove AND, status, boundary, empty, and invalid-metadata behavior. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `X99:AC-001` | property | Numeric balances including 100 and 101, statuses active and inactive | `RuleEvaluator.evaluateRow` | Balance 100 always fails; balance greater than 100 passes only for active status. |
| P2 | `X99:AC-003` | property | Empty and non-empty namespace arrays | `RuleEvaluator.evaluateRows` | Empty arrays produce an empty result set and have no partial output. |
| P3 | `X99:REQ-001` | property | Namespace rows with and without each configured primary-key field | `RuleEvaluator.evaluateRows` | Valid rows retain configured metadata; missing metadata causes validation rejection. |
| P4 | `X99:REQ-002` | property | Multiple rows and rule conditions | `RuleEvaluator.evaluateRows` | Every row receives an independent result and all group conditions must pass. |
| P5 | `X99:REQ-003` | property | Valid namespace rows with configured primary keys | `RuleEvaluator.evaluateRows` | One pass/fail result is returned for every row and keyed by its metadata. |
| P6 | `X99:REQ-005` | example: Maven functional cases prove the grammar outcomes | Maven AND, status, boundary, empty, and invalid-input cases | `RuleEvaluator.evaluateRows` | Test examples cover every named functional scenario. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateRows"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `X99:AC-001` | balance-boundary | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `X99:AC-002` | multiple-rows | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `X99:AC-003` | empty-array | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `X99:AC-004` | invalid-metadata | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Prior lessons addressed

- **K-1a198fdd56d5:** The balance tests assert that 100 fails, 101 with active status passes, and inactive status fails.
- **K-001fd56e5fca:** The exact greater-than boundary is covered directly rather than assumed by existing comparison behavior.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Adding namespace iteration could change existing batch semantics or reject valid legacy data. Detect this through the existing and new Maven API tests, including the existing `/api/evaluate/batch` cases. Roll back by restoring the previous request models and evaluator path while retaining no namespace-specific state.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=bbabed0c6bc99d2e29bd501cc0a873165a2197f56cfc582d308f45bf03aee334 status=captured projection=approved-summary representation-sha256=sha256:53d33bb94bfdb017849fc6042265b14ed2e424df4c9f78a824c33ed142f699c3 brief-sha256=53d33bb94bfdb017849fc6042265b14ed2e424df4c9f78a824c33ed142f699c3 expansion=sfref:v1:story:x99:f4545443ea64410020d277a3af59b4ca233eb2f0c50f2d86e1696fedd9d746e0 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `x99`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `bbabed0c6bc99d2e29bd501cc0a873165a2197f56cfc582d308f45bf03aee334`

## Summary from “Agent brief”

Add evaluation-group support to the rule engine so a request namespace represents an entity, contains an array of row data, and identifies the namespace primary-key fields as metadata. The engine evaluates rule conditions independently for each row and returns a pass/fail result identified by that row's primary-key metadata. The principal actor is an application or service that submits rule evaluation input. Empty arrays produce no row results, missing primary-key fields or rule attributes fail validation, and Maven functional tests verify grammar behavior and boundaries.

## Actors

- **Rule evaluation caller:** An application or service that provides a namespace, row array, primary-key configuration, and rule group, and consumes one pass/fail result per row. It is responsible for supplying the declared metadata and rule attributes.

## User scenarios

### S1 - Evaluate an account row against its balance and status

**Priority:** P1
**Actor:** Rule evaluation caller
**Context:** The namespace is an entity, its row array contains account data, and customer ID and account number are configured as primary-key metadata.

- **Given** the account namespace contains one row with primary-key metadata customer ID and account number, balance 125, and status active
  **When** the caller evaluates a rule group requiring balance greater than 100 and status equal to active
  **Then** the engine returns a passing row result identified by the two primary-key values

- **Given** the account namespace contains one row with primary-key metadata, balance 100, and status active
  **When** the caller evaluates the rule group requiring balance greater than 100 and status equal to active
  **Then** the engine returns a failing row result identified by the two primary-key values

- **Given** the account namespace contains more than one account row
  **When** the caller evaluates the rule group
  **Then** the engine evaluates each row independently and returns one pass/fail result for every row

### S2 - Handle an empty or invalid namespace row set

**Priority:** P1
**Actor:** Rule evaluation caller
**Context:** The caller provides a namespace and row array for evaluation.

- **Given** the namespace array is empty
  **When** the caller evaluates the rule group
  **Then** the engine returns no row results

- **Given** a row is missing a configured primary-key field or a rule attribute
  **When** the caller evaluates the rule group
  **Then** the engine rejects the input as invalid and does not return a per-row pass/fail result

## Failure and empty states

- **Empty:** An empty namespace array yields an empty row-result set.
- **Failure:** Missing primary-key metadata or missing rule attributes fail validation.
- **Partial:** The engine does not return partial row results when input validation fails.

## Permissions

- **Permitted:** The rule evaluation caller may submit namespace data and receive evaluation results according to the caller's existing rule-engine authorization.
- **No new role:** This specification introduces no separate evaluation-group role or UI permission model.

## Boundary conditions

- A row passes an evaluation group only when all conditions in that group pass unless the rule grammar explicitly defines different grouping behavior.
- The account balance boundary is 100: balance 100 fails a `greater than 100` condition, and balance greater than 100 is eligible to pass that condition.
- Primary-key fields are configurable per namespace and are part of each row result as metadata.
- A namespace may contain multiple rows, and each row is evaluated independently.
- An empty namespace array has no row results.
- Missing configured primary-key fields or missing rule attributes are validation failures.

## Requirements

- The namespace represents the entity and carries an array of row data, while configured primary-key fields are included as metadata for each row. *(S1, S2)* [X99:REQ-001] [scope:SRI-a0e075133f01]
  For any: namespace row with configured primary-key metadata and rule attributes
  Rule: each row is evaluated separately and is identified in the result by its primary-key metadata
- A rule evaluation group evaluates all conditions against the attributes of one row independently. *(S1)* [X99:REQ-002] [scope:SRI-a0e075133f01]
  For any: row with numeric balance and status
  Rule: row passes only when balance > 100 and status equals active
- The engine returns a pass/fail result for each valid row, identified by that row's primary-key metadata. *(S1)* [X99:REQ-003]
- The engine rejects input with missing configured primary-key metadata or missing rule attributes instead of returning partial per-row results. *(S2)* [X99:REQ-004]
- Maven tests cover rule grammar use cases, including AND conditions, status matching, the balance boundary, empty arrays, and invalid or missing metadata. *(S1, S2)* [X99:REQ-005] [scope:SRI-e2761826092c]
- A balance of 100 does not satisfy a `balance greater than 100` condition, and a balance above 100 satisfies that condition only when status is active. *(S1)* [X99:AC-001]
  For any: row with numeric balance and status
  Rule: balance = 100 fails; balance > 100 passes only when status equals active
- Multiple namespace rows produce one pass/fail result per row. *(S1)* [X99:AC-002]
- An empty namespace array produces no row results. *(S2)* [X99:AC-003]
- Missing primary-key metadata or missing rule attributes cause validation failure. *(S2)* [X99:AC-004]

## Non-functional requirements

None: The pinned request specifies no measurable latency, throughput, availability, privacy, retention, accessibility, or resource target.

## Assumptions

- Rule groups use AND semantics by default unless the rule grammar explicitly expresses another combination. `X99:REQ-002`
- Primary-key field names and namespace names are supplied as evaluation configuration rather than being fixed to customer ID and account number. `X99:REQ-001`
- Status matching uses the exact active value and is not case-normalized unless the rule grammar defines normalization. `X99:AC-001`

## Out of scope

- UI or API endpoint design.
- Fixed global primary-key names for every namespace.
- Rule grammar syntax not based on the existing project grammar.
- Result persistence, retention, or latency guarantees.
- Application code implementation in this specification phase.

> Exact source expansion: `sfref:v1:story:x99:f4545443ea64410020d277a3af59b4ca233eb2f0c50f2d86e1696fedd9d746e0`. Use `singularity-flow show sfref:v1:story:x99:f4545443ea64410020d277a3af59b4ca233eb2f0c50f2d86e1696fedd9d746e0 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should evaluation groups use the existing REST API for namespace arrays and primary-key metadata? _(version 1)_
  - **Answer:** Keep POST /api/evaluate/batch and add namespace arrays plus primary-key configuration to its data/request.
<!-- singularity-flow:planning-clarifications:end -->

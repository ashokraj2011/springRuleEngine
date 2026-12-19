# Specification - x99

## Agent brief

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

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `X99:REQ-001` | S1 | success |
| `X99:REQ-002` | S1 | success |
| `X99:REQ-003` | S1 | success |
| `X99:REQ-004` | S2 | failure |
| `X99:REQ-005` | S1 | success |
| `X99:AC-001` | S1 | boundary |
| `X99:AC-002` | S1 | success |
| `X99:AC-003` | S2 | empty |
| `X99:AC-004` | S2 | failure |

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

## Executable rules

`X99:REQ-002`, `X99:AC-001`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `X99:REQ-001` | test | `X99:AC-002` |
| `X99:REQ-002` | test | `X99:AC-001` |
| `X99:REQ-003` | test | `X99:AC-002` |
| `X99:REQ-004` | test | `X99:AC-004` |
| `X99:REQ-005` | test | - |
| `X99:AC-001` | test | `X99:AC-001` |
| `X99:AC-002` | test | `X99:AC-002` |
| `X99:AC-003` | test | `X99:AC-003` |
| `X99:AC-004` | test | `X99:AC-004` |

## Non-functional requirements

None: The pinned request specifies no measurable latency, throughput, availability, privacy, retention, accessibility, or resource target.

## Constitution articles

- None: this Story pinned no constitution.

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

## Sources

- The pinned Story source `.sflow-state/source.json` records the evaluation-group request and Maven functional-test acceptance criterion.
- The recorded specification clarification responses define configurable namespace metadata, row-wise AND evaluation, per-row pass/fail results, validation boundaries, and Maven test scope.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should evaluation groups use the existing REST API for namespace arrays and primary-key metadata? _(version 1)_
  - **Answer:** Keep POST /api/evaluate/batch and add namespace arrays plus primary-key configuration to its data/request.
<!-- singularity-flow:planning-clarifications:end -->

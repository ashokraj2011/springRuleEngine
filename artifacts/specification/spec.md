# Specification — dec-17-1

## Agent brief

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

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---:|---|
| `DEC-17-1:REQ-001` | S1 | success |
| `DEC-17-1:REQ-002` | S1 | success |
| `DEC-17-1:REQ-003` | S2 | failure |
| `DEC-17-1:REQ-004` | S3 | empty |
| `DEC-17-1:REQ-005` | S3 | success |
| `DEC-17-1:AC-001` | S1 | success |
| `DEC-17-1:AC-002` | S2 | failure |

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

## Executable rules

- `DEC-17-1:REQ-001`
None: group outcome aggregation is verified by functional tests because it depends
on a collection of row results rather than a scalar expression.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-17-1:REQ-001` | test | - |
| `DEC-17-1:REQ-002` | test | - |
| `DEC-17-1:REQ-003` | test | - |
| `DEC-17-1:REQ-004` | test | - |
| `DEC-17-1:REQ-005` | test | - |
| `DEC-17-1:AC-001` | test | `DEC-17-1:AC-001` |
| `DEC-17-1:AC-002` | test | `DEC-17-1:AC-002` |

## Non-functional requirements

None for this change: the pinned request requires Maven and functional test
validation but specifies no new performance, availability, or ordering target.

## Constitution articles

None: this Story pinned no constitution.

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

## Sources

- Pinned Story source `dec-17-1`, including its acceptance criterion for Maven and
  grammar-based functional tests.
- Recorded clarification responses for scope, grouping keys, result semantics,
  grammar compatibility, and boundary/non-functional behavior.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

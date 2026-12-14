# Specification — ashok-11

## Agent brief

The rule engine evaluates customer account rows against a grammar-based rule group. Each row has an account identifier, numeric balance, and text status. The principal actor is a caller of the rule engine, which supplies multiple rows and the rule `balance > 100 AND status == active`; the engine evaluates every row independently and returns each row's boolean outcome together with the rows that match. Malformed rows fail explicit validation, empty input returns an empty result, and broader expression grammar is excluded from this change. Maven and functional tests provide the required verification.

## Actors

- **Rule-engine caller:** supplies account rows and a rule expression; may consume the per-row outcomes and matching rows.
- **Rule engine:** parses the supported rule grammar, validates rows, evaluates each row, and reports results; it does not change caller data.

## User scenarios

### S1 — Evaluate multiple customer accounts row by row

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A customer has multiple account rows, each with an account identifier, numeric balance, and status text.

- **Given** a supported rule requiring balance greater than 100 and status equal to active
  **When** the caller submits multiple account rows for evaluation
  **Then** the engine evaluates every row independently, returns a boolean outcome for each row, and identifies the rows satisfying both comparisons.

- **Given** a row whose balance is exactly 100, whose status is inactive, or that satisfies only one comparison
  **When** the row is evaluated
  **Then** its outcome is false and it is not included among the matching rows.

### S2 — Handle empty and malformed account input

**Priority:** P2

- **Actor:** Rule-engine caller
- **Context:** The caller supplies either no rows or a row with a missing/null field or a non-numeric balance.
- **Given** an empty collection of account rows
  **When** the caller evaluates the supported rule
  **Then** the engine returns an empty result without a row outcome.
- **Given** a malformed account row
  **When** the caller evaluates the rule
  **Then** the engine reports a validation failure rather than producing a success-shaped row result.

## Failure and empty states

- **Empty:** No account rows produce an empty result.
- **Failure:** A missing/null field or non-numeric balance produces an explicit validation failure; no outcome is emitted for that malformed row.
- **Partial:** Rows that do not satisfy the complete rule receive false outcomes; rows are not omitted merely because another row does not match.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `ASHOK-11:REQ-001` | S1 | success |
| `ASHOK-11:REQ-002` | S1 | success |
| `ASHOK-11:REQ-003` | S2 | failure |
| `ASHOK-11:REQ-004` | S2 | empty |
| `ASHOK-11:AC-001` | S1 | success |

## Permissions

This is a library/rule-engine behavior with no user or role authorization boundary. Any caller able to invoke the existing rule-evaluation interface may submit rows and read its evaluation result; authorization is outside this Story.

## Boundary conditions

The input row has exactly three required fields: account identifier, numeric balance, and status text. The rule uses a strict `balance > 100` comparison, so 100 does not match. Empty input is valid and returns an empty result. Missing/null fields and non-numeric balances are malformed and cause validation failure. No additional size, timeout, floating-point, or availability limits are specified by the Story.

## Requirements

- The engine accepts rows containing an account identifier, numeric balance, and status text and evaluates the supported comparison-and-AND rule independently for every row. *(S1)* [ASHOK-11:REQ-001]
    For any: numeric balance b and status text s
    Rule: matchesRule(b, s) = (b > 100) && (s == "active")
- The engine returns a boolean outcome for every valid row and identifies the rows whose outcome is true. *(S1)* [ASHOK-11:REQ-002]
- The engine rejects a row with a missing/null required field or non-numeric balance with an explicit validation failure. *(S2)* [ASHOK-11:REQ-003]
- The engine returns an empty result for empty input. *(S2)* [ASHOK-11:REQ-004]

- Maven tests and functional tests based on the supported rule grammar verify row-wise evaluation, matching-row results, and malformed-input behavior. *(S1, S2)* [ASHOK-11:AC-001] [scope:SRI-e2761826092c]

## Executable rules

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `ASHOK-11:REQ-001` | test | - |
| `ASHOK-11:REQ-002` | test | - |
| `ASHOK-11:REQ-003` | test | - |
| `ASHOK-11:REQ-004` | test | - |
| `ASHOK-11:AC-001` | test | `ASHOK-11:AC-001` |

## Non-functional requirements

None: this Story specifies functional rule evaluation only and adds no non-functional requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

 - The existing rule-engine invocation and Maven project remain the integration surface; this Story does not define a new endpoint or UI.
 - The supported initial grammar is limited to the demonstrated comparisons joined by logical AND; broader expression operators are deferred.

## Out of scope

- It does not define a broader expression grammar, additional operators, or cross-row aggregation.
- It does not add a UI, endpoint, persistence behavior, authorization model, or performance target.

## Sources

- No supporting documents; the pinned Story source and recorded clarification responses are the governing inputs.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing integration surface should implement the approved row-wise account evaluation? The repository currently exposes `POST /api/evaluate/batch` for multiple rules over one data map, so silently repurposing it could break its existing contract. Recommended default: add a separate row-evaluation operation (preserving the current batch endpoint), using the existing `POST /api/evaluate` rule model as the grammar source and a new request/result shape for multiple rows. _(version 1)_
  - **Answer:** Add a separate row-evaluation operation and preserve POST /api/evaluate/batch.
- **Q-002:** The specification says matching rows plus a boolean outcome per row. Confirm whether the new operation should return an ordered per-row result list and a matching-row subset, preserving input order. Recommended: yes. _(version 1)_
  - **Answer:** Return ordered per-row boolean results and the matching-row subset, preserving input order.
<!-- singularity-flow:planning-clarifications:end -->

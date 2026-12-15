# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-16`
- Producer: `specification` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `549ebfd8cbe57aca8a04b557688452ac8f833fc9d5276701d296e3b61993f81e`

## Summary from “Agent brief”

Add row-wise rule evaluation for a customer's ordered account tuples. A rule author defines named-field comparisons for balance greater than 100 and status equal to active, joined with AND; the engine evaluates every tuple independently and returns per-row results while preserving input order. The principal actor is the caller of the rule engine; the existing engine/API remains the integration boundary. The scope includes named customer/account identity, balance and status attributes, grammar-based functional tests, and Maven test execution. Malformed rules and missing, null, or non-numeric values are rejected explicitly. OR, parentheses, additional operators, new UI, and new performance targets are excluded.

## Actors

The rule-engine caller supplies ordered tuples and a rule and may inspect the resulting per-row evaluations. The rule evaluator parses and applies the supplied rule; it does not own customer data or authorization. No additional human roles or permissions are introduced.

## User scenarios

### S1 — Evaluate each account tuple against the active-balance rule

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** Multiple customer account tuples are available in a defined input order, and the rule grammar accepts named fields.

- **Given** ordered tuples containing a customer/account identity, numeric balance, and status
  **When** the caller evaluates `balance > 100 AND status = active`
  **Then** the engine evaluates every tuple independently and returns one result per input row in the same order, identifying matching rows where both predicates are true.

### S2 — Handle a row that does not satisfy the rule

**Priority:** P2
**Actor:** Rule-engine caller
**Context:** At least one ordered tuple has a balance at or below 100 or a status other than active.

- **Given** a valid tuple set containing matching and non-matching rows
  **When** the caller evaluates the active-balance rule
  **Then** each non-matching row is reported as non-matching without changing the order or result count.

### S3 — Reject invalid rule or tuple input

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A rule is malformed, or a tuple is missing a required field or contains null or non-numeric balance data.

- **Given** malformed rule syntax or invalid tuple data
  **When** the caller requests evaluation
  **Then** the engine rejects the invalid input explicitly and does not report it as a successful match.

### S4 — Evaluate an empty tuple collection

**Priority:** P2
**Actor:** Rule-engine caller
**Context:** No account tuples are supplied.

- **Given** an empty ordered tuple collection and a valid rule
  **When** the caller requests evaluation
  **Then** the engine returns an empty per-row result without inventing a matching row.

## Failure and empty states

- **Empty:** No tuples produce an empty result collection; no match is fabricated.
- **Failure:** Invalid rule syntax or invalid tuple values are rejected explicitly; no per-row success result is emitted for rejected input.
- **Partial:** A valid tuple collection is evaluated row by row, so matching and non-matching rows are both represented in order.

## Permissions

Not applicable: this is a library/rule-engine behavior change and introduces no new authorization role or protected operation.

## Boundary conditions

The Story defines no tuple-count, field-length, timeout, or numeric-range limit. The evaluator preserves the supplied tuple order for any supported collection size. The threshold boundary is explicit: balance exactly 100 does not satisfy `balance > 100`; a balance greater than 100 may satisfy the balance predicate only when status is active. Null and non-numeric balances are invalid rather than matches. No additional floating-point special-value behavior is specified; existing platform/parser behavior remains an assumption.

## Requirements

- The evaluator accepts the scoped named-field grammar for `balance > 100 AND status = active` and applies both comparisons to each ordered tuple independently. *(S1)* [DEC-16:REQ-001]
    For any: customerId, numeric balance, and status values from one input row
    Rule: rowMatches(customerId, balance, status) == (balance > 100 AND status == active)
- The evaluator returns one result for every input tuple in original order, distinguishing matching and non-matching rows. *(S2)* [DEC-16:REQ-002]
- The evaluator explicitly rejects malformed rules and tuples with missing, null, or non-numeric required values; such input is not a match. *(S3)* [DEC-16:REQ-003]
- An empty valid tuple collection produces an empty result collection. *(S4)* [DEC-16:REQ-004]

- Maven tests pass and functional tests exercise the supported rule grammar and row-wise evaluation for the example rule. *(S1)* [DEC-16:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

None: this Story specifies functional rule evaluation and test evidence, but no new latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

 - The existing rule-engine integration boundary and public APIs remain the place where callers provide tuples and receive evaluation results; preserving them outside this feature is required by the clarification.
 - Named attributes are authoritative for tuple evaluation, input order is meaningful, and the tuple's customer/account identity is retained alongside balance and status.
 - OR, parentheses, and additional comparison operators are deferred; the supported grammar is limited to the stated AND example.
 - Existing platform/parser behavior governs unspecified numeric special values because no additional behavior was supplied.

## Out of scope

- It does not add OR, parentheses, or operators beyond the named comparisons needed for the example.
- It does not add a UI, customer-data persistence, authorization model, aggregate result, or new public API unless required by the existing integration boundary.
- It does not define a new performance target or silently coerce invalid input.

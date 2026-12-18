# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-18-2`
- Producer: `specification` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `6b0ae125c3f29f99e2004c843c27055e8ecd2f896457b875e219a7947e31471a`

## Summary from “Agent brief”

Add evaluation of a rule against each row in a collection of records, such as a customer's accounts, while preserving existing non-grouped evaluation. Each row's evaluation result must remain associated with that row. Callers can supply the key fields for a use case as metadata (customerId and accountNumber in the example); the engine must not assume those names are universal. The user of the existing rule-engine API configures evaluation, but the exact input representation in its rule grammar/API is unresolved and must be decided before implementation. This Story requires Maven tests and functional tests based on the rule grammar.

## Actors

- **Rule-engine API caller:** supplies rule-evaluation data and per-use-case key metadata, and consumes each row together with its result.

## User scenarios

### S1 — Evaluate account rows independently

**Priority:** P1
**Actor:** Rule-engine API caller
**Context:** A customer has multiple account rows with balance and status values.

- **Given** a rule that checks whether an account's balance is greater than 100 and its status is active, and multiple account rows
  **When** the caller requests evaluation
  **Then** the rule is evaluated independently against each row and each row is preserved with its own evaluation result. `DEC-18-2:REQ-001`

- **Given** a use case whose row identity uses customerId and accountNumber
  **When** the caller supplies its key fields as metadata
  **Then** each row's evaluation result remains associated with the corresponding key metadata, without assuming these key names for other use cases. `DEC-18-2:REQ-002`

### S2 — Retain existing evaluation behavior

**Priority:** P1
**Actor:** Existing rule-engine API caller
**Context:** The engine already supports evaluation of rules against a data object.

- **Given** an existing non-grouped evaluation request
  **When** the engine evaluates it after evaluation-group support is added
  **Then** its existing behavior remains available and unchanged. `DEC-18-2:REQ-003`

## Failure and empty states

- **Empty:** The Story does not define the result for an empty row collection; resolve this together with the input representation before implementation.
- **Failure:** The Story does not define row-level failure or invalid-row behavior; do not infer new error semantics from this specification.
- **Partial:** The Story does not specify whether one row's failure affects other rows; this remains open with the row input contract.

## Permissions

Not applicable: the Story concerns rule evaluation behavior and specifies no authorization changes.

## Boundary conditions

- Evaluate the rule independently for each supplied row; no row-count limit or ordering behavior is specified by the Story.
- Key fields are configurable per use case; the example names customerId and accountNumber but does not establish a universal key schema.
- The representation and grammar for rows and evaluation groups remain unresolved; see Open questions.

## Requirements

- For each row in an evaluation group, evaluate the rule against that row independently and preserve the row together with its evaluation result. *(S1)* [DEC-18-2:REQ-001]
- Allow the caller to identify row keys through configurable metadata, and retain those key values with the corresponding row result. Do not prescribe universal key names. *(S1)* [DEC-18-2:REQ-002]
- Add evaluation-group behavior without removing or changing existing non-grouped evaluation. *(S2)* [DEC-18-2:REQ-003]
- Provide Maven tests and functional tests based on the rule grammar. *(S1)* [DEC-18-2:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

None: the pinned Story specifies no performance, capacity, availability, privacy, or accessibility target.

## Assumptions

- The existing rule grammar and evaluation API remain the foundation for this additive capability; the exact extension point is not determined here.
- A caller-provided key declaration identifies the key metadata to carry with each row result; the Story does not specify key validation or uniqueness enforcement.

## Out of scope

- Inferring a universal set of key fields for all domains.
- Changing existing non-grouped rule evaluation.
- Defining behavior for empty groups, invalid rows, or partial evaluation failures before the input contract is decided.

# Specification — dec-18-2

## Agent brief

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

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `DEC-18-2:REQ-001` | S1 | success |
| `DEC-18-2:REQ-002` | S1 | success |
| `DEC-18-2:REQ-003` | S2 | success |
| `DEC-18-2:AC-001` | S1 | success |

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

## Executable rules

None: the row and group representation, needed to name a computable public evaluation function, remains unresolved.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-18-2:REQ-001` | test | - |
| `DEC-18-2:REQ-002` | test | - |
| `DEC-18-2:REQ-003` | test | - |
| `DEC-18-2:AC-001` | test | `DEC-18-2:AC-001` |

## Non-functional requirements

None: the pinned Story specifies no performance, capacity, availability, privacy, or accessibility target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing rule grammar and evaluation API remain the foundation for this additive capability; the exact extension point is not determined here.
- A caller-provided key declaration identifies the key metadata to carry with each row result; the Story does not specify key validation or uniqueness enforcement.

## Open questions

- The person deferred the question of how rows and evaluation groups are represented in the existing rule grammar/API. Resolve this before selecting a concrete input contract or implementation behavior for empty and invalid rows.

## Out of scope

- Inferring a universal set of key fields for all domains.
- Changing existing non-grouped rule evaluation.
- Defining behavior for empty groups, invalid rows, or partial evaluation failures before the input contract is decided.

## Sources

- Pinned Story source: `dec-18-2` — evaluation groups (copy)

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which representation should this Story use? _(version 1)_
  - **Answer:** Row array plus declared key field names; each output row carries the original row, declared key values and its own evaluation result.
- **Q-002:** Since the chosen row-array contract is a different input shape, should planning use a new dedicated endpoint (recommended: `POST /api/evaluate/group`) to preserve existing request validation, or extend `/api/evaluate` with an alternate request shape? _(version 1)_
  - **Answer:** Extend `POST /api/evaluate` with an alternate row-array request shape.
- **Q-003:** The `/api/evaluate` row-array variant needs a response shape distinct from the existing single `EvaluationResponse`. Which output should this plan target? A response envelope is recommended because it clearly names per-row data, key metadata and that row's evaluation result. _(version 1)_
  - **Answer:** Envelope with results array; each entry has row, keys and evaluation.
- **Q-004:** How should the endpoint handle an empty rows array and a malformed row? Suggested defaults are an empty results array for no rows, and rejecting the whole request for a malformed row rather than returning a partial result. _(version 1)_
  - **Answer:** Return the normal response envelope with an empty results array for an empty row list; return an error result for a malformed row and continue evaluating other rows.
<!-- singularity-flow:planning-clarifications:end -->

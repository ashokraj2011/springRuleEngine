# Specification — dec-16-2

## Agent brief

The rule engine must support evaluation of ordered input tuples row by row for customers
with multiple accounts. Callers configure the fields that identify each row, and every
evaluated result retains those key values as metadata. The principal actor is an
application integrator invoking the existing rule grammar/parser. The primary example
evaluates `balance > 100 AND status = active` for each account, preserving input order.
Invalid rows or expressions are rejected using repository-standard validation errors.
This Story covers row-wise evaluation and functional/Maven verification; grouping,
aggregation, updates, deletes, persistence changes, and new performance targets are
excluded unless already supported.

## Actors

- **Application integrator:** supplies ordered tuples, configured key-field names, and a
  rule expression; may consume row-wise evaluation results and their metadata.
- **Rule engine:** evaluates each row with the existing grammar/parser, preserves key
  metadata and ordering, and reports validation failures.
- **Test maintainer:** runs Maven and functional tests; has no authority to broaden the
  feature scope.

## User scenarios

### S1 — Evaluate each account row while retaining its configured composite key

**Priority:** P1  
**Actor:** Application integrator  
**Context:** A customer has multiple account rows represented as ordered tuples containing
configured key fields and rule attributes.

- **Given** ordered rows containing `customerId`, `accountNumber`, `balance`, and `status`,
  with `customerId` and `accountNumber` configured as the composite key
  **When** the integrator evaluates the existing rule grammar expression
  `balance > 100 AND status = active`
  **Then** the engine evaluates each row independently, returns the outcomes in input
  order, and retains both configured key values as metadata on each result.

- **Given** the same row-wise operation with a different configured set of key-field names
  **When** the integrator evaluates the rule
  **Then** the result metadata contains the values of those configured fields without
  requiring the key names to be fixed to the example.

### S2 — Reject malformed rows or invalid rule input

**Priority:** P1  
**Actor:** Application integrator  
**Context:** Input is missing a configured key or rule attribute, contains a malformed row,
  or contains an invalid rule expression.

- **Given** one or more rows or an expression that fails the input requirements
  **When** the integrator requests evaluation
  **Then** the engine rejects the request with a clear repository-standard validation
  error and does not return a successful evaluation result.

### S3 — Verify the feature through the project test workflow

**Priority:** P1  
**Actor:** Test maintainer  
**Context:** The implementation and functional tests are available in the Maven project.

- **Given** the row-wise composite-key example and its rule-grammar functional cases
  **When** the maintainer runs the Maven test workflow
  **Then** the Maven tests and functional tests execute and pass for the specified behavior.

## Failure and empty states

- **Empty:** An empty input sequence produces no row outcomes and does not invent key
  metadata; behavior for an empty sequence follows the existing engine contract.
- **Failure:** Missing configured key fields, missing rule attributes, malformed rows, or an
  invalid expression is rejected with a repository-standard validation error.
- **Partial:** A request does not return a successful partial result when any input is
  invalid; the operation reports validation failure instead.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `DEC-16-2:REQ-001` | S1 | success |
| `DEC-16-2:REQ-002` | S1 | boundary |
| `DEC-16-2:REQ-003` | S2 | failure |
| `DEC-16-2:AC-001` | S1 | success |
| `DEC-16-2:AC-002` | S3 | success |

## Permissions

Any application integrator able to invoke the existing rule engine API/library may supply
the rows, configured key fields, and expression. This Story introduces no new role,
authorization boundary, or privileged operation. A caller without access to the existing
engine invocation receives the existing access failure rather than a new feature-specific
response.

## Boundary conditions

- Key-field names are caller-configured; the implementation must not assume that
  `customerId` and `accountNumber` are universal names.
- Every evaluated result retains the configured key values and the original row order.
- Missing configured keys, missing rule attributes, malformed rows, and invalid expressions
  are validation failures, not successful false evaluations.
- The request specifies no maximum row count, timeout, throughput, or new performance
  target. Existing platform limits and behavior apply.
- Grouping, aggregation, updates, deletes, and persistence changes are excluded unless
  already provided by the existing engine.

## Requirements

- The engine evaluates an ordered tuple sequence row by row using the existing rule
  grammar/parser, including the example `balance > 100 AND status = active`, and returns
  one outcome per valid input row. *(S1)* [DEC-16-2:REQ-001] [scope:SRI-6012010b7ce8]
    For any: ordered input sequence whose rows contain the configured rule attributes
    Rule: outcome[i] = (balance[i] > 100 AND status[i] = active) for every valid row index i.
- The engine preserves input order in its row outcomes and retains every caller-configured
  key field and value as result metadata; the example composite key is `customerId` plus
  `accountNumber`. *(S1)* [DEC-16-2:REQ-002]
    For any: valid ordered input sequence and configured key-field names
    Rule: result[i].metadata[key] = input[i][key] for every configured key and result[i] corresponds to input[i].
- The engine rejects missing configured keys, missing rule attributes, malformed rows, and
  invalid rule expressions with a clear repository-standard validation error and no
  successful evaluation result. *(S2)* [DEC-16-2:REQ-003]
- Maven tests and functional tests based on the rule grammar cover the row-wise
  composite-key example and pass. *(S3)* [DEC-16-2:AC-001] [scope:SRI-e2761826092c]
- Functional verification demonstrates the grammar expression, row-wise evaluation,
  composite-key metadata, and preserved input order. *(S1, S3)* [DEC-16-2:AC-002] [scope:SRI-60b2220be12d]

## Executable rules

- `DEC-16-2:REQ-001`
- `DEC-16-2:REQ-002`
- `DEC-16-2:REQ-003` — validation rejection is observable but has no universal numeric rule.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-16-2:REQ-001` | test | - |
| `DEC-16-2:REQ-002` | test | - |
| `DEC-16-2:REQ-003` | test | - |
| `DEC-16-2:AC-001` | test | `DEC-16-2:AC-001` |
| `DEC-16-2:AC-002` | test | `DEC-16-2:AC-002` |

## Non-functional requirements

None: this Story adds no latency, throughput, availability, accessibility, privacy, or
retention target, and the clarification explicitly establishes no new performance target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing rule grammar/parser remains the source of truth for expression syntax and
  operator semantics.
- Existing engine behavior defines the representation of an empty input sequence and the
  repository-standard validation error format.
- Persistence and grouping capabilities, if already present, are not changed by this Story.

## Out of scope

- Grouping or aggregation across rows.
- Updates, deletes, or persistence/schema changes.
- Replacing or extending the existing rule grammar beyond the example needed for functional
  coverage.
- New UI, endpoint, authorization model, row-count limit, or performance target.

## Sources

- Pinned Story source: `dec-16-2`, including the requested row-wise evaluation and Maven
  functional-test acceptance criterion.
- Recorded clarification answers for specification generation 1: scope, grammar,
  configurable key metadata, validation failure behavior, and test/order acceptance.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which public interface should the implementation use for row-wise evaluation? The current `/api/evaluate/batch` endpoint accepts one data map and a list of rules, so extending it to accept ordered rows would change its contract; adding a dedicated endpoint/model would preserve existing callers but introduce a new surface. _(version 1)_
  - **Answer:** extend_batch
<!-- singularity-flow:planning-clarifications:end -->

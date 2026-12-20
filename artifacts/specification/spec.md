# Specification — dec-20-2

## Agent brief

Add evaluation-group-based rule evaluation for JSON array data in namespace entities. For a rule containing AND terms with the same `evaluation_group`, the rule engine shall evaluate those terms against each data row identified by that namespace's declared key metadata. Accounts and customers are separate namespaces; account rows carry customer ID and account number as keys. For any row with an absent required field or unmatched key/rule value, the engine shall skip that row. The result shall be a collection containing the evaluated primary-key result and a boolean for each row. Unit and functional Maven tests shall verify row-wise AND evaluation and key handling.

## Actors

- **Rule author:** supplies a rule JSON document and assigns fields to namespaces and evaluation groups.
- **Rule engine consumer:** submits JSON namespace data and requests evaluation.
- **Automated test suite:** verifies rule grammar and evaluation behavior.

## User scenarios

### S1 — Evaluate matching accounts row by row

**Priority:** P1
**Actor:** Rule engine consumer
**Context:** The `accounts` namespace contains an array of account rows, and the namespace metadata defines customer ID and account number as the primary key.

- **Given** the accounts namespace contains one matching row and one non-matching row with declared primary keys.
  **When** the engine evaluates an AND rule with `evaluation_group: "1"` against the accounts array.
  **Then** the result collection contains separate entries for both rows, with true for the matching row and false for the non-matching row.

### S2 — Skip a row with missing required data

**Priority:** P1
**Actor:** Rule engine consumer
**Context:** Namespace data contains account rows and one or more required fields may be absent.

- **Given** the accounts namespace contains a row missing a field referenced by a rule term.
  **When** the engine evaluates the rule against that row.
  **Then** the engine skips the row without producing a true result for it.

### S3 — Preserve namespace and key separation

**Priority:** P2
**Actor:** Rule author
**Context:** The input has separate `accounts` and `customers` namespace arrays with namespace-specific primary-key metadata.

- **Given** rule terms reference fields in an accounts row and a separate customers row.
  **When** the engine forms and evaluates rows.
  **Then** it uses each namespace's own key definition and does not merge account rows across customers or account numbers.

### S4 — Unit and functional rule-grammar verification

**Priority:** P1
**Actor:** Automated test suite
**Context:** Maven test infrastructure is available for the rule grammar.

- **Given** Maven unit tests and functional tests use representative evaluation-group rules and JSON data.
  **When** unit tests and functional tests execute.
  **Then** matching, non-matching, missing-field, and namespace-key behaviors are exercised by named rule grammar tests. [scope:SRI-e2761826092c]

## Failure and empty states

- **Empty:** An empty namespace array produces an empty result collection.
- **Failure:** Invalid rule structure is outside this specification; existing rule grammar behavior shall remain unchanged.
- **Partial:** If one row is incomplete or has no required field, skip that row and evaluate the remaining rows.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `DEC-20-2:REQ-001` | S1 | success |
| `DEC-20-2:REQ-002` | S1 | success |
| `DEC-20-2:REQ-003` | S1 | success |
| `DEC-20-2:REQ-004` | S2 | failure |
| `DEC-20-2:REQ-005` | S3 | boundary |
| `DEC-20-2:REQ-006` | S4 | success |
| `DEC-20-2:AC-001` | S1 | success |
| `DEC-20-2:AC-002` | S1 | success |
| `DEC-20-2:AC-003` | S2 | failure |
| `DEC-20-2:AC-004` | S3 | boundary |
| `DEC-20-2:AC-005` | S4 | success |

## Permissions

Not applicable: this is a library-level rule evaluation capability with no role or authorization model described in the pinned source.

## Boundary conditions

- An evaluation row is an element of the selected namespace array.
- A namespace array is evaluated independently; `accounts` and `customers` do not imply a shared implicit primary key.
- The primary-key fields are supplied as metadata with each namespace's data.
- An empty namespace array produces no evaluated rows.
- A row with one or more missing required fields is skipped.
- A row with all required fields present is evaluated once against each term in the same evaluation group.
- No numeric precision, array size limit, timeout, or result ordering guarantee is specified by the pinned source.

## Requirements

- The engine shall read namespace data as arrays and evaluate one namespace element as one row. *(S1)* [DEC-20-2:REQ-001]
- The engine shall group rule terms by the term field's `evaluation_group` and evaluate terms in the same group together with AND semantics. *(S1)* [DEC-20-2:REQ-002]
- The engine shall emit one result entry for each evaluated row containing the row's declared primary-key values and a boolean result. *(S1)* [DEC-20-2:REQ-003]
- The engine shall skip an evaluated row when a required field is absent. *(S2)* [DEC-20-2:REQ-004]
- The engine shall apply each namespace's own declared primary-key metadata and shall not infer an implicit key across namespaces. *(S3)* [DEC-20-2:REQ-005]
- The engine shall leave existing rule-grammar behavior unchanged while adding evaluation-group support. *(S4)* [DEC-20-2:REQ-006]

- A matching row shall produce `true` when every term in its evaluation group matches. *(S1)* [DEC-20-2:AC-001]
- A collection containing mixed matching and non-matching rows shall preserve a separate boolean entry for each evaluated row. *(S1)* [DEC-20-2:AC-002]
- A row with an absent required field shall not produce a result entry or true result. *(S2)* [DEC-20-2:AC-003]
- Account rows shall use customer ID and account number as their declared account primary-key fields; separate namespaces shall remain separate. *(S3)* [DEC-20-2:AC-004]
- Maven unit tests shall cover matching, non-matching, missing-field, and namespace-key behavior, and functional tests shall execute a rule-grammar example for this feature. [scope:SRI-e2761826092c] *(S4)* [DEC-20-2:AC-005]

## Executable rules

None: this requirements-only specification defines row-wise composition across JSON namespaces rather than a standalone numeric or boolean function. The observable rules are covered by the test criteria for the matching, non-matching, missing-field, and namespace-key scenarios.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-20-2:REQ-001` | test | `DEC-20-2:AC-001` |
| `DEC-20-2:REQ-002` | test | `DEC-20-2:AC-001` |
| `DEC-20-2:REQ-003` | test | `DEC-20-2:AC-002` |
| `DEC-20-2:REQ-004` | test | `DEC-20-2:AC-003` |
| `DEC-20-2:REQ-005` | test | `DEC-20-2:AC-004` |
| `DEC-20-2:REQ-006` | test | `DEC-20-2:AC-005` |
| `DEC-20-2:AC-001` | test | `DEC-20-2:AC-001` |
| `DEC-20-2:AC-002` | test | `DEC-20-2:AC-002` |
| `DEC-20-2:AC-003` | test | `DEC-20-2:AC-003` |
| `DEC-20-2:AC-004` | test | `DEC-20-2:AC-004` |
| `DEC-20-2:AC-005` | test | `DEC-20-2:AC-005` |

## Non-functional requirements

None: the pinned source specifies no measurable latency, throughput, availability, privacy, retention, or accessibility requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- **Assumption:** The namespace data includes its key metadata; the key is not inferred from a rule unless namespace metadata explicitly supplies it. *(S3)*
- **Assumption:** A JSON boolean value in a result collection is the boolean per evaluated row. The exact JSON property names for primary-key values and the boolean are implementation-defined unless existing project conventions specify them. *(S1)*

## Out of scope

- UI presentation or API endpoint design.
- Datasource connection implementation for `CASGraphQL`.
- Numeric precision limits, ordering guarantees, and performance targets not stated by the pinned source.
- Authorization and role models.
- Changes to rule grammar outside evaluation-group and namespace-row behavior.

## Sources

- **Story source:** `dec-20-2` — pinned manual request and acceptance criteria. The pinned request describes evaluation groups, JSON namespace arrays, namespace-specific primary keys, row-wise AND evaluation, skip behavior, and result collection semantics.
- No supporting documents were attached to this Story.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Should rule terms remain nested as `{field:{name,namespace,datasource,evaluation_group},operator,value}` or should the implementation flatten it to existing fields such as `field`, `operator`, and evaluation group separately? _(version 1)_
  - **Answer:** Yes, keep the nested rule term field shape.
- **Q-002:** Where and how should namespace primary keys be supplied? _(version 1)_
  - **Answer:** In the data; the account array should include `keys`: `["account_mumber", "customer_id"]`.
<!-- singularity-flow:planning-clarifications:end -->

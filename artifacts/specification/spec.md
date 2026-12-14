# Specification — ashok-101

## Agent brief

Add rule evaluation over relation-like rows grouped by a rule's namespace. A rule author supplies a namespace-specific SQL-like predicate; the engine evaluates it independently for each row and reports whether that row matches. The account example is a predicate for `balance > 100 AND status = 'active'`; other namespaces may have different attributes. The Story also requires a rule grammar and functional tests run through Maven. The precise result representation and behavior for invalid or missing data remain open.

## Actors

- **Rule author/caller:** supplies the rule and its namespace; the Story does not define a distinct authorization model.
- **Rule engine:** evaluates the supplied predicate against rows in the named namespace.

## User scenarios

### S1 — Evaluate each account row against a rule

**Priority:** P1
**Actor:** Rule author/caller
**Context:** An account namespace contains relation-like rows with `balance` and `status` attributes.

- **Given** account rows with balances 101, 100, and 150, where the 101 row is active, the 100 row is active, and the 150 row is inactive
  **When** the engine evaluates `account.balance > 100 AND account.status = 'active'`
  **Then** it reports a match for the 101 active row and no match for the other two rows, evaluating each row independently.

### S2 — Evaluate namespace-specific attributes

**Priority:** P2
**Actor:** Rule author/caller

- **Given** a namespace whose attributes differ from the account example
  **When** a rule names that namespace and refers to its attributes
  **Then** the namespace selects the rows to evaluate and its rule may use its own attribute names; the engine does not require every namespace to use account fields.

## Failure and empty states

- **Empty:** A namespace with no rows produces no row-level evaluations.
- **Failure:** The Story does not specify behavior for an unknown namespace, malformed rule, missing attribute, or incompatible value; these remain open contract questions.
- **Partial:** The Story does not specify partial evaluation or dependency-failure behavior.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `ASHOK-101:REQ-001` | S1 | success |
| `ASHOK-101:REQ-002` | S1 | success |
| `ASHOK-101:REQ-003` | S2 | success |
| `ASHOK-101:AC-001` | S1 | boundary |
| `ASHOK-101:AC-002` | S1 | success |
| `ASHOK-101:AC-002` | S2 | success |

## Permissions

Not specified: the Story defines rule evaluation, not user roles or access control.

## Boundary conditions

- The example's strict `balance > 100` condition does not match a balance of exactly 100.
- No general row-count, size, or timeout limits are specified.
- Behavior for missing attributes, incompatible values, unknown namespaces, and malformed rules remains unspecified.

## Requirements

- A rule's namespace identifies the relation group whose rows are evaluated. *(S1, S2)* [ASHOK-101:REQ-001]
- The engine evaluates the rule independently against each row in the named namespace and makes a row-level match/no-match result observable. *(S1)* [ASHOK-101:REQ-002]
- The proposed minimum SQL-like grammar supports a namespace-qualified predicate, numeric `>` comparisons, string `=` comparisons, and `AND`, sufficient to express the pinned account example; attribute names may vary by namespace. The Maven test suite includes functional tests of this grammar and row-wise namespace evaluation [scope:SRI-e2761826092c]. *(S1, S2)* [ASHOK-101:REQ-003]
    For any: account row with numeric `balance` and string `status`, evaluated against the pinned account example
    Rule: match(row) = (row.balance > 100 AND row.status = 'active')

- For the example predicate, a row matches only when its balance is greater than 100 and its status equals `active`; the test cases include balance 100 and an inactive row. *(S1)* [ASHOK-101:AC-001]
- Maven tests include functional tests of the rule grammar and row-wise namespace evaluation, including the account example and namespace-specific attributes. *(S1, S2)* [ASHOK-101:AC-002]

## Executable rules

`ASHOK-101:REQ-003`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `ASHOK-101:REQ-001` | test | - |
| `ASHOK-101:REQ-002` | test | - |
| `ASHOK-101:REQ-003` | test | - |
| `ASHOK-101:AC-001` | test | `ASHOK-101:AC-001` |
| `ASHOK-101:AC-002` | test | `ASHOK-101:AC-002` |

## Non-functional requirements

None: the pinned Story specifies no non-functional requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The rule condition's namespace is the key used to select its relation group, and each namespace may have different attributes (recorded clarification, specification generation 1). The minimum grammar above is a proposed starting scope accepted for specification; it does not claim compatibility with a particular SQL dialect.

Open questions for later resolution: the exact result representation; behavior for unknown namespaces, missing attributes, malformed rules, and incompatible values; and the broader grammar or SQL dialect, if more than the proposed minimum is required.

## Out of scope

This specification does not claim full SQL compatibility, aggregation, projection, joins, or cross-namespace evaluation; none is requested by the pinned Story.

## Sources

- Pinned Story source: `.sflow-state/source.json` (description and Maven/functional-test acceptance criterion).
- Recorded human clarifications: specification generation 1.
- No supporting documents were supplied.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The repository inspection found a material interface mismatch to resolve before I can write an implementable plan. The current `/api/evaluate` accepts one JSON `RuleDefinition` and one data object; `/api/evaluate/batch` accepts multiple rules against one data object. Neither accepts a namespace’s relation rows, and the engine currently evaluates a `ConditionNode` tree rather than parsing a SQL-like expression. Please choose or describe the interface you want; the suggestions below preserve the existing endpoint contracts by default. _(version 1)_
  - **Answer:** new_endpoint
- **Q-002:** The approved specification asks for a SQL-like rule grammar; the current engine accepts a JSON condition tree. Which should callers provide? _(version 1)_
  - **Answer:** sql_text
- **Q-003:** Suggested shape: input rows grouped under their namespace (for example `account: [...]`) and output gives one match/no-match result corresponding to each input row. Confirm or describe your preferred JSON input and output shape. _(version 1)_
  - **Answer:** Use the suggested namespace-to-rows input and per-row match/no-match output
<!-- singularity-flow:planning-clarifications:end -->

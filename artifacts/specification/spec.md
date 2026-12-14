# Specification — dec-14-1

## Agent brief

Add evaluation-group behavior to the rule engine so an application can evaluate a rule across multiple account rows for one customer. The engine must apply the existing rule grammar row by row to ordered tuples of customer account attributes, and return a Boolean group result that is true when at least one row satisfies the rule. The principal actors are a rule author and an application caller. Maven tests and functional tests based on the existing rule grammar must verify the behavior. This specification does not define a new grammar, public API shape, UI, or per-row result format.

## Actors

- **Rule author:** defines rules using the existing rule grammar.
- **Application caller:** supplies a group of account attribute tuples and requests one Boolean evaluation result.
- **Test runner:** runs Maven tests and functional tests that exercise the rule grammar.

## User scenarios

### S1 — Evaluate multiple account rows

**Priority:** P1
**Actor:** Application caller
**Context:** A customer has multiple account rows, and a rule requires an account balance greater than 100 and an active status.

- **Given** at least one account row has balance greater than 100 and status active
  **When** the existing rule grammar evaluates the customer account group
  **Then** the Boolean group result is true

- **Given** no account row has balance greater than 100 and status active
  **When** the existing rule grammar evaluates the customer account group
  **Then** the Boolean group result is false

### S2 — Use the existing grammar for independent functional tests

**Priority:** P1
**Actor:** Test runner
**Context:** A rule and ordered account attribute tuples are available.

- **Given** Maven tests execute and the existing rule grammar is used
  **When** functional test cases cover matching, non-matching, and empty groups
  **Then** the test suite reports Maven test outcomes and verifies the observable Boolean group result

## Failure and empty states

- **Empty:** An empty account row group produces false.
- **Failure:** A malformed or unsupported rule remains subject to the existing rule-engine behavior; this specification does not add new error text or error types.
- **Partial:** Evaluation stops on a successful row? No: the specification requires only a Boolean result and does not expose per-row details. The group is true when at least one row satisfies the rule.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `DEC-14-1:REQ-001` | S1 | boundary |
| `DEC-14-1:REQ-002` | S1 | success |
| `DEC-14-1:REQ-002` | S1 | failure |
| `DEC-14-1:REQ-003` | S2 | success |
| `DEC-14-1:BEH-001` | S1 | success |
| `DEC-14-1:BEH-001` | S1 | failure |
| `DEC-14-1:AC-001` | S1 | success |
| `DEC-14-1:AC-001` | S1 | failure |
| `DEC-14-1:AC-001` | S1 | boundary |
| `DEC-14-1:AC-002` | S2 | success |

## Permissions

Not applicable: the pinned Story defines library-style rule evaluation behavior and provides no role or authorization distinction.

## Boundary conditions

- A group is a collection of ordered account attribute tuples.
- An account row matches only when all rule predicates applicable to that row match.
- The account balance threshold example has no implementation-specific boundary requirement beyond balance greater than 100 and status equal to active.
- An empty group evaluates false.
- If at least one row matches, the group result is true; if every row fails, the result is false.
- The specification does not define tuple cardinality, ordering, duplicate handling, or maximum group size because the pinned evidence does not provide those limits.

## Requirements

- Evaluate an ordered collection of account attribute tuples with the existing rule grammar, applying the rule to each row independently. *(S1)* [DEC-14-1:REQ-001]
  - For any: account attribute tuple row
    Rule: the existing rule grammar determines whether that row matches
- Return one Boolean group result: true if at least one row matches and false if no row matches or the group is empty. *(S1)* [DEC-14-1:REQ-002] [scope:SRI-e89f8ccc66ab]
  - For any: account row group G containing rowMatch values
    Rule: groupResult(G) == any(rowMatch)
- Provide Maven test and functional test coverage for row-wise evaluation using the existing rule grammar. *(S2)* [DEC-14-1:REQ-003] [scope:SRI-e2761826092c]
- The example account rule is satisfied by a row only when that row has balance greater than 100 and status active. *(S1)* [DEC-14-1:BEH-001]

- The group evaluation has a Boolean true outcome for at least one matching account row and a false outcome when no row matches. *(S1)* [DEC-14-1:AC-001]
- Maven test and functional test results cover a matching row, a non-matching row, and an empty group. *(S2)* [DEC-14-1:AC-002]

## Executable rules

- `DEC-14-1:REQ-002`
- `DEC-14-1:BEH-001`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-14-1:REQ-001` | test | `DEC-14-1:AC-001` |
| `DEC-14-1:REQ-002` | test | `DEC-14-1:AC-001` |
| `DEC-14-1:REQ-003` | test | `DEC-14-1:AC-002` |
| `DEC-14-1:BEH-001` | test | `DEC-14-1:AC-001` |
| `DEC-14-1:AC-001` | test | `DEC-14-1:AC-001` |
| `DEC-14-1:AC-002` | test | `DEC-14-1:AC-002` |

## Non-functional requirements

None: the pinned request provides no measurable latency, throughput, availability, privacy, retention, accessibility, or security requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing rule grammar is retained for this Story; no new grammar syntax is specified.
- The data interface supplies account attribute tuples to the rule engine in row-wise form.
- A successful group result is a Boolean only; per-row result details are not required.
- For a rule example based on balance and status, at least one matching row makes the group true.

## Out of scope

- Designing or changing the existing rule grammar.
- Adding UI controls or endpoints.
- Defining a new public API or tuple data format.
- Returning per-row evaluation details.
- Defining tuple cardinality, ordering, duplicate handling, or maximum group size.
- Adding error wording or new malformed-rule behavior.

## Sources

- The pinned manual Story source: `dec-14-1` description and acceptance criterion.
- No supporting documents were provided.

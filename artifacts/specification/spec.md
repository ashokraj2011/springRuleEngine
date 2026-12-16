# Specification — gx-story

## Agent brief

The rule engine shall evaluate grouped account data row by row rather than treating a customer or account collection as one value. The requested outcome is a row-wise evaluation where each tuple contains the rule attributes, named primary-key metadata is preserved, and a rule over the example fields can determine whether an account is active and has a balance greater than 100. The principal actor is a rule author or application consumer invoking evaluation from the existing library interface. Primary-key field names are context or rule metadata and may differ between evaluation contexts. Maven and functional tests shall prove the behavior using the existing rule grammar.

## Actors

- **Rule author:** Defines the rule grammar and supplies or selects the primary-key metadata for the evaluation context. The author may configure which fields identify a row but may not silently change the pinned requested intent.
- **Application consumer:** Supplies grouped account data to the rule engine and receives or observes each row's evaluation result. The consumer is responsible for providing primary-key metadata and tuple values required by that context.

## User scenarios

### S1 — Evaluate one account tuple independently
**Priority:** P1
**Actor:** Rule author
**Context:** A customer has an account with balance and status attributes, and the rule checks balance greater than 100 and status active.

- **Given** customerId `C1`, accountNumber `A1`, balance `150`, and status `active`
  **When** the existing rule grammar evaluates the tuple
  **Then** the row is evaluated successfully against the rule and is reported as satisfying the active-account condition

- **Given** customerId `C1`, accountNumber `A1`, balance `80`, and status `active`
  **When** the existing rule grammar evaluates the tuple
  **Then** the row is evaluated successfully and does not satisfy the balance threshold

### S2 — Preserve primary-key metadata across a customer's account rows
**Priority:** P1
**Actor:** Application consumer
**Context:** A customer has multiple account tuples and primary-key fields are identified for the evaluation context.

- **Given** ordered account tuples carry customerId and accountNumber as named metadata
  **When** the engine evaluates each tuple row by row
  **Then** each evaluation result remains associated with that tuple's customerId and accountNumber

### S3 — Verify row-wise behavior with Maven functional tests
**Priority:** P1
**Actor:** Rule author
**Context:** The repository's rule grammar supports Maven test execution.

- **Given** functional test data contains ordered tuples for more than one account
  **When** Maven tests execute the grammar-based functional cases
  **Then** passing tests establish that matching, non-matching, and independently evaluated rows are covered [scope:SRI-e2761826092c]

## Failure and empty states

- **Empty:** With no tuples to evaluate, the engine produces no per-row outcomes; it does not infer success from an absent row.
- **Failure:** Invalid or unavailable rule-context behavior remains to be aligned with existing rule grammar behavior. Until that decision is recorded, no new error wording or return contract is specified.
- **Partial:** Rows with different primary-key metadata are evaluated independently; a result for one row does not imply the result for another row.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `GX-STORY:REQ-001` | S1 | success |
| `GX-STORY:REQ-001` | S1 | boundary |
| `GX-STORY:REQ-002` | S1 | success |
| `GX-STORY:REQ-002` | S1 | boundary |
| `GX-STORY:REQ-003` | S2 | success |
| `GX-STORY:REQ-004` | S2 | success |
| `GX-STORY:REQ-005` | S3 | success |
| `GX-STORY:REQ-006` | S1 | boundary |
| `GX-STORY:AC-001` | S1 | success |
| `GX-STORY:AC-002` | S3 | success |
| `GX-STORY:AC-003` | S1 | boundary |

## Permissions

- **Rule author:** May define rules and primary-key metadata for an evaluation context.
- **Application consumer:** May supply grouped tuple data and request evaluation, subject to the existing engine's interface permissions.
- **Reader:** No additional permissions or UI are specified.

## Boundary conditions

- A tuple is evaluated once as an independent row.
- The example primary keys are customerId and accountNumber; other contexts may define different primary-key fields.
- Named primary-key metadata is part of each ordered row representation.
- With no tuples, no row result exists.
- Numeric balance uses the existing rule-engine comparison semantics. The boundary of balance `100` is not stated as greater than or equal to `100`; the pinned example requires a balance more than `100`.
- Missing values or primary-key metadata require a decision after review of existing grammar and engine behavior; this is deferred rather than invented.

## Requirements

- Each ordered tuple is evaluated independently as a row by the existing rule grammar. *(S1)* [GX-STORY:REQ-001]
- A row satisfies the example active-account rule only when status is active and balance is greater than 100. *(S1)* [GX-STORY:REQ-002]
  For any: number balance and string status
  Rule: activeAccountRow(balance, status) == (status == "active" AND balance > 100)
- Primary-key values must remain associated with their tuple row as named metadata. *(S2)* [GX-STORY:REQ-003]
- Primary-key field names may be configured differently for other evaluation contexts and must be supplied for each row. *(S2)* [GX-STORY:REQ-004]
- Maven tests shall include functional tests based on the rule grammar for independently evaluated and grouped account tuples. *(S3)* [GX-STORY:AC-001] [scope:SRI-e2761826092c]
- The Maven test suite shall cover at least one satisfying row, one non-satisfying row, and the association of each result with its primary-key metadata. *(S1, S2, S3)* [GX-STORY:AC-002] [scope:SRI-e2761826092c]

## Executable rules

`GX-STORY:REQ-002`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `GX-STORY:REQ-001` | test | `GX-STORY:AC-002` |
| `GX-STORY:REQ-002` | test | `GX-STORY:AC-002` |
| `GX-STORY:REQ-003` | test | `GX-STORY:AC-002` |
| `GX-STORY:REQ-004` | test | `GX-STORY:AC-002` |
| `GX-STORY:REQ-005` | test | `GX-STORY:AC-002` |
| `GX-STORY:REQ-006` | inspection | `GX-STORY:AC-003` |
| `GX-STORY:AC-001` | test | `GX-STORY:AC-001` |
| `GX-STORY:AC-002` | test | `GX-STORY:AC-002` |
| `GX-STORY:AC-003` | inspection | `GX-STORY:AC-003` |

## Non-functional requirements

- The row-wise evaluation shall not require an application to evaluate all tuples again when only one tuple changes. Verification method: functional tests inspect independent row inputs and outcomes. [GX-STORY:REQ-005] [scope:SRI-e2761826092c]
- The specification introduces no prescribed latency, throughput, availability, privacy, retention, or visual requirement. *(N/A)* [GX-STORY:REQ-006]

- Inspection confirms that this specification adds no UI, endpoint, database, migration, security, or deployment requirement beyond the pinned request. *(S1)* [GX-STORY:AC-003]

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing rule grammar is the grammar to extend; no new grammar syntax is inferred in this specification.
- Primary-key field names are context metadata supplied before evaluation.
- Metadata is represented as named fields alongside the ordered tuple attributes.
- Missing required values and missing primary-key metadata are deferred for a follow-up decision after existing rule grammar and engine behavior are reviewed.

## Out of scope

- UI controls or endpoint definitions.
- Inventing a new rule grammar, rule syntax, or error contract.
- Database, migration, security, deployment, and non-functional targets not stated by the pinned Story.
- Defining behavior for malformed or missing row values until the existing engine behavior is reviewed.

## Sources

- No supporting documents were provided.
- `DOC-001 — .sflow-state/source.json`: pinned manual Story containing the requested row-wise evaluation outcome and Maven functional-test acceptance criterion.

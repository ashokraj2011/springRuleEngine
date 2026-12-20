# Specification — dec-20-1

## Agent brief

Add rule evaluation over arrays of entity records. A caller supplies JSON-based conditions and receives a true/false evaluation for each row, without one row's values affecting another. Rows carry their identifying keys as metadata; the key fields may differ by namespace. The motivating example evaluates each account for balance greater than 100 and active status. Acceptance requires Maven tests and functional tests using the rule grammar. The precise JSON envelope and grammar encoding below are proposed contract choices where the Story delegated the decision.

## Actors

- **Rule-engine caller:** supplies a namespace's records and a JSON rule, and consumes each row's boolean result. The request names no separate administrative or end-user role.

## User scenarios

### S1 — Evaluate each account row against a condition

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** A customer has multiple accounts, represented as rows in the account namespace.

- **Given** account rows with balance and status attributes and a JSON rule expressing balance greater than 100 and status equal to active
  **When** the caller evaluates the namespace's rows
  **Then** the engine evaluates each row independently and produces a true or false result for each row according to that row's values.

### S2 — Preserve namespace-specific identifying keys

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The identity of an entity can use different key fields in different namespaces.

- **Given** account rows identified by customer ID and account number
  **When** the caller supplies the rows for evaluation
  **Then** both identifying values are present as metadata on their respective rows and are not treated as a fixed global key definition.

### S3 — Verify behavior through Maven and grammar-based functional tests

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The requested feature is evaluated against a JSON-based rule grammar.

- **Given** the row-evaluation behavior and JSON rule grammar
  **When** the Maven test suite and functional tests for that grammar are run
  **Then** the tests verify row-wise boolean outcomes for the account condition described in S1.

## Failure and empty states

- **Empty:** No empty-array result behavior is specified by the Story; do not infer an additional result contract here.
- **Failure:** The Story does not define behavior or error details for malformed JSON, unknown grammar constructs, or invalid row values. Preserve existing rule-engine behavior for these cases unless separately specified.
- **Partial:** The Story specifies row-wise evaluation but does not define partial-result behavior if one row cannot be evaluated.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `DEC-20-1:REQ-001` | S1 | success |
| `DEC-20-1:REQ-002` | S2 | success |
| `DEC-20-1:REQ-003` | S1 | success |
| `DEC-20-1:AC-001` | S3 | success |
| `DEC-20-1:AC-002` | S3 | success |

## Permissions

Not applicable: the Story specifies rule evaluation behavior and does not define access control or role-based permissions.

## Boundary conditions

- Rows are evaluated independently; the result for a row depends on that row's attributes and the supplied rule.
- The example's rule conditions are balance greater than 100 and status equal to active. No numeric bounds or input-size limits are specified.
- Key fields are namespace-specific; customer ID and account number are the example keys, not a requirement that every namespace use those fields.
- Invalid-input and empty-input behavior is not specified beyond the existing rule-engine behavior noted under Failure and empty states.

## Requirements

- The engine must accept a JSON array of records for a namespace and evaluate the supplied JSON-based condition against each record independently, producing one boolean outcome per row. The account example's rule is balance greater than 100 AND status equal to active. *(S1)* [DEC-20-1:REQ-001]
    For any: account row with numeric balance, status text, and result boolean `b`
    Rule: `b == (balance > 100 AND status == "active")`
- Each row must carry its identifying key values as metadata; key-field definitions may vary by namespace. For the account example, the identifying metadata includes customer ID and account number. *(S2)* [DEC-20-1:REQ-002]
- The JSON-based rule grammar must express the account example's conjunction of a greater-than comparison and an equality comparison, and the engine must evaluate those conditions row-wise. *(S1, S3)* [DEC-20-1:REQ-003]
- The Maven test suite must include tests for the specified row-wise behavior. *(S3)* [DEC-20-1:AC-001]
- Functional tests based on the JSON rule grammar must verify boolean outcomes for multiple rows evaluated against the account example's conditions. *(S3)* [DEC-20-1:AC-002] [scope:SRI-e2761826092c]

## Executable rules

- `DEC-20-1:REQ-001`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `DEC-20-1:REQ-001` | test | - |
| `DEC-20-1:REQ-002` | test | - |
| `DEC-20-1:REQ-003` | test | - |
| `DEC-20-1:AC-001` | test | `DEC-20-1:AC-001` |
| `DEC-20-1:AC-002` | test | `DEC-20-1:AC-002` |

## Non-functional requirements

None: the Story specifies no latency, throughput, availability, accessibility, privacy, or retention targets.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- **Proposed JSON representation:** because the Story delegates the data shape, represent the input as a namespace with an array of records; each record separates identifying `metadata` from rule-evaluated `attributes`. For example, an account record has `metadata` containing `customerId` and `accountNumber`, and `attributes` containing `balance` and `status`. This is a proposed contract, not a previously established repository format.
- **Proposed grammar capability:** the JSON rule grammar supports a conjunction of field predicates, including greater-than for balance and equality for status, sufficient for the stated account example. The exact serialized grammar is an implementation choice.
- Existing rule-engine behavior applies to invalid inputs and unsupported rule constructs; this Story does not request a new error contract.

## Out of scope

- Fixing key fields to customer ID and account number for all namespaces.
- Defining new malformed-input errors, partial-result behavior, or empty-array behavior.
- Specifying a UI, endpoint, transport, or rule-management workflow; none is identified by the Story.

## Sources

- Pinned Story source `dec-20-1`: description and acceptance criterion (“Maven tests and create functional tests based on a rule grammar”).
- Recorded specification clarification, generation 1: conditions use a JSON-based grammar; the JSON representation is delegated; outcomes are true/false.
- No supporting documents were supplied.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase’s current `/api/evaluate/batch` accepts multiple rules against one data map, while the approved requirement needs one rule evaluated independently across many namespace rows. Which REST contract should the plan target? Recommended default: a new dedicated endpoint with a request carrying the namespace rows and rule, preserving existing batch behavior. _(version 1)_
  - **Answer:** Add a dedicated endpoint.
- **Q-002:** The approved specification requires one true/false outcome per input row but does not say how callers correlate outcomes with the namespace-specific keys. For the dedicated endpoint, which response should the plan target? Recommended default: return each row’s metadata alongside its boolean result, so callers can reliably associate outcomes with the primary keys. _(version 1)_
  - **Answer:** Return metadata and boolean per row.
<!-- singularity-flow:planning-clarifications:end -->

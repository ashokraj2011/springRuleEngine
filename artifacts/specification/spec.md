# Specification — yxz

## Agent brief

Extend the existing rule-engine library/API to evaluate rules row-wise within
evaluation groups. A rule term identifies a namespace, field path, datasource,
and evaluation group; data arrives as JSON with arrays under namespaces and
rows carry namespace-specific primary-key metadata. The engine groups rows by
that metadata, evaluates all terms for a group using existing operators and
result conventions, and returns per-group results. The scope excludes new
adapters and CLIs. Malformed or ambiguous grouping metadata is rejected
explicitly. Maven tests and grammar-based functional tests are required
([scope:SRI-e2761826092c]).

## Actors

- **Rule-engine caller:** supplies rule JSON and namespace-array data through the
  existing library/API and consumes the existing result model.
- **Rule-engine implementation:** validates grouping metadata, forms groups, and
  evaluates each group's terms. It has no authority to add a new external
  interface or alter the caller's existing result contract.

## User scenarios

### S1 — Evaluate an account rule for each customer/account group

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** A rule contains account terms in one evaluation group, and the
input contains an `accounts` array with row metadata identifying the
namespace-specific primary key.

- **Given** a group row has `account_type` equal to `BROKERAGE`, nested
  `balances.total` greater than `10000`, and `status` equal to `ACTIVE`
  **When** the caller evaluates the rule against the namespace-array JSON
  **Then** the existing result model reports that group as matching.
- **Given** a group row fails at least one term
  **When** the caller evaluates the same rule
  **Then** the existing result model reports that group as non-matching without
  using values from another group.

### S2 — Evaluate multiple groups independently

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The namespace array contains multiple rows with distinct primary
  keys and the rule terms share an evaluation-group identifier.

- **Given** several valid keyed rows are present
  **When** the caller evaluates the rule
  **Then** the engine returns one existing-model result per evaluation group,
  with each result based only on that group's row values.

### S3 — Reject invalid grouping metadata

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** Input or rule metadata does not provide an unambiguous group.

- **Given** a row is missing required primary-key metadata or two rows produce
  the same key where uniqueness is required
  **When** the caller evaluates the rule
  **Then** the engine returns an explicit validation error and does not report a
  successful group evaluation.

## Failure and empty states

- **Empty:** An empty namespace array produces no group results using the
  existing result conventions; it does not create a synthetic group.
- **Failure:** Missing or duplicate grouping keys, or otherwise malformed
  grouping metadata, produces an explicit validation error through the existing
  error convention.
- **Partial:** If one valid group matches and another valid group does not,
  both per-group outcomes are retained; a group is not allowed to borrow
  fields from another group.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `YXZ:REQ-001` | S1 | success |
| `YXZ:REQ-002` | S1 | boundary |
| `YXZ:REQ-003` | S2 | success |
| `YXZ:REQ-004` | S3 | failure |
| `YXZ:REQ-005` | S1 | success |
| `YXZ:AC-001` | S1 | success |
| `YXZ:AC-002` | S2 | success |
| `YXZ:AC-003` | S3 | failure |

## Permissions

Not applicable: the existing library/API has no actor-specific authorization
boundary in this request. The caller uses the same existing invocation and
result permissions as before.

## Boundary conditions

- The supported input shape is JSON with arrays under namespace/entity names;
  rows must retain the key metadata needed to identify their group.
- A nested field path such as `balances.total` is evaluated using existing
  field-path semantics. An absent path follows the existing engine behavior and
  cannot be silently treated as a value from another row.
- Group identity is namespace-specific and is based on the primary-key
  metadata supplied with each row. Missing or duplicate keys are invalid.
- No new size, latency, throughput, timeout, or persistence limit is introduced
  by this specification.

## Requirements

- The existing rule-engine library/API shall evaluate all terms carrying the
  same evaluation-group identifier against one keyed row/group, rather than
  combining values from unrelated rows. *(S1)* [YXZ:REQ-001]
    For any: valid keyed namespace-array input and a rule whose terms share an evaluation-group identifier
    Rule: each term in a group is evaluated against the same group identity.
- The engine shall support the pinned rule metadata (`name`, `namespace`,
  `datasource`, and `evaluation_group`) and the pinned JSON namespace-array
  input, including nested paths such as `balances.total`. *(S1)* [YXZ:REQ-002]
- The engine shall return one outcome per valid evaluation group using the
  existing result model, preserving both matching and non-matching outcomes.
  *(S2)* [YXZ:REQ-003]
    For any: a set of valid groups
    Rule: result cardinality equals the number of evaluated groups.
- The engine shall reject missing or duplicate namespace-specific primary-key
  metadata with an explicit validation error and shall not emit a successful
  evaluation for invalid grouping metadata. *(S3)* [YXZ:REQ-004]
- The engine shall preserve existing operator and field-path semantics while
  evaluating grouped terms, including equality, greater-than comparison, and
  nested field lookup demonstrated by the pinned example. *(S1)* [YXZ:REQ-005]
- Maven tests and functional tests based on the rule grammar shall cover
  matching and non-matching groups, nested fields, multiple groups, and
  missing or duplicate keys. *(S1, S2, S3)* [YXZ:AC-001]
  [scope:SRI-e2761826092c]
    For any: the listed valid and invalid functional-test fixtures
    Rule: each fixture has an observable assertion for its expected per-group result or validation error.
- Existing Maven test/build commands shall complete successfully with the
  grouped-evaluation behavior covered by the new functional tests. *(S1, S2,
  S3)* [YXZ:AC-002]
- No new application-facing adapter or CLI shall be introduced as part of this
  change. *(S1)* [YXZ:AC-003]

## Executable rules

None: grouped evaluation is an existing library/API behavior whose observable
contract is expressed through per-group results and validation errors, but the
pinned request does not identify a pure function or fixed scalar output that
can be evaluated independently of the existing engine result model.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `YXZ:REQ-001` | test | - |
| `YXZ:REQ-002` | test | - |
| `YXZ:REQ-003` | test | - |
| `YXZ:REQ-004` | test | - |
| `YXZ:REQ-005` | test | - |
| `YXZ:AC-001` | test | `YXZ:AC-001` |
| `YXZ:AC-002` | test | `YXZ:AC-002` |
| `YXZ:AC-003` | inspection | `YXZ:AC-003` |

## Traceability

| Source obligation | Requirement/acceptance clause | Observable assertion | Verification intent |
|---|---|---|---|
| Evaluation terms sharing a group are evaluated row-wise against a keyed group. | `YXZ:REQ-001`, `YXZ:REQ-002` | Matching and non-matching account groups use only their own row values, including `balances.total`. | `S1`; targeted functional tests. |
| Namespace-array JSON contains key metadata and may have multiple rows. | `YXZ:REQ-003`, `YXZ:REQ-004` | Each valid key produces one result; invalid or duplicate keys produce an explicit validation error. | `S2`, `S3`; grouped functional tests. |
| Maven tests and grammar-based functional tests are required [scope:SRI-e2761826092c]. | `YXZ:AC-001`, `YXZ:AC-002` | Fixtures cover the specified success and failure cases and the existing Maven test/build commands pass. | Maven test/build and functional test execution. |
| No adapter or CLI was requested. | `YXZ:AC-003` | Change review finds no new application-facing adapter or CLI. | Inspection. |

## Non-functional requirements

None: this change introduces no new latency, throughput, availability,
accessibility, privacy, or retention target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing library/API and result/error conventions remain the integration
  boundary.
- The existing engine defines how absent field paths and operator type
  mismatches are represented; this specification preserves that behavior rather
  than inventing a new error shape.
- Primary-key metadata is available in the input representation for each
  namespace and can be used to identify a group.

## Out of scope

- New application-facing adapters, endpoints, or command-line interfaces.
- Changes to unrelated rule operators, datasource integrations, authorization,
  persistence, or deployment configuration.
- A new performance target or a replacement for the existing result model.

## Sources

- Pinned Story source `yxz`, including its rule JSON, namespace-array data
  example, and acceptance criterion.
- Clarification responses recorded for specification generation 1.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing interface should the implementation extend for grouped evaluation? The current `/api/evaluate` returns one `EvaluationResponse`, while the approved behavior requires one outcome per group and the pinned rule terms carry metadata (`namespace`, `datasource`, `evaluation_group`). Recommended: extend the existing evaluation model/service in a backward-compatible way, keeping `/api/evaluate` and its single-group behavior unchanged, and add grouped results only through an existing batch/library path if one is suitable; do not add a new endpoint. _(version 1)_
  - **Answer:** Yes; preserve existing single-group behavior and response fields.
- **Q-002:** The compatibility answer is recorded, but the interface choice itself is still unanswered. Which existing path should the plan target for grouped outcomes? _(version 1)_
  - **Answer:** backward_compatible_existing
- **Q-003:** No metadata option was returned. Please provide one concrete choice so the plan can be implementable: `metadata.primaryKey`, direct namespace key fields, rule-declared key fields, or another exact shape. _(version 1)_
  - **Answer:** metadata.primaryKey
<!-- singularity-flow:planning-clarifications:end -->

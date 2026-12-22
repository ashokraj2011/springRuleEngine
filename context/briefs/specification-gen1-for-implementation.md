# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `yxz`
- Producer: `specification` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `daaacd363fec6362706ebfa41b114ac956d194131c35a0eda1c4a5fe4319a927`

## Summary from “Agent brief”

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

## Non-functional requirements

None: this change introduces no new latency, throughput, availability,
accessibility, privacy, or retention target.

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

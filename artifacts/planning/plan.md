# Implementation plan — yxz

## Agent brief

Add grouped evaluation behind the existing Java rule-engine service/evaluator
without adding an endpoint or CLI. Preserve the current single-group
`EvaluationResponse` behavior, parse the approved field metadata while retaining
legacy field strings, group namespace-array rows by `metadata.primaryKey`, and
return the existing `EvaluationResponse` model once per group from the
library/service path. Reject missing or duplicate keys with the existing
validation-error mechanism. Prove the change with grammar-oriented functional
tests and the existing Maven test/build commands.

## Approach

1. Extend the condition model with a backward-compatible field reference that
   accepts the pinned object form (`name`, `namespace`, `datasource`,
   `evaluation_group`) as well as the current string field form. Normalize both
   forms before evaluation; preserve existing operators, nested path lookup, and
   output/trace behavior.
2. Add grouped evaluation to the existing evaluator/service path. Validate the
   rule once, read each namespace array, require each row's
   `metadata.primaryKey`, and group rows by namespace and normalized key. Reject
   missing or duplicate keys through `RuleValidationException`. Evaluate each
   group using a row-scoped data map and return one existing
   `EvaluationResponse` per group. Keep the existing `evaluate` and controller
   contracts unchanged for non-grouped callers.
3. Keep grouping and field-reference normalization in focused helpers inside the
   engine/model boundary so `FieldResolver`, `ValueComparator`, and unrelated
   operators remain reusable and unchanged unless a test exposes a direct
   compatibility defect.
4. Add functional fixtures covering matching, non-matching, multiple groups,
   nested `balances.total`, exact `10000` boundary behavior, missing/duplicate
   keys, and legacy single-group requests. Run `mvn test` and the normal Maven
   build as the final evidence.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ConditionNode.java` | Preserve legacy string fields while binding and exposing structured field metadata. | `YXZ:REQ-002`, `YXZ:REQ-005` |
| `src/main/java/com/ruleengine/model/FieldReference.java` | Add the normalized field reference value object for name, namespace, datasource, and evaluation group. | `YXZ:REQ-002` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Add row grouping, key validation, and per-group evaluation using existing result construction. | `YXZ:REQ-001`, `YXZ:REQ-003`, `YXZ:REQ-004`, `YXZ:REQ-005` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Delegate grouped evaluation through the existing service/library boundary without adding a route. | `YXZ:REQ-003`, `YXZ:AC-003` |
| `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | Add grammar-oriented grouped-evaluation functional coverage and validation failures. | `YXZ:AC-001`, `YXZ:AC-002` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add regression assertions that the existing single-group API response remains unchanged. | `YXZ:AC-002`, `YXZ:AC-003` |

## Sequencing

1. Add `FieldReference` and compatible `ConditionNode` binding/normalization;
   this unblocks parsing both rule representations.
2. Implement key extraction and group partitioning in `RuleEvaluator`, then
   route each partition through the existing node evaluator and result builder;
   this unblocks per-group result assertions.
3. Add the service delegation and functional fixtures, including malformed
   metadata cases and the exact numeric boundary; this unblocks complete
   clause coverage.
4. Run focused tests, then `mvn test` and the repository Maven build. Reconcile
   any changed callers or constructor signatures before handoff.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `YXZ:AC-001` | - | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | test-only | Grammar fixtures assert matching/non-matching groups, nested fields, multiple groups, and missing/duplicate-key validation. |
| `YXZ:AC-002` | - | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Existing Maven test and build commands pass, including grouped behavior and legacy API regression. |
| `YXZ:AC-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Existing route contract remains covered and no new controller/CLI surface is introduced; implementation inspection confirms only existing service/library paths changed. |
| `YXZ:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Terms in one evaluation group read values from one `metadata.primaryKey` group and never combine rows. |
| `YXZ:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/FieldReference.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Object field metadata, namespace arrays, and nested `balances.total` are parsed and evaluated; legacy string fields still work. |
| `YXZ:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Valid input returns one existing `EvaluationResponse` for each group, preserving match and non-match outcomes. |
| `YXZ:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Missing or duplicate `metadata.primaryKey` produces the existing explicit validation error and no successful group result. |
| `YXZ:REQ-005` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java` | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | new | Equality, greater-than, nested lookup, and exact boundary behavior retain existing semantics. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `YXZ:REQ-001` | property | Valid namespace arrays with at least two distinct `metadata.primaryKey` values and terms sharing one group identifier | `RuleEvaluator.evaluateGrouped` | Every term result for a returned group is computed from the same normalized key; swapping another group's row cannot change it. |
| P2 | `YXZ:REQ-003` | property | Any finite set of valid keyed rows | `RuleEvaluator.evaluateGrouped` | Number of returned `EvaluationResponse` values equals number of distinct evaluated group keys. |
| P3 | `YXZ:REQ-004` | property | Rows with absent, null, or duplicate `metadata.primaryKey` | `RuleEvaluator.evaluateGrouped` | Invalid grouping metadata is rejected and never produces a successful group result. |
| P4 | `YXZ:REQ-005` | property | Numeric values around the strict greater-than threshold and valid nested object paths | `RuleEvaluator.evaluateGrouped` | A value equal to `10000` does not satisfy `gt 10000`, while a value greater than `10000` can satisfy it when other terms match. |
| P5 | `YXZ:AC-001` | example: the approved fixture matrix enumerates each required grammar case | - | - | The functional test file contains observable assertions for every listed matching, non-matching, nested, multi-group, and invalid-key case. |
| P6 | `YXZ:AC-002` | example: Maven commands are whole-suite execution checks rather than a pure input function | - | - | The existing Maven test and build commands complete successfully with the grouped-evaluation tests included. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateGrouped"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `YXZ:AC-001` | grouped-functional | test | `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` | primary | module-observed |
| `YXZ:AC-002` | maven-suite | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `YXZ:AC-003` | existing-interface | inspection | `src/main/java/com/ruleengine/service/RuleService.java` | primary | source-bound |

## Supporting files

- `pom.xml` — existing Maven/Surefire configuration used by the required test
  and build commands; no dependency change is planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Response/model compatibility:** adding fields or changing constructors can
  break existing callers. Keep the existing `evaluate` signature and response
  fields intact, use a separate grouped method returning the existing model,
  and let the API regression test detect accidental shape changes. Roll back
  the grouped method and structured-field additions if the legacy suite fails.
- **Input-shape ambiguity:** field metadata and row keys are new input forms.
  Centralize normalization and reject malformed values explicitly rather than
  silently falling back to another row. Roll back only the new parsing path if
  legacy string rules fail.
- **Cross-group contamination:** shared mutable maps or reused traces could
  leak values between groups. Construct a row-scoped view per group and assert
  mixed matching/non-matching fixtures. Roll back the grouping helper if the
  isolation property fails.
- **Numeric boundary regression:** comparator behavior is complex in the
  existing code. Preserve `ValueComparator` semantics and test exactly
  `10000` versus a value above it before considering the plan complete.

## Prior lessons addressed

- **K-54ac100b4307:** Addressed by the `YXZ:REQ-005` row and P4 property, which
  require exact numeric predicate outcomes rather than only a happy path.
- **K-1a198fdd56d5:** Addressed by the exact `10000` boundary, above-threshold,
  and inactive/non-matching fixtures in
  `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java`.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=daaacd363fec6362706ebfa41b114ac956d194131c35a0eda1c4a5fe4319a927 status=captured projection=approved-summary representation-sha256=sha256:e2d3cea9e547951a1fa1ceff8ee2e0b11a71cf445fbef8467af1d017d24e40e0 brief-sha256=e2d3cea9e547951a1fa1ceff8ee2e0b11a71cf445fbef8467af1d017d24e40e0 expansion=sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `yxz`
- Producer: `specification` generation 1
- Consumer: `planning`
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

> Exact source expansion: `sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe`. Use `singularity-flow show sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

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

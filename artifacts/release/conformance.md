<!-- singularity-flow:record-document sha256:fc39d202c41d2d41526af168fdeef66b6e1ca6238e4c2e899c463b14dfb4a820 -->
# Release conformance — yxz

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `YXZ:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` (run `TA-64a753919a0b6006a25f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | matched |
| `YXZ:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` (run `TA-64a753919a0b6006a25f`: passed); source `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/FieldReference.java` | matched |
| `YXZ:REQ-003` | planned test `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` (run `TA-64a753919a0b6006a25f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `YXZ:REQ-004` | planned test `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` (run `TA-64a753919a0b6006a25f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | matched |
| `YXZ:REQ-005` | planned test `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` (run `TA-64a753919a0b6006a25f`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java` | matched |
| `YXZ:AC-001` | com.ruleengine.RuleEvaluatorEvaluationGroupTest#evaluatesMatchingAndNonMatchingGroupsIndependently, run `TA-64a753919a0b6006a25f`: passed; com.ruleengine.RuleEvaluatorEvaluationGroupTest#supportsNestedFieldsAndLegacyFieldStrings, run `TA-64a753919a0b6006a25f`: passed; com.ruleengine.RuleEvaluatorEvaluationGroupTest#rejectsMissingAndDuplicatePrimaryKeys, run `TA-64a753919a0b6006a25f`: passed; com.ruleengine.RuleEvaluatorEvaluationGroupTest#preservesExactGreaterThanBoundary, run `TA-64a753919a0b6006a25f`: passed; source no source path | matched |
| `YXZ:AC-002` | no tagged test; source no source path | missing (no evidence is recorded) |
| `YXZ:AC-003` | no tagged test; source no source path | missing (awaiting human sign-off for existing-interface) |

## Constitution conformance

No constitution article requires evidence in this Story.

## Exceptions

None recorded.

## Deviations

None accepted at convergence.

## Self-approval disclosures

None: no step was approved by the identity that produced it.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=b5d56de4da26005b7bc1efd03adb7993cece6a01c6712a2b2735068e94447927 status=captured projection=approved-summary representation-sha256=sha256:46e5a2ffa9a2756d66d6f8e779298058d6eb97b2449666e33b29d5ae39db70bc brief-sha256=e90bcd822f8b296b17819b6410d4e48ebe72aae8c2aa90decc3784eeb76f1eb0 expansion=sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `yxz`
- Producer: `specification` generation 1
- Consumer: `release`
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

> Exact source expansion: `sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe`. Use `singularity-flow show sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=93267aa7bd735490907205f5f7ccb150942043a047e304d28ad64e502efa30e2 status=captured projection=approved-summary representation-sha256=sha256:03ce1c42e76fce988887eba458d1540f2f45f69f0d66b86003e2b75c8d45c054 brief-sha256=1f2dd945a7a2f504cf93149ee4924ab2b4977254befd6217773f0bbbe33ffe2f expansion=sfref:v1:story:yxz:2d2b94de7e1e8582d6f8f182a959a7ede4e75318e1d2d86c34a8e3beb92415ff -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `yxz`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `93267aa7bd735490907205f5f7ccb150942043a047e304d28ad64e502efa30e2`

## Summary from “Agent brief”

Add grouped evaluation behind the existing Java rule-engine service/evaluator
without adding an endpoint or CLI. Preserve the current single-group
`EvaluationResponse` behavior, parse the approved field metadata while retaining
legacy field strings, group namespace-array rows by `metadata.primaryKey`, and
return the existing `EvaluationResponse` model once per group from the
library/service path. Reject missing or duplicate keys with the existing
validation-error mechanism. Prove the change with grammar-oriented functional
tests and the existing Maven test/build commands.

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

> Exact source expansion: `sfref:v1:story:yxz:2d2b94de7e1e8582d6f8f182a959a7ede4e75318e1d2d86c34a8e3beb92415ff`. Use `singularity-flow show sfref:v1:story:yxz:2d2b94de7e1e8582d6f8f182a959a7ede4e75318e1d2d86c34a8e3beb92415ff --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=5e5d9b18932c80ee8567186185ef903cf28bd15983610fd855dca422020875d4 status=captured projection=full representation-sha256=sha256:79b603000389a841aceecdd324c6f67c5d63c6207eee2fd1873d26990496968a expansion=sfref:v1:story:yxz:4052df714d9a2f505d2039fad63a6ac3d17d5f0010e100913f9e30253e3ec70c -->

# yxz — Implementation Summary

## Agent brief

Grouped evaluation is implemented through the existing evaluator/service
boundary without adding an endpoint or CLI. Structured field metadata and
namespace rows keyed by `metadata.primaryKey` are normalized, evaluated
independently, and returned as the existing `EvaluationResponse` values while
legacy string-field evaluation remains compatible.

## Changed components and decisions

- `src/main/java/com/ruleengine/model/ConditionNode.java` now accepts both
  legacy string fields and structured field metadata.
- `src/main/java/com/ruleengine/model/FieldReference.java` normalizes
  `name`, `namespace`, `datasource`, and `evaluation_group`.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java` adds
  `evaluateGrouped`, validates namespace arrays and `metadata.primaryKey`,
  scopes each evaluation to one row, and preserves existing operator semantics.
- `src/main/java/com/ruleengine/service/RuleService.java` exposes grouped
  evaluation through the existing service boundary; no controller route was
  added.
- `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java` adds
  grammar-oriented functional tests and seeded property checks.

The implementation follows the approved decisions to preserve the existing
single-group response contract and use `metadata.primaryKey` as the row-group
identity. No dependencies, endpoints, adapters, or CLI surfaces were added.

## Tests and operational notes

- `mvn test` — passed, 13 tests, 0 failures, 0 errors.
- `mvn package` — passed, including the same 13 tests and Spring Boot JAR
  packaging.
- The grouped service method expects namespace arrays whose row objects contain
  a non-blank `metadata.primaryKey`. Missing, non-object, non-string-keyed, or
  duplicate-key rows fail through `RuleValidationException`.
- The test class includes four deterministic seeded loops with 200 inputs each,
  including group isolation, result cardinality, invalid-key rejection, and
  the strict `10000` greater-than boundary.

## Learnings to carry forward

- When extending `ConditionNode`, preserve the legacy string-field binding and
  normalize structured metadata at one boundary, because existing API callers
  depend on the string form. Check: the legacy API regression test and the
  structured-field functional test both pass.
- When adding grouped evaluation, validate row identity before evaluating
  conditions, because missing or duplicate keys must not become ordinary
  non-matches. Check: the invalid-key tests and seeded rejection property pass.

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

> Exact source expansion: `sfref:v1:story:yxz:4052df714d9a2f505d2039fad63a6ac3d17d5f0010e100913f9e30253e3ec70c`. Use `singularity-flow show sfref:v1:story:yxz:4052df714d9a2f505d2039fad63a6ac3d17d5f0010e100913f9e30253e3ec70c --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- `YXZ:AC-002`: missing; no issue raised yet; implementation owns it.
- `YXZ:AC-003`: missing; no issue raised yet; implementation owns it.
<!-- singularity-flow:verdict-summary:end -->

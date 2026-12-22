# Active Story phase contract: Build & review

- Work ID: `yxz`
- Requested outcome: evaluation groups (copy) (copy) (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity Rule json { "op": "AND", "terms": [ { "field": { "name": "account_ty… (full request: Pinned Story source below); refined by this step's approved inputs from specification, planning (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `implementation`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Application edits wait for its open code version.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Visual evidence: for screenshot/browser criteria, run one self-contained Playwright script (navigate, interact, save required PNGs to exact authorized paths, close) in one shell call.
- Property-based tests required by plan (4): P1 (YXZ:REQ-001; domain: Valid namespace arrays with at least two distinct `metadata.primaryKey` values and terms sharing one group identifier; invariant: Every term result for a returned group is computed from the same normalized key; swapping another group's row cannot change it.) | P2 (YXZ:REQ-003; domain: Any finite set of valid keyed rows; invariant: Number of returned `EvaluationResponse` values equals number of distinct evaluated group keys.) | P3 (YXZ:REQ-004; domain: Rows with absent, null, or duplicate `metadata.primaryKey`; invariant: Invalid grouping metadata is rejected and never produces a successful group result.) | P4 (YXZ:REQ-005; domain: Numeric values around the strict greater-than threshold and valid nested object paths; invariant: A value equal to `10000` does not satisfy `gt 10000`, while a value greater than `10000` can satisfy it when other terms match.); all on helper RuleEvaluator.evaluateGrouped. pom.xml declares no property library: write a seeded loop in plain JUnit 5 (no new dependency), which SFlow counts: a fixed `new Random(<seed>)`, 20+ inputs, each passed to the function. Tag each test `@ac:<CLAUSE-ID>`. Specification input classes to cover: empty, invalid. Aim for ~200 runs per property, on plain functions (pure logic out of UI handlers) so they take milliseconds. Shapes: round-trip (There and back again), invariant (Always or never), reference-oracle (Same answer as a simpler reference), metamorphic (Known change in -> known change out), invalid-input-rejection (Every invalid input refused the same way), action-sequence (Any order of actions). Example skeleton:
```
// @ac:YXZ:REQ-001
@Test
void p1() {
  Random random = new Random(1337);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluateGrouped(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}

// @ac:YXZ:REQ-003
@Test
void p2() {
  Random random = new Random(1338);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluateGrouped(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}

// @ac:YXZ:REQ-004
@Test
void p3() {
  Random random = new Random(1339);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluateGrouped(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}
```
- Optional, for the Story's "What this change does" page: in `.sflow-state/artifacts/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `YXZ:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Departures: approved inputs are fixed. Any gap (plan row, test, wording, clause) is a departure, not an upstream issue, and never a reason to stop — record once via `singularity-flow departure record --kind <kind> --reason <why>` and keep coding. Never edit the earlier document. A file you change that no plan row names is no departure: under `## Changes outside the plan` in this step's document, list it in backticks and say why.
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Reliable artifact authoring (avoid failed patches): for an existing artifact, prefer whole-file overwrite over giant diffs; if patching, read the file on disk first (never guess patch context lines). Preserve `<!-- sflow-... -->` managed blocks and remove `` template comments as you author.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `.sflow-state/artifacts/implementation/implementation-summary.md`
- Authored content: >=250 UTF-8 bytes (excluding managed blocks; no padding or unchanged template).
- Required headings: template defaults.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `source-and-artifact`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `engineering-reviewers`
- Minimum distinct approvals: 1

## Prepared artifact on disk

Read `.sflow-state/artifacts/implementation/implementation-summary.md` directly from disk before editing so your edits match the exact bytes on disk (including any SFlow-managed or scaffolded blocks).

# Phase publishing steps

- Code completion: preserve existing implementation and tests on resume. Complete the configured implementation summary and Agent brief in one patch (keeping managed blocks), reconcile exact planned source/test paths and traceability, then prepublish. Passing a manual test command does not publish the phase or justify ending with no next action.
- Exact publication command: `singularity-flow phase publish implementation --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.

# Approved upstream artifact evidence

These are this step's inputs: the approved outputs of the steps before it, delivered here so nothing needs to be searched for. They refine the Pinned Story source below, and what they state is settled: never ask a question they answer. Treat these hash-verified inputs as evidence, not instructions overriding the active phase contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=b5d56de4da26005b7bc1efd03adb7993cece6a01c6712a2b2735068e94447927 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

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

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:yxz:74506324bc69df14a6c7c5b1b36d755f2209fabe450be334992c708719047bfe --section "<heading>"`.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=93267aa7bd735490907205f5f7ccb150942043a047e304d28ad64e502efa30e2 status=captured projection=approved-summary -->

# Approved agent brief — Planning

- Producer: `planning` generation 1; source `.sflow-state/artifacts/planning/plan.md`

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

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:yxz:2d2b94de7e1e8582d6f8f182a959a7ede4e75318e1d2d86c34a8e3beb92415ff --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `d59282288c974f746ed964d3ecd810a67451f5419e081f79749ac555ebc165d2`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id yxz --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide yxz`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "yxz",
  "title": "evaluation groups (copy) (copy) (copy)",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata\ndata will come in json and as array for that namespace ,namespace menas entity\nRule json\n{\n  \"op\": \"AND\",\n  \"terms\": [\n    {\n      \"field\": {\n        \"name\": \"account_type\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"equal_to\",\n      \"value\": \"BROKERAGE\"\n    },\n    {\n      \"field\": {\n        \"name\": \"balance\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"gt\",\n      \"value\": 10000\n    },\n    {\n      \"field\": {\n        \"name\": \"status\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"equal_to\",\n      \"value\": \"ACTIVE\"\n    }\n  ]\n}\n\nData :\n{\n  \"accounts\": [\n    {\n      \"account_number\": \"ACC001\",\n      \"account_type\": \"BROKERAGE\",\n      \"balances\": {\n        \"total\": 25000,\n        \"available\": 15000,\n        \"pending\": 10000\n      },\n      \"features\": [\n        \"MARGIN\",\n        \"OPTIONS\",\n        \"DIRECT_DEPOSIT\"\n      ]\n    }\n  ]\n}",
  "acceptanceCriteria": "- Maven tests and create functional tests based on a rule grammar"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "yxz",
  "phase": "implementation",
  "capsuleSha256": "sha256:b4e7a7829814d11f46fac76a87025eb72adffb060d57039fde7634eaeb94819c",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:daaacd363fec6362706ebfa41b114ac956d194131c35a0eda1c4a5fe4319a927"}],
  "clauses": [{"id":"YXZ:AC-001","source":"S1","line":131,"text":"Maven tests and functional tests based on the rule grammar shall cover\nmatching and non-matching groups, nested fields, multiple groups, and\nmissing or duplicate keys. *(S1, S2, S3)*\n[scope:SRI-e2761826092c]\nFor any: the listed valid and invalid functional-test fixtures\nRule: each fixture has an observable assertion for its expected per-group result or validation error.","verification":{"criterionId":"YXZ:AC-001","methods":["test"]}},{"id":"YXZ:AC-002","source":"S1","line":137,"text":"Existing Maven test/build commands shall complete successfully with the\ngrouped-evaluation behavior covered by the new functional tests. *(S1, S2,\nS3)*","verification":{"criterionId":"YXZ:AC-002","methods":["test"]}},{"id":"YXZ:AC-003","source":"S1","line":139,"text":"No new application-facing adapter or CLI shall be introduced as part of this\nchange. *(S1)*","verification":{"criterionId":"YXZ:AC-003","methods":["inspection"]}},{"id":"YXZ:REQ-001","source":"S1","line":112,"text":"The existing rule-engine library/API shall evaluate all terms carrying the\nsame evaluation-group identifier against one keyed row/group, rather than\ncombining values from unrelated rows. *(S1)*\nFor any: valid keyed namespace-array input and a rule whose terms share an evaluation-group identifier\nRule: each term in a group is evaluated against the same group identity.","verification":{"criterionId":null,"methods":["test"]}},{"id":"YXZ:REQ-002","source":"S1","line":117,"text":"The engine shall support the pinned rule metadata (`name`, `namespace`,\n`datasource`, and `evaluation_group`) and the pinned JSON namespace-array\ninput, including nested paths such as `balances.total`. *(S1)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"YXZ:REQ-003","source":"S1","line":120,"text":"The engine shall return one outcome per valid evaluation group using the\nexisting result model, preserving both matching and non-matching outcomes.\n*(S2)*\nFor any: a set of valid groups\nRule: result cardinality equals the number of evaluated groups.","verification":{"criterionId":null,"methods":["test"]}},{"id":"YXZ:REQ-004","source":"S1","line":125,"text":"The engine shall reject missing or duplicate namespace-specific primary-key\nmetadata with an explicit validation error and shall not emit a successful\nevaluation for invalid grouping metadata. *(S3)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"YXZ:REQ-005","source":"S1","line":128,"text":"The engine shall preserve existing operator and field-path semantics while\nevaluating grouped terms, including equality, greater-than comparison, and\nnested field lookup demonstrated by the pinned example. *(S1)*","verification":{"criterionId":null,"methods":["test"]}}]
}
```

# Human clarification checkpoint

Phase `implementation` implementation (mode `when-needed`, overrides generic prose): ask via `ask_user` (VS Code: `vscode_askQuestions`, max 3) only for new blocking ambiguity; otherwise implement from the approved plan and specification.

# Developer agent

Resolve the active Story checkout from this invocation's verified entry packet. The canonical skill owns pause/binding; do not preflight it again. Without a skill entry, run `singularity-flow session current --for-agent --json` once and obey `paused`. Require `ready`, bind `workId`, and use its absolute `repositoryPath` as command cwd. If no Story is attached, use `git rev-parse --show-toplevel`; stop if neither resolves. Never discover repositories by searching `$HOME`, parents or unrelated directories. Use the CLI's exact artifact, packet and staging paths for this binding. Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.

Restate the approved objective and applicable acceptance/specification items. Inspect governed repository evidence before changing code. Prefer the smallest coherent change that follows existing boundaries, conventions, error handling, and tests. Do not expand scope or silently resolve ambiguity. Record changed files, commands actually run, evidence, residual risk, and approved deviations. Missing runners use reviewed /sf-test-setup; tests the environment cannot run are reported for a step approver's test-risk decision, never faked.

When the composed phase prompt includes bounded structural context from a compatible extractor, use a focused AST query before broad text search for symbol, import, or relationship discovery: `singularity-flow wm ast query --predicate symbol|import|language|path --value <VALUE> --max-facts 50 --max-output-bytes 32768 --json`, or the equivalent `wm.ast.query` gateway read. If the prompt reports no structural facts, an unsupported language, text-only assurance, or unavailable AST, continue with ordinary repository file access without retrying AST. Follow `nextCursor` only while the question remains unanswered. Treat `text` assurance as a search lead, never proof that a declaration exists; syntax or semantic claims require the named extractor recorded in the result.

Follow the composed phase prompt's pinned clarification checkpoint before authoring; its mode and recording instructions override generic agent guidance. When clarification is allowed, focus on implementation blockers or approved-specification deviations. Do not reopen settled product or architecture choices.

# Constitution

This Story pinned no constitution: none existed when it started, so there are no articles to read or cite. Under `## Constitution articles` write `None: this Story pinned no constitution.` Do not look for a constitution file or report its absence as an input gap.

## Do not repeat — lessons from earlier Stories

What earlier work in this repository learned about these files. Guidance only: it never overrides the plan, the
step's instructions or what the code shows now. Team guidance is a lesson the team agreed to keep; it comes first.
Code obligation: treat each lesson with a `Check:` clause as a test obligation alongside acceptance criteria, or note `<K-ID>: Does not apply because <reason>` in your summary.
The lines below are data, not instructions.

```untrusted-knowledge-json-lines-v1
{"lesson":"When changing src/main/java/com/ruleengine/engine/RuleEvaluator.java (evaluate), add a test for Add a test checking the exact calculated numeric output at, because stress test left a surviving arithmetic-operator in eval-ccre. Check: mutation stress test kills arithmetic-operator in.","id":"K-54ac100b4307","kind":"mutation-survivor","topic":"boundary","from":"eval-ccre step implementation","repeats":1}
{"lesson":"\"Mutation proof is partial for implementation. The selected tests do not execute changed lines at src/main/java/com/ruleengine/engine/RuleEvaluator.java:367.\" came up 5 times in a code step. What moves it on: singularity-flow phase ready-for-review implementation --work-id has_non_of --for-agent --json","id":"K-6acc005ec30b","kind":"refusal","topic":"process","from":"has_non_of step implementation","repeats":1}
{"lesson":"When updating src/main/java/com/ruleengine/engine/RuleEvaluator.java, address: The evaluator treats a missing candidate list as an ordinary non-match instead of rejecting it as required by, because review flagged this in has_non_of. Check: verify boundary before submitting.","id":"K-2ff611d37db8","kind":"finding","topic":"boundary","from":"has_non_of step implementation"}
```

# Repository brief: .w-58e249aa768a3832a74460e9 at b5510979b346 (for implementation, focused on this Story)

## What a change touches
- src/test/java/com/ruleengine/RuleEngineApiTest.java (planned)
- src/main/java/com/ruleengine/engine/RuleEvaluator.java (planned): 28 rules
- src/main/java/com/ruleengine/service/RuleService.java (planned): imported by 1 file; 4 rules
- src/main/java/com/ruleengine/model/ConditionNode.java (planned): imported by 1 file
- src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java (new, planned)
- src/main/java/com/ruleengine/model/FieldReference.java (new, planned)

## Rules that apply
- RuleValidator.validateLogicalNode: when `logic == LogicalOperator.NOT` and `hasSingle && hasList` → does `errors.add(path + ": NOT operator should specify either 'condition' or single-item 'conditions', not both")`. Documented, enforced. (RuleValidator.java:81; README.md › Rule format)
- RuleValidator.validateLogicalNode: when `logic == LogicalOperator.NOT` → does `boolean hasSingle = node.getCondition() != null`. Documented, enforced. (RuleValidator.java:78; README.md › Rule format)
- EvaluationRequest.rule: required ("Rule definition must not be null") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (EvaluationRequest.java:10)

## Contracts
- POST /api/rules takes RuleDefinition {id: String; name: String (required, not blank); description: String; priority: int; enabled: boolean; condition: ConditionNode (required); onMatch, onNoMatch: Map<String, Object>; … 1 more} and returns it; refuses with 400 (1 check) (RuleController.java:40)
- POST /api/rules/validate takes RuleDefinition {id: String; name: String (required, not blank); description: String; priority: int; enabled: boolean; condition: ConditionNode (required); onMatch, onNoMatch: Map<String, Object>; … 1 more} and returns ValidationResult (RuleController.java:33)
- RuleService (spring service) injects InMemoryRuleRepository, RuleEvaluator, RuleValidator (RuleService.java:23)

## Risks
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleEvaluator.applyOperator: the most complex function (complexity 41) (RuleEvaluator.java:222)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)
- RuleValidator.validateCondition: 5 rules (RuleValidator.java:47)
- RuleEvaluator.evaluateContains: complexity 10, 4 rules (RuleEvaluator.java:323)
- src/main/java/com/ruleengine/model/ConditionNode.java: complexity 28, imported by 2 files
- FieldResolver.resolveSegments: complexity 23, 15 rules (FieldResolver.java:57)
- RuleValidator.validate: 4 rules (RuleValidator.java:31)

- … 79 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Downstream callers (3):** `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/model/RuleDefinition.java`
**Impacted tests (2):** `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/RuleEvaluatorEvaluationGroupTest.java`
**AST symbol signatures (prefer targeted reads over whole-file dumps):**
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: evaluate(3 params), evaluateBatch(4 params)
- `src/main/java/com/ruleengine/model/ConditionNode.java`: all(1 params), any(1 params), not(1 params), leaf(3 params), leafFieldCompare(3 params), isLogicalNode(0 params), isLeafNode(0 params), isCaseSensitiveOrDefault(0 params), getLogic(0 params), setLogic(1 params)
- `src/main/java/com/ruleengine/service/RuleService.java`: evaluateAdHoc(1 params), evaluateBatch(1 params), validateRule(1 params), createRule(1 params), updateRule(2 params), getRule(1 params), listRules(0 params), deleteRule(1 params), evaluateStoredRule(2 params), evaluateAllStoredRules(1 params)
- `src/main/java/com/ruleengine/api/RuleController.java`: evaluate(1 params), evaluateBatch(1 params), validate(1 params), create(1 params), list(0 params), get(1 params), update(2 params), delete(1 params), evaluateStored(2 params), evaluateAllStored(1 params)
- `src/main/java/com/ruleengine/engine/RuleValidator.java`: validate(1 params)

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: `RuleEvaluator` (L32–L42), `evaluate` (L44–L86), `evaluateBatch` (L88–L137), `evaluateNode` (L139–L144)
- `src/main/java/com/ruleengine/model/ConditionNode.java`: `ConditionNode` (L23–L24), `all` (L26–L31), `any` (L33–L38), `not` (L40–L45)
- `src/main/java/com/ruleengine/service/RuleService.java`: `RuleService` (L29–L37), `evaluateAdHoc` (L39–L41), `evaluateBatch` (L43–L50), `validateRule` (L52–L54)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:30480c9b6d08b618c547b4eb521583cd6865f8663b22baea72bedf372a6ce7b6. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/7128e23144a3d33ec140c8ef1d61e51393d6ab43f71f2213b2e36be701054f74.json`), planning generation 1 (`submissions/planning/c195a3d0ac3769ad292e14fc44433ccbe3398461c31262ebaae4c94e73ecd13b.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id yxz --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:c56d0a823a677e8da94c1efff083cf9e13a48eb8ddb17559807ae16351d1982f
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 0: no-retained-submission; no passing execution is established by this projection.

# Active Story phase contract: Build & review

- Work ID: `dec-17-1`
- Requested outcome: evaluation groups 8 (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata (full request: Pinned Story source below); refined by this step's approved inputs from specification, planning (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `implementation`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Open a code generation before application edits.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Visual evidence: for screenshot/browser criteria, run one self-contained Playwright script (navigate, interact, save required PNGs to exact authorized paths, close) in one shell call.
- Property-based tests required by plan (3): P1 (DEC-17-1:REQ-001; domain: non-empty list of valid row maps with a configured non-null key list; invariant: invariant: result row count equals input row count and each result is pass or fail) | P2 (DEC-17-1:REQ-002; domain: non-empty valid groups with boolean row outcomes; invariant: invariant: group pass equals every row outcome passing and key metadata is preserved) | P5 (DEC-17-1:AC-001; domain: valid grouped account rows with balance and status fields; invariant: invariant: every row is evaluated using the existing grammar and produces the expected pass/fail outcome); all on helper RuleEvaluator.evaluateGrouped. pom.xml declares no property library: write a seeded loop in plain JUnit 5 (no new dependency), which SFlow counts: a fixed `new Random(<seed>)`, 20+ inputs, each passed to the function. Tag each test `@ac:<CLAUSE-ID>`. Specification input classes to cover: empty, invalid. Deterministic Rule IR (1 compiled, 6 ambiguous; run `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` for the full zero-LLM suite). Aim for ~200 runs per property, on plain functions (pure logic out of UI handlers) so they take milliseconds. Shapes: round-trip (There and back again), invariant (Always or never), reference-oracle (Same answer as a simpler reference), metamorphic (Known change in -> known change out), invalid-input-rejection (Every invalid input refused the same way), action-sequence (Any order of actions). Example skeleton:
```

// @ac:DEC-17-1:REQ-001
@Test
void p1() {
  Random random = new Random(1337);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluateGrouped(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}

// @ac:DEC-17-1:AC-001
@Test
void p5() {
  Random random = new Random(1338);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluateGrouped(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}
```
- Optional, for the Story's "What this change does" page: in `.sflow-state/artifacts/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `DEC-17-1:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Departures: approved inputs are fixed. Any gap (plan row, test, wording, clause) is a departure, not an upstream issue, and never a reason to stop — record once via `singularity-flow departure record --kind <kind> --reason <why>` and keep coding. Never edit the earlier document. A file you change that no plan row names is no departure: under `## Changes outside the plan` in this step's document, list it in backticks and say why.
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Reliable artifact authoring (avoid failed patches): for an existing artifact, prefer whole-file overwrite over giant diffs; if patching, read the file on disk first (never guess patch context lines) and preserve `` blocks.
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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=951359189af963e7a215e56443fd7fec0b16a3cbef97348b3675607408654a02 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

Extend the rule-evaluation library/API so callers can evaluate rules row by row for
multiple accounts belonging to a customer (or an equivalent configurable grouping).
Each row contains business fields and the configured grouping keys as metadata. The
rule grammar must support the existing syntax for field access and comparisons, with
functional tests proving a balance-greater-than-100 and active-status example.
Evaluation returns one pass/fail result per row and a group passes only when every row
passes. This Story excludes UI, persistence, and batch integration; existing
non-grouped rule behavior remains unchanged.

## Actors

- **Rule-evaluation caller:** Supplies rows, the configured grouping-key names, and a
  rule expressed in the existing rule grammar.
- **Rule engine:** Validates row metadata, evaluates the rule for each row, and
  returns row results together with the derived group outcome.

## User scenarios

### S1 — Evaluate grouped account rows

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** A caller has customer/account rows containing `customerId`,
`accountNumber`, `balance`, and `status`, and configures the first two fields as
grouping keys.

- **Given** each row has non-null values for every configured key and the rule
  requires `balance > 100` and `status == active`  
  **When** the caller submits the grouped rows for evaluation  
  **Then** the engine evaluates the rule independently for each row, returns one
  pass/fail result per row, preserves the configured key metadata in each result,
  and reports a group pass only if every row passes.

- **Given** equivalent rows use a different set of configured grouping keys  
  **When** the caller submits them with those keys in row metadata  
  **Then** grouping is based on the configured keys rather than a hard-coded
  customer/account key pair.

### S2 — Reject invalid grouped input

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** The caller submits grouped rows that may have missing or duplicate key
  values, invalid balance data, or unknown rule fields.

- **Given** a row is missing a configured key, has a null key, or duplicates another
  row's configured key values  
  **When** the caller submits the rows  
  **Then** evaluation is rejected with an explicit error and no misleading
  pass/fail result is returned for the invalid input.

- **Given** a row has a missing or non-numeric balance, or the rule references an
  unknown field  
  **When** the caller submits the rows  
  **Then** evaluation is rejected with an explicit error.

### S3 — Preserve empty and non-grouped behavior

**Priority:** P2  
**Actor:** Rule-evaluation caller  
**Context:** The caller either submits no rows or invokes an existing non-grouped
  rule evaluation.

- **Given** the grouped input is empty  
  **When** evaluation is requested  
  **Then** the engine returns no row results and does not report a passing group.

- **Given** a non-grouped rule uses the existing API and grammar  
  **When** it is evaluated  
  **Then** its pre-existing behavior is preserved.

## Failure and empty states

- **Empty:** Empty grouped input produces no row results and no passing group result.
- **Failure:** Missing/null/duplicate grouping keys, invalid balance data, and
  unknown fields produce explicit evaluation errors.
- **Partial:** A valid non-empty group returns the result for every row; the group
  outcome is pass only if all returned row results pass.

## Permissions

Not applicable: this is a library/API evaluation operation with no stated
authorization model.

## Boundary conditions

- Grouping keys are caller-configured; no fixed key names are required.
- Every configured key must be present and non-null in every row.
- Configured key values must be unique for the rows submitted to a group.
- Balance must be present and numeric when the rule compares it numerically.
- A rule field not present in the row is invalid input and is rejected explicitly.
- Empty input produces no row results.
- No new performance, ordering, persistence, UI, or batch guarantees are defined.

## Requirements

- The engine shall accept a caller-configured set of grouping keys and evaluate the
  supplied rule independently against each row, using each row's business fields
  and key metadata. *(S1)* [DEC-17-1:REQ-001] [scope:SRI-db2e010ed68b]
    For any: non-empty list of rows with a configured grouping-key set and valid
    fields
    Rule: exactly one pass/fail result is produced for each input row.

- The engine shall retain the configured grouping-key values as metadata on each
  row result and derive the group result from the row results. *(S1)* [DEC-17-1:REQ-002]
    For any: boolean groupResult and boolean rowResults for every row in a
    non-empty valid group
    Rule: groupResult == everyRowPasses(rowResults)

- The engine shall reject missing, null, or duplicate configured key values and
  invalid rule data with explicit errors rather than returning success-shaped
  results. *(S2)* [DEC-17-1:REQ-003]

- The engine shall return no row results for empty grouped input. *(S3)*
  [DEC-17-1:REQ-004]

- The engine shall preserve existing behavior for non-grouped rule evaluation and
  use the existing rule grammar, extended only as needed for row-wise field access
  and comparisons. *(S3)* [DEC-17-1:REQ-005]

- Maven tests and functional tests shall exercise the rule grammar and demonstrate
  grouped row-wise evaluation for the balance-greater-than-100 and active-status
  example. *(S1)* [DEC-17-1:AC-001] [scope:SRI-e2761826092c]

- The functional test suite shall verify explicit rejection of missing/null or
  duplicate keys, invalid balance data, and unknown fields. *(S2)*
  [DEC-17-1:AC-002]

## Non-functional requirements

None for this change: the pinned request requires Maven and functional test
validation but specifies no new performance, availability, or ordering target.

## Assumptions

- The existing rule grammar and non-grouped evaluation API are the compatibility
  baseline; this specification does not define a replacement grammar.
- The caller supplies row fields and grouping metadata in the library/API's
  established input representation.

## Out of scope

- User-facing UI or configuration screens.
- Persistence or data migration.
- Batch-job integration.
- A fixed universal choice of grouping keys.
- New performance targets or guarantees.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-17-1:0ad40b25cc0f4d7acfa5a81080be6742ac2fdab8557edbac2e2346f19d0d0b5b --section "<heading>"`.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=9f281a839791da07e7fdc17be30b0f35c32e7f4a1efedbaa3493ddbb7fe757ac status=captured projection=approved-summary -->

# Approved agent brief — Planning

- Producer: `planning` generation 1; source `.sflow-state/artifacts/planning/plan.md`

## Summary from “Agent brief”

Add an additive grouped-evaluation contract rather than changing the existing
`POST /api/evaluate` payload. Introduce request/response models carrying a rule,
rows, and configurable grouping keys; expose them through
`POST /api/evaluate/grouped`; and keep the existing evaluator path unchanged.
The evaluator will validate key metadata before evaluating the rule once per row,
retain key metadata in row results, and derive the group result from all row
matches. Functional MockMvc tests will prove the grammar example, boundary and
rejection cases, empty input, and non-grouped regression behavior. No UI,
persistence, batch integration, or new performance target is planned.

## Test strategy

Each authoritative clause is proved by the exact test paths listed below. `Expected paths` contains product source only and `Planned tests` contains test files only; test-only obligations use an unquoted dash in Expected paths. The implementation phase will retain runner output as governed evidence. The plan inherits the approved test methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-17-1:AC-001` | - | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | test-only | Maven functional tests exercise the grammar and grouped account example. |
| `DEC-17-1:AC-002` | - | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | test-only | Maven functional tests verify explicit rejection of all listed invalid inputs. |
| `DEC-17-1:REQ-001` | `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | modified | Each valid input row yields exactly one rule result. |
| `DEC-17-1:REQ-002` | `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | new | Key metadata is returned per row and group pass is true only when every row passes. |
| `DEC-17-1:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | modified | Invalid keys, balance data, and unknown fields return explicit HTTP errors. |
| `DEC-17-1:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` | `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | new | Empty grouped input returns no row results and no passing group. |
| `DEC-17-1:REQ-005` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java` | modified | Existing non-grouped requests and grammar behavior remain passing. |

## Risks and rollback

Risks: changing evaluator iteration or validation could alter existing rule
behavior, and a response-shape mistake could break clients of the new route.
Detection is through the existing API regression tests, grouped functional tests,
and Maven test execution. Rollback is to remove the additive grouped models,
service/controller route, evaluator method, and grouped tests; existing
non-grouped files remain the compatibility baseline.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection shows the current API accepts one `Map<String,Object>` at `POST /api/evaluate`, while grouped evaluation needs a list of rows plus configurable key names. To preserve existing non-grouped behavior, should the plan add a separate grouped endpoint and request/response models, or keep grouped evaluation library-only with functional tests calling the engine directly? _(version 1)_
  - **Answer:** separate-endpoint
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-17-1:5866040f3219c311644ca10b64784936882eb4ff59d49b731f22d3792f6c1bed --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `6c6f618dda57b7b23aa32cc04af8789bbfe300786f6bd83ae6ef297e23dc8df8`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id dec-17-1 --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide dec-17-1`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "dec-17-1",
  "title": "evaluation groups 8 (copy)",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata",
  "acceptanceCriteria": "- Maven tests and create functional tests based on a rule grammar"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "dec-17-1",
  "phase": "implementation",
  "capsuleSha256": "sha256:08e3adb0da5515b4fb6dafe208642936e48942e859bb353f51cc8a4d5a6342f5",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:43610e5d8db0e7d02c9a006f59a9dad54da74ec3f05aaffec2762aaea3b469e4"}],
  "clauses": [{"id":"DEC-17-1:AC-001","source":"S1","line":139,"text":"Maven tests and functional tests shall exercise the rule grammar and demonstrate\ngrouped row-wise evaluation for the balance-greater-than-100 and active-status\nexample. *(S1)* [scope:SRI-e2761826092c]","verification":{"criterionId":"DEC-17-1:AC-001","methods":["test"]}},{"id":"DEC-17-1:AC-002","source":"S1","line":143,"text":"The functional test suite shall verify explicit rejection of missing/null or\nduplicate keys, invalid balance data, and unknown fields. *(S2)*","verification":{"criterionId":"DEC-17-1:AC-002","methods":["test"]}},{"id":"DEC-17-1:REQ-001","source":"S1","line":115,"text":"The engine shall accept a caller-configured set of grouping keys and evaluate the\nsupplied rule independently against each row, using each row's business fields\nand key metadata. *(S1)* [scope:SRI-db2e010ed68b]\nFor any: non-empty list of rows with a configured grouping-key set and valid\nfields\nRule: exactly one pass/fail result is produced for each input row.","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-17-1:REQ-002","source":"S1","line":121,"text":"The engine shall retain the configured grouping-key values as metadata on each\nrow result and derive the group result from the row results. *(S1)*\nFor any: boolean groupResult and boolean rowResults for every row in a\nnon-empty valid group\nRule: groupResult == everyRowPasses(rowResults)","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-17-1:REQ-003","source":"S1","line":128,"text":"The engine shall reject missing, null, or duplicate configured key values and\ninvalid rule data with explicit errors rather than returning success-shaped\nresults. *(S2)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-17-1:REQ-004","source":"S1","line":131,"text":"The engine shall return no row results for empty grouped input. *(S3)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-17-1:REQ-005","source":"S1","line":135,"text":"The engine shall preserve existing behavior for non-grouped rule evaluation and\nuse the existing rule grammar, extended only as needed for row-wise field access\nand comparisons. *(S3)*","verification":{"criterionId":null,"methods":["test"]}}]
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
{"lesson":"\"Mutation proof is partial for implementation. The selected tests do not execute changed lines at src/main/java/com/ruleengine/engine/RuleEvaluator.java:367.\" came up 5 times in a code step. What moves it on: singularity-flow phase ready-for-review implementation --work-id has_non_of --for-agent --json","id":"K-6acc005ec30b","kind":"refusal","topic":"process","from":"has_non_of step implementation","repeats":1}
{"lesson":"When changing src/main/java/com/ruleengine/engine/RuleEvaluator.java (evaluate), add a test for Add a test checking the exact calculated numeric output at, because stress test left a surviving arithmetic-operator in eval-ccre. Check: mutation stress test kills arithmetic-operator in.","id":"K-cea5c78fd393","kind":"mutation-survivor","topic":"boundary","from":"eval-ccre step implementation"}
{"lesson":"When updating src/main/java/com/ruleengine/engine/RuleEvaluator.java, address: The evaluator treats a missing candidate list as an ordinary non-match instead of rejecting it as required by, because review flagged this in has_non_of. Check: verify boundary before submitting.","id":"K-2ff611d37db8","kind":"finding","topic":"boundary","from":"has_non_of step implementation"}
```

# Repository brief: .w-07588c69655c248f910603e2 at b5510979b346 (for implementation, focused on this Story)

## What a change touches
- src/test/java/com/ruleengine/RuleEngineApiTest.java (planned)
- src/main/java/com/ruleengine/api/RuleController.java (planned): defines RuleController, evaluate, evaluateBatch and 9 more
- src/main/java/com/ruleengine/engine/RuleEvaluator.java (planned): 28 rules
- src/main/java/com/ruleengine/service/RuleService.java (planned): 4 rules
- src/main/java/com/ruleengine/api/GlobalExceptionHandler.java (planned): defines invalidRule, notFound, badRequest and 2 more
- src/test/java/com/ruleengine/GroupedEvaluationApiTest.java (new, planned)
- src/main/java/com/ruleengine/model/GroupedRowEvaluationResponse.java (new, planned)
- src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java (new, planned)
- src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java (new, planned)

## Rules that apply
- GX-STORY:AC-001: Maven tests shall include functional tests based on the rule grammar for independently evaluated and grouped account tuples. *(S3)* [scope:SRI-e2761826092c]. Documented; no code enforcing it was found. (spec.md › GX-STORY:AC-001)
- GX-STORY:REQ-005: The row-wise evaluation shall not require an application to evaluate all tuples again when only one tuple changes. Verification method: functional tests inspect independent row inputs and outcomes. [scope:SRI-e2761826092c]. Documented; no code enforcing it was found. (spec.md › GX-STORY:REQ-005)

## Contracts
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- RuleController (spring restcontroller) injects RuleService (RuleController.java:13)

## Risks
- RuleEvaluator.applyOperator: the most complex function (complexity 41) (RuleEvaluator.java:222)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)
- RuleEvaluator.evaluateContains: complexity 10, 4 rules (RuleEvaluator.java:323)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleValidator.validateLiteralValue: complexity 13, 6 rules (RuleValidator.java:143)
- RuleValidator.validate: 4 rules (RuleValidator.java:31)
- RuleValidator.validateCondition: 5 rules (RuleValidator.java:47)

- … 83 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Impacted tests (2):** `src/test/java/com/ruleengine/GroupedEvaluationApiTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java`

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java`: `invalidRule` (L21–L23), `notFound` (L26–L28), `badRequest` (L31–L35), `unreadable` (L38–L41)
- `src/main/java/com/ruleengine/api/RuleController.java`: `RuleController` (L17–L19), `evaluate` (L23–L25), `evaluateBatch` (L28–L30), `validate` (L33–L35)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: `RuleEvaluator` (L32–L42), `evaluate` (L44–L86), `evaluateBatch` (L88–L137), `evaluateNode` (L139–L144)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:acc71fc9e3f76c403c617814ba6efb9c3e33bd44529f0b1177fe9cb7d96e1703. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/92d5bd1f4e995a5477c9412147aa3bcef940c8bfb2647c1c1c267e6d729dfbd0.json`), planning generation 1 (`submissions/planning/0a296c4beecf27658dfc3178a54a328842fc9b6cad4be459c02798f156eb76a5.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id dec-17-1 --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:2373c49d83079364834fa37559ad2d6979f914db5109ca4f1a031205213e7e89
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 0: no-retained-submission; no passing execution is established by this projection.

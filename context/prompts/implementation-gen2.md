# Active Story phase contract: Build & review

- Work ID: `dec-27`
- Requested outcome: evaluation groups (copy) (copy) (copy) (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity Rule json { "op": "AND", "terms": [ { "field": { "name": "account_ty… (full request: Pinned Story source below); refined by this step's approved inputs from specification, planning (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `implementation`
- Generation to author: 2
- Changes allowed: May edit this phase's artifacts only. Application edits wait for its open code version.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Visual evidence: for screenshot/browser criteria, run one self-contained Playwright script (navigate, interact, save required PNGs to exact authorized paths, close) in one shell call.
- Property-based tests required by plan (3): P1 (DEC-27:AC-002; helper: RuleEvaluator.evaluate; domain: grouped rules with valid, missing, duplicate, unsupported, and empty metadata/data cases; invariant: invalid-input-rejection: invalid grouped inputs use the repository validation/error path; empty arrays produce deterministic empty results.) | P2 (DEC-27:REQ-001; helper: RuleEvaluator.evaluate; domain: namespace arrays of zero or more JSON records and valid grouped rules; invariant: invariant: each returned row matches every term in its group against that same row, and no non-matching row is returned.) | P3 (DEC-27:REQ-002; helper: FieldResolver.resolve; domain: valid key tuples and field paths accepted by the existing grammar; invariant: invariant: supported paths resolve according to existing semantics and every grouped result retains the source row's key tuple.). pom.xml declares no property library: write a seeded loop in plain JUnit 5 (no new dependency), which SFlow counts: a fixed `new Random(<seed>)`, 20+ inputs, each passed to the function. Tag each test `@ac:<CLAUSE-ID>`. Specification input classes to cover: empty, invalid. Aim for ~200 runs per property, on plain functions (pure logic out of UI handlers) so they take milliseconds. Shapes: round-trip (There and back again), invariant (Always or never), reference-oracle (Same answer as a simpler reference), metamorphic (Known change in -> known change out), invalid-input-rejection (Every invalid input refused the same way), action-sequence (Any order of actions). Example skeleton:
```
// @ac:DEC-27:AC-002
@Test
void p1() {
  Random random = new Random(1337);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluate(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}

// @ac:DEC-27:REQ-001
@Test
void p2() {
  Random random = new Random(1338);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleEvaluator.evaluate(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}

// @ac:DEC-27:REQ-002
@Test
void p3() {
  Random random = new Random(1339);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = FieldResolver.resolve(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}
```
- Optional, for the Story's "What this change does" page: in `.sflow-state/artifacts/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `DEC-27:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; run tests with `singularity-flow tests run` (a pass on unchanged code counts at publish so it is not run again), and when prepublish returns commands.publish, run it. Never edit build/test scripts just to emit reports.
- Departures: approved inputs are fixed. Any gap (plan row, test, wording, clause) is a departure, not an upstream issue, and never a reason to stop — say it once in your notes file and keep coding. Never edit the earlier document. A file you change that no plan row names is no departure: under `## Changes outside the plan` in this step's document, list it in backticks and say why.
- Notes: `task.result.notes` names your notes file, one JSON object, only when you have something to say: `{"changes":[{"files":["FILE"],"clauses":["CLAUSE"],"why":"TEXT"}],"asked":[{"instruction":1,"clauses":["CLAUSE"]}]}`. A change can also be `{"row":{"op":"add-test","test":"FILE"},"clauses":["CLAUSE"],"why":"TEXT"}` for a plan row, `{"document":"STEP","draft":"FILE","why":"TEXT"}` for an approved document (your changed copy), or `{"finding":"ID"}` for a listed item you fixed. `asked` says what became of each thing the person typed: its clauses, `"change":1` or `"question":true`. If you cannot go on, write `{"blocked":{"because":"documents|package|access","why":"TEXT"}}`.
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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=35a5a931a80bdf6d43795c7418a26b42c975f44290bf561a6a9fab496544ff41 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

The existing rule-engine caller evaluates JSON rule expressions against namespace data represented as arrays of records. This Story adds evaluation-group-aware, row-wise evaluation so fields in one group are evaluated against the same record, while preserving existing grammar and behavior. The principal actor is the existing library/service caller. The scope covers rule/data modeling, grouping, key metadata, nested fields supported by the existing grammar, and Maven/functional tests; API, persistence, UI, and new external interfaces are excluded.

## Actors

- **Rule-engine caller:** Supplies a rule and namespace data through the existing library/service interface and consumes deterministic evaluation results or repository-standard validation errors.
- **Rule-engine implementation:** Interprets the existing rule grammar, groups terms, evaluates rows, and validates required group/key metadata; it has no authority to introduce a new external interface.

## User scenarios

### S1 — Evaluate grouped account rules row by row

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A rule contains multiple terms for the same namespace and evaluation group, and that namespace contains an array of account records with key metadata and nested balance data.

- **Given** account type, balance, and status terms share an evaluation group and a record has matching values
  **When** the caller evaluates the rule against the namespace array
  **Then** the engine reports that record as a match and keeps its declared key metadata with the result.

- **Given** multiple records have distinct key tuples and only some satisfy every term in the group
  **When** the caller evaluates the rule
  **Then** each record is evaluated independently and only matching rows are reported as matches.

### S2 — Validate grouped input and rule grammar

**Priority:** P2

- **Given** a rule or data input has missing group/key metadata, duplicate keys, unsupported nested paths, malformed grammar, or an empty namespace array
  **When** the caller evaluates it
  **Then** the engine applies explicit repository-standard validation/error behavior and does not silently produce a success-shaped result.

## Failure and empty states

- **Empty:** An empty namespace array produces no matching rows and a deterministic empty result, unless existing validation rules reject the input.
- **Failure:** Malformed rules, missing required metadata, duplicate keys, or unsupported paths produce the existing validation/error representation; the engine does not silently ignore the invalid condition.
- **Partial:** A namespace with both matching and non-matching rows returns the matching rows only, with each row's key metadata preserved (`DEC-27:REQ-001`).

## Permissions

The existing rule-engine caller may submit rules and namespace data through the existing interface. No new permission model is introduced; callers without access to that existing interface cannot invoke this behavior and receive the interface's existing access response.

## Boundary conditions

The request defines no new size, count, timeout, or performance limit. Evaluation is row-wise for every record in the supplied namespace array. A key is the declared tuple of metadata fields for the applicable evaluation group; absent or duplicate keys are validation failures. Empty arrays are handled as stated under Failure and empty states. Nested paths are supported only where the existing grammar supports them; unsupported paths are validation failures (`DEC-27:REQ-002`).

## Requirements

- Group terms by their declared namespace and evaluation-group metadata, and evaluate all terms in a group against the same data row while preserving that row's key metadata. *(S1)* [DEC-27:REQ-001] [scope:SRI-e2761826092c]
    For any: namespace array with zero or more records and a valid grouped rule
    Rule: each group evaluation is row-wise, and a row matches only when all terms in the group match that same row.
- Support key tuples and existing nested-field grammar without changing existing non-grouped rule behavior. *(S1, S2)* [DEC-27:REQ-002]
    For any: valid key metadata and a field path accepted by the existing grammar
    Rule: the evaluation result retains the key tuple and resolves the field according to existing path semantics.
- Reject or represent invalid grouped inputs using repository-standard validation/error behavior rather than silently succeeding. *(S2)* [DEC-27:REQ-003]

- Maven tests and functional tests based on the rule grammar demonstrate matching and non-matching rows across multiple inputs, including key metadata and nested supported fields. *(S1)* [DEC-27:AC-001]
- Functional tests demonstrate explicit handling of malformed rules, missing or duplicate group/key metadata, unsupported paths, and empty arrays. *(S2)* [DEC-27:AC-002]

## Non-functional requirements

None: this change introduces no new latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

- Existing library/service interfaces, operators, validation/error conventions, and nested-field semantics remain the compatibility baseline.
- No new external API, persistence model, UI, or permission system is required unless an existing interface necessarily exposes the behavior.
- “Duplicate key” means two rows resolve to the same declared key tuple for the applicable evaluation group; the implementation will use the repository's standard validation representation for the error.

## Out of scope

- Adding or changing external APIs, CLI commands, persistence, or UI.
- Defining key fields not supplied by the rule/data metadata.
- Supporting nested field paths that the existing rule grammar does not support.
- Changing behavior of existing non-grouped rule evaluation.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370 --section "<heading>"`.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=e055d1a93050514fb99dbe5f42aaef6f28ccd6ff0821acc011912ee3d650df95 status=captured projection=approved-summary -->

# Approved agent brief — Planning

- Producer: `planning` generation 1; source `.sflow-state/artifacts/planning/plan.md`

## Summary from “Agent brief”

Extend the existing `POST /api/evaluate` contract rather than adding an endpoint. Preserve legacy single-record evaluation, add backward-compatible grouped rule metadata and a row-result collection carrying each matching row's key tuple, and centralize row identity validation before predicates run. The implementation is expected in the model, evaluator, resolver/validator, controller serialization path, and existing API test suite. Proof is `mvn test`, with focused functional cases for matching, non-matching, nested supported fields, exact numeric boundaries, malformed metadata, duplicate keys, and empty arrays. Main risks are response compatibility, row identity leakage, and the existing `FieldResolver`/`ValueComparator` complexity.

## Test strategy

Each approved clause is proved with the existing JUnit 5 MockMvc test file. Product paths are separated from test paths in the table, and all rows use the approved clause IDs. The functional matrix covers two or more records, a mixed match/non-match result, nested `balances.total`, balance 100 and 101 boundaries, inactive status, malformed rule metadata, missing and duplicate keys, unsupported paths, empty arrays, and legacy non-grouped requests. Final evidence is the governed Maven test result.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-27:AC-001` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing `/api/evaluate` returns matching grouped row results for multiple records, preserves each key tuple, resolves supported nested fields, and leaves non-matching rows out. |
| `DEC-27:AC-002` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing validation/error response is observed for malformed rules, absent or duplicate group/key metadata, unsupported paths, and empty arrays are deterministic. |
| `DEC-27:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every grouped term is evaluated against the same row and only rows satisfying the complete group are returned with key metadata. |
| `DEC-27:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Key tuples are preserved, supported nested paths resolve, unsupported paths fail, and existing non-grouped tests remain green. |
| `DEC-27:REQ-003` | `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Invalid grouped input is rejected or represented using the existing error path and never silently succeeds. |

## Risks and rollback

Risks: adding grouped fields to the existing condition model could change JSON compatibility; preserve the current string-field path and keep all existing API tests green. Evaluating a row with another row's values could produce false matches; validate row identity and assert mixed-row cases. Duplicate or missing keys could be silently accepted; validate before predicates and assert the existing error response. Nested resolver changes could affect wildcard behavior; retain the current resolver tests and add only supported grouped paths. Rollback is a source revert of the model/evaluator/response/test changes; no persisted data or schema migration is introduced.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found the current evaluation boundary is the existing `POST /api/evaluate` endpoint and `RuleEvaluator.evaluate(...)`, which return one `EvaluationResponse`; grouped evaluation needs a concrete result shape for multiple matching rows and preserved key metadata. Should the plan extend this existing endpoint/response (recommended), with a `matches`/row-results collection carrying each key tuple, or should grouped evaluation remain library/service-only and use a new internal result type without changing the HTTP contract? This is needed to avoid a conditional implementation plan. _(version 1)_
  - **Answer:** extend-existing-api
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-27:499bc2f72a0989763bc0569529416e505e66e3826aa411dfa018568392b49ed3 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `09ed29fd8e710d25c367386785fa666fa13990fb699e470c0049cb0357a827d0`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id dec-27 --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide dec-27`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "dec-27",
  "title": "evaluation groups (copy) (copy) (copy) (copy)",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata\ndata will come in json and as array for that namespace ,namespace menas entity\nRule json\n{\n  \"op\": \"AND\",\n  \"terms\": [\n    {\n      \"field\": {\n        \"name\": \"account_type\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"equal_to\",\n      \"value\": \"BROKERAGE\"\n    },\n    {\n      \"field\": {\n        \"name\": \"balance\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"gt\",\n      \"value\": 10000\n    },\n    {\n      \"field\": {\n        \"name\": \"status\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"equal_to\",\n      \"value\": \"ACTIVE\"\n    }\n  ]\n}\n\nData :\n{\n  \"accounts\": [\n    {\n      \"account_number\": \"ACC001\",\n      \"account_type\": \"BROKERAGE\",\n      \"balances\": {\n        \"total\": 25000,\n        \"available\": 15000,\n        \"pending\": 10000\n      },\n      \"features\": [\n        \"MARGIN\",\n        \"OPTIONS\",\n        \"DIRECT_DEPOSIT\"\n      ]\n    }\n  ]\n}",
  "acceptanceCriteria": "- Maven tests and create functional tests based on a rule grammar"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "dec-27",
  "phase": "implementation",
  "capsuleSha256": "sha256:de8e9cae40ab5547a720d9df4860a0f42b7afb96dcbd19ee84180030a264dd72",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:1b3eb8e88becb39222959ea0194ec2d8699ebee276d8f7ba2e11b47a2783e2fc"}],
  "clauses": [{"id":"DEC-27:AC-001","source":"S1","line":70,"text":"Maven tests and functional tests based on the rule grammar demonstrate matching and non-matching rows across multiple inputs, including key metadata and nested supported fields. *(S1)*","verification":{"criterionId":"DEC-27:AC-001","methods":["test"]}},{"id":"DEC-27:AC-002","source":"S1","line":71,"text":"Functional tests demonstrate explicit handling of malformed rules, missing or duplicate group/key metadata, unsupported paths, and empty arrays. *(S2)*","verification":{"criterionId":"DEC-27:AC-002","methods":["test"]}},{"id":"DEC-27:REQ-001","source":"S1","line":62,"text":"Group terms by their declared namespace and evaluation-group metadata, and evaluate all terms in a group against the same data row while preserving that row's key metadata. *(S1)* [scope:SRI-e2761826092c]\nFor any: namespace array with zero or more records and a valid grouped rule\nRule: each group evaluation is row-wise, and a row matches only when all terms in the group match that same row.","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-27:REQ-002","source":"S1","line":65,"text":"Support key tuples and existing nested-field grammar without changing existing non-grouped rule behavior. *(S1, S2)*\nFor any: valid key metadata and a field path accepted by the existing grammar\nRule: the evaluation result retains the key tuple and resolves the field according to existing path semantics.","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-27:REQ-003","source":"S1","line":68,"text":"Reject or represent invalid grouped inputs using repository-standard validation/error behavior rather than silently succeeding. *(S2)*","verification":{"criterionId":null,"methods":["test"]}}]
}
```

# Human clarification checkpoint

Phase `implementation` rework (mode `when-needed`, overrides generic prose): ask via `ask_user` (VS Code: `vscode_askQuestions`, max 3) only for new blocking ambiguity; otherwise address review findings directly.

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
{"lesson":"When extending `ConditionNode`, preserve the legacy string-field binding and","id":"K-15f5fc3fdcf2","kind":"agent","topic":"process","from":"yxz step implementation","mayBeOutOfDate":true}
```

# Repository brief: .w-58f36bc9162da410c1a78be4 at c68a79f96346 (for implementation, focused on this Story)

## What a change touches
- RuleEvaluator.hasEvaluationGroup (changed): (RuleEvaluator.java:173)
- RuleEvaluator.evaluateGrouped (changed): 5 rules (RuleEvaluator.java:98)
- RuleValidator.validateGroupedMetadata (changed): 8 rules (RuleValidator.java:49)
- RuleValidator.hasGroupedMetadata (changed): (RuleValidator.java:90)
- RuleValidator.validate (changed): 4 rules (RuleValidator.java:31)
- RuleEvaluator.evaluate (changed): 3 rules (RuleEvaluator.java:47)
- RuleEvaluator.collectLeaves (changed): 4 rules (RuleEvaluator.java:179)
- RuleValidator.collectLeaves (changed): 4 rules (RuleValidator.java:109)
- RuleValidator.hasUnbalancedBrackets (changed): 2 rules (RuleValidator.java:97)
- RuleEvaluator.extractKeys (changed): 1 rule (RuleEvaluator.java:161)
- ConditionNode.getEvaluationGroup (changed): (ConditionNode.java:190)
- ConditionNode.setEvaluationGroup (changed): (ConditionNode.java:194)
- FieldResolver.resolve (changed): 5 rules (FieldResolver.java:39)
- ConditionNode.setField (changed): 4 rules (ConditionNode.java:111)

## Rules that apply
- RuleValidator.validateLogicalNode: when `logic == LogicalOperator.NOT` and `hasSingle && hasList` → does `errors.add(path + ": NOT operator should specify either 'condition' or single-item 'conditions', not both")`. Documented, enforced. (RuleValidator.java:159; README.md › Rule format)
- RuleEvaluator.evaluateContains: when `new EvalOutcome(matched, "Field " + (contains` → returns `"contains"`. Documented, enforced. (RuleEvaluator.java:454; README.md › Evaluate a rule)

## Contracts
- RuleEvaluator (spring component) injects FieldResolver, ValueComparator, RuleValidator, OutputTemplateResolver (RuleEvaluator.java:28)
- POST /api/rules takes RuleDefinition {id: String; name: String (required, not blank); description: String; priority: int; enabled: boolean; condition: ConditionNode (required); onMatch, onNoMatch: Map<String, Object>; … 1 more} and returns it; refuses with 400 (1 check) (RuleController.java:40)
- GET /api/rules and returns list of RuleDefinition (RuleController.java:45)

## Risks
- (changed by this Story) src/main/java/com/ruleengine/engine/RuleEvaluator.java: changed 2 times in 12 months, complexity 151
- (changed by this Story) RuleValidator.validateGroupedMetadata: complexity 19, 8 rules (RuleValidator.java:49)
- (changed by this Story) src/main/java/com/ruleengine/engine/RuleValidator.java: changed 2 times in 12 months, complexity 88
- (changed by this Story) ConditionNode.setField: 4 rules (ConditionNode.java:111)
- (changed by this Story) FieldResolver.resolve: 5 rules (FieldResolver.java:39)

- … 110 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Potential breaking export changes (verify all callers):**
- `src/main/java/com/ruleengine/model/EvaluationResponse.java` (`EvaluationResponse`): Exported function 'EvaluationResponse' now takes 9 params (was 8).
**Downstream callers (4):** `src/main/java/com/ruleengine/engine/OutputTemplateResolver.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/service/RuleService.java`
**Impacted tests (1):** `src/test/java/com/ruleengine/RuleEngineApiTest.java`
**AST symbol signatures (prefer targeted reads over whole-file dumps):**
- `src/main/java/com/ruleengine/engine/FieldResolver.java`: ResolvedField(3 params), missing(0 params), found(1 params), projected(1 params), resolve(2 params)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: evaluate(3 params), evaluateBatch(4 params)
- `src/main/java/com/ruleengine/engine/RuleValidator.java`: validate(1 params)
- `src/main/java/com/ruleengine/model/ConditionNode.java`: all(1 params), any(1 params), not(1 params), leaf(3 params), leafFieldCompare(3 params), isLogicalNode(0 params), isLeafNode(0 params), isCaseSensitiveOrDefault(0 params), getLogic(0 params), setLogic(1 params)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: EvaluationResponse(9 params)
- `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`: BatchEvaluationResponse(5 params)

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/engine/FieldResolver.java`: `ResolvedField` (L25–L37), `missing` (L26–L28), `found` (L30–L32), `projected` (L34–L36)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: `RuleEvaluator` (L35–L45), `evaluate` (L47–L95), `evaluateGrouped` (L98–L159), `extractKeys` (L161–L171)
- `src/main/java/com/ruleengine/engine/RuleValidator.java`: `RuleValidator` (L23–L29), `validate` (L31–L46), `validateGroupedMetadata` (L49–L88), `hasGroupedMetadata` (L90–L95)
- `src/main/java/com/ruleengine/model/ConditionNode.java`: `ConditionNode` (L28–L29), `all` (L31–L36), `any` (L38–L43), `not` (L45–L50)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: `EvaluationResponse` (L9–L20)
- Mapped test files: `src/test/java/com/ruleengine/RuleEngineApiTest.java`

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:145451dbc677430d80dd22c019da57d1eabd7048eff7c1c1e9b2a89d9dd0038e. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/ef7f27e49e6347baef08ccbce23c4653538e85fdf0ea767c2b2ccc3c3a628bc7.json`), planning generation 1 (`submissions/planning/94efcc397951932e468c569d2d08d5dab6279a239922c8ffc2257afbb9659843.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id dec-27 --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:f52ba39b9529180665daf2bef02c45b120c159a889161e4aa25f220b49cbeb18
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 1: no-retained-submission; no passing execution is established by this projection.

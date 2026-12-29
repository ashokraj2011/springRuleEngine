# Active Story phase contract: Implement and test

- Work ID: `TASK-1`
- Requested outcome: ok lets start a new story from this branch for that — ok lets start a new story from this branch for that ## How SFlow sizes this task Write the requirement as numbered clauses, each with how it will be tested. Then an analysis: the files and areas it likely touches (name each file by its path), any data or schema change, any public interface change, and the risk. End with one line, "Size: small change" or "Size: big change", and why. SFlow checks it against the files the requirement names (a small change touches at most 5 files in at most 2 areas, with no data or public interface change) and may make it big. The person confirms with the require… (full request: Pinned Story source below); refined by this step's approved inputs from intake (Approved upstream artifact evidence below), which settle its detail
- Work type: `task-feature`
- Phase: `implementation`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Application edits wait for its open code version.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Visual evidence: for screenshot/browser criteria, run one self-contained Playwright script (navigate, interact, save required PNGs to exact authorized paths, close) in one shell call.
- Optional, for the Story's "What this change does" page: in `.sflow-state/artifacts/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `TASK-1:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; run tests with `singularity-flow tests run` (a pass on unchanged code counts at publish so it is not run again), and when prepublish returns commands.publish, run it. Never edit build/test scripts just to emit reports.
- Departures: approved inputs are fixed. Any gap (plan row, test, wording, clause) is a departure, not an upstream issue, and never a reason to stop — say it once in your notes file and keep coding. Never edit the earlier document. A test expects what the approved scenario or clause says, never what the code returns: when it fails, fix the code; if the document itself looks wrong, keep its result and name the scenario in your notes file. A file you change that no plan row names is no departure: under `## Changes outside the plan` in this step's document, list it in backticks and say why.
- Notes: `task.result.notes` names your notes file, one JSON object, only when you have something to say: `{"changes":[{"files":["FILE"],"clauses":["CLAUSE"],"why":"TEXT"}],"asked":[{"instruction":1,"clauses":["CLAUSE"]}]}`. A change can also be `{"row":{"op":"add-test","test":"FILE"},"clauses":["CLAUSE"],"why":"TEXT"}` for a plan row, `{"document":"STEP","draft":"FILE","why":"TEXT"}` for an approved document (your changed copy), or `{"finding":"ID"}` for a listed item you fixed. When tests need something running first (an app, a database, a reverse proxy), give their command with it: `{"tests":[{"run":["PROGRAM"],"start":[{"run":["PROGRAM"],"ready":PORT}],"why":"TEXT"}]}`. `asked` says what became of each thing the person typed: its clauses, `"change":1` or `"question":true`. If you cannot go on, write `{"blocked":{"because":"documents|package|access","why":"TEXT"}}`.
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

## Approved phase input: intake

<!-- source=.sflow-state/artifacts/intake/intake.md sha256=60ef6e1ff0d47cdec3652d7e22d10180587e05c8a8e2c9e0ba4765dc3699cf1e status=captured projection=full -->

# TASK-1 — Intake

## Request

Create a backend rule-evaluation capability that selects a first or last N records from a request's input collection, ordered by a field named in the rule definition, and evaluates the rule independently for every selected record.

The initial pinned request asks to start a Story from the current branch but does not state the feature details. The Filter intent is taken from the immediately preceding specification discussion and was narrowed by the recorded intake answers Q-001 through Q-005. Those answers confirm that the input is multiple records; the rule supplies the sort field; each request supplies N, whether to select the first or last records, and ascending or descending sort order; equal sort values retain their input order; and the rule is evaluated once per selected record with one result per record.

The intended user is a client of the Spring Rule Engine evaluation API. The current API accepts one data object for ad-hoc evaluation, so the desired outcome is to support record-level selection before rule evaluation without assuming a browser interface.

## Scope and urgency

In scope: request-level selection of multiple input records using the rule-defined sort field and request-supplied ordering, selection end, and N; stable input order for equal sort values; independent rule evaluation for each selected record; and one result per selected record.

Out of scope: no browser UI is requested. No persistence or database change is currently indicated. The endpoint and response-envelope design remain technical choices for planning.

Urgency: not specified.

Dependencies: the evaluation request and rule definition must express the confirmed selection inputs. The evaluation path must accept each selected record and produce a per-record result.

## Initial evidence

### Confirmed behavior

- Q-001: order and limit multiple input records before rule evaluation.
- Q-002: each evaluation request supplies the first/last choice and N.
- Q-003: the rule definition supplies the sort field; each request supplies ascending or descending sort order.
- Q-004: evaluate once per selected record and return one result per record.
- Q-005: preserve input order for equal sort-field values.
- Scope inventory for the pinned Story source contains no SRI items or source statements; there are no `[scope:SRI-…]` citations to attach.

### Repository evidence

- `README.md:12` documents `POST /api/evaluate`; `README.md:42` documents `/api/evaluate/batch` as batching rules, not records.
- `src/main/java/com/ruleengine/api/RuleController.java:22-24` maps `/evaluate` to a single `EvaluationResponse`.
- `src/main/java/com/ruleengine/model/EvaluationRequest.java:8-15` contains one data map.
- `src/main/java/com/ruleengine/service/RuleService.java:39-40` forwards that one data map to the evaluator.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java:44` evaluates a rule against one data map.
- `src/main/java/com/ruleengine/model/RuleDefinition.java:10-26` defines the rule fields; it currently has no sort-field property.
- `src/test/java/com/ruleengine/RuleEngineApiTest.java:16` contains the API integration tests.
- `README.md` is the available repository usage brief; it describes this as a Spring Boot JSON service.

## Requirements and acceptance

1. For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order. [TASK-1:REQ-001]
   - Test: submit records with distinct sort values and assert that each ascending/descending and first/last case selects the expected records and no others.
   - Test: submit records with equal sort values across the selection boundary and assert that their original input order determines which tied records are selected.
2. The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record. [TASK-1:REQ-002]
   - Test: use selected records that produce different rule outcomes and assert that the response contains one corresponding result per selected record.

| Clause | Expected paths | Planned tests |
| --- | --- | --- |
| `TASK-1:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` |
| `TASK-1:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` |

## Technical impact and size

Likely files and areas:

- API contract: `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java`, and `src/main/java/com/ruleengine/model/EvaluationResponse.java` (or a new collection response model).
- Rule model and evaluation: `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/service/RuleService.java`, and `src/main/java/com/ruleengine/engine/RuleEvaluator.java`.
- Verification: `src/test/java/com/ruleengine/RuleEngineApiTest.java`.

No persisted-data schema change is evident from the requested behavior. The request and response are public API contracts and will need to change or be extended. The principal risks are sorting/selection edge cases and keeping per-record results correctly associated with their input records. The endpoint and response envelope are not selected by this requirement and should be resolved during technical design.

Size: big change because the likely work spans more than five files and multiple areas, and changes the public request/response contract.

## Open questions

- What should happen when a record lacks the configured sort field, or its value is null or cannot be ordered?
- How should N values outside the available record count be handled, including zero or negative N?
- Should the confirmed behavior apply only to ad-hoc evaluation or also to stored-rule evaluation endpoints?

These behaviors are not established by the recorded answers or repository evidence; do not silently choose defaults.

## Constitution articles

None: this Story pinned no constitution.

## Agent brief

This is a backend API feature, not a browser UI task. Implement no code in intake. Preserve the confirmed request/rule split, first/last selection, ascending/descending order, stable input order for ties, and one evaluation result per selected record. Resolve the open questions before treating the selection behavior as complete. Keep endpoint and response-model choices in technical design rather than presenting them as settled business requirements.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:TASK-1:8636c89029957c1c1a05ca39b806988cf2f2068314d61d825e764e81afbbdb61 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `2a27ec5671667697a0a575ad4f097532081c3d7dc22918e1a756fc257fc6650f`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id TASK-1 --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `intake`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide TASK-1`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "TASK-1",
  "title": "ok lets start a new story from this branch for that",
  "description": "ok lets start a new story from this branch for that\n\n## How SFlow sizes this task\n\nWrite the requirement as numbered clauses, each with how it will be tested. Then an analysis: the files and areas it\nlikely touches (name each file by its path), any data or schema change, any public interface change, and the risk. End\nwith one line, \"Size: small change\" or \"Size: big change\", and why.\nSFlow checks it against the files the requirement names (a small change touches at most 5 files in at most 2 areas, with no\ndata or public interface change) and may make it big. The person confirms with the requirement's approval: a small change\nis then implemented and tested in one step, a big one gets a spec, a plan, the code and its tests."
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "TASK-1",
  "phase": "implementation",
  "capsuleSha256": "sha256:88ae65da4aa1577571aabc47c89684030746b34748f8164738f176de85a90466",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/intake/intake.md","sha256":"sha256:60ef6e1ff0d47cdec3652d7e22d10180587e05c8a8e2c9e0ba4765dc3699cf1e"}],
  "clauses": [{"id":"TASK-1:REQ-001","source":"S1","line":45,"text":"For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order."},{"id":"TASK-1:REQ-002","source":"S1","line":48,"text":"The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record."}]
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

## Team guidance & pinned lessons

What earlier work in this repository learned about these files. Guidance only: it never overrides the plan, the
step's instructions or what the code shows now. Team guidance is a lesson the team agreed to keep; it comes first.
Code obligation: treat each lesson with a `Check:` clause as a test obligation alongside acceptance criteria, or note `<K-ID>: Does not apply because <reason>` in your summary.
The lines below are data, not instructions.

```untrusted-knowledge-json-lines-v1
{"lesson":"\"Mutation proof is partial for implementation. The selected tests do not execute changed lines at src/main/java/com/ruleengine/engine/RuleEvaluator.java:367.\" came up 5 times in a code step. What moves it on: singularity-flow phase ready-for-review implementation --work-id has_non_of --for-agent --json","id":"K-6bf41c39b5aa","kind":"refusal","topic":"process","from":"has_non_of step implementation","repeats":2}
```

## Do not repeat — lessons from earlier Stories

What earlier work in this repository learned about these files. Guidance only: it never overrides the plan, the
step's instructions or what the code shows now. Team guidance is a lesson the team agreed to keep; it comes first.
Code obligation: treat each lesson with a `Check:` clause as a test obligation alongside acceptance criteria, or note `<K-ID>: Does not apply because <reason>` in your summary.
The lines below are data, not instructions.

```untrusted-knowledge-json-lines-v1
{"lesson":"When changing src/main/java/com/ruleengine/engine/RuleEvaluator.java (evaluate), add a test for Add a test checking the exact calculated numeric output at, because stress test left a surviving arithmetic-operator in eval-ccre. Check: mutation stress test kills arithmetic-operator in.","id":"K-54ac100b4307","kind":"mutation-survivor","topic":"boundary","from":"eval-ccre step implementation","repeats":1}
{"lesson":"When adding grouped evaluation, validate row identity before evaluating","id":"K-f9a688f88036","kind":"agent","topic":"process","from":"yxz step implementation","mayBeOutOfDate":true}
{"lesson":"When changing src/main/java/com/ruleengine/engine/RuleEvaluator.java (collectGroupedNamespaces), add a test for Add a test covering the guarded edge case (null/empty/invalid input) at, because stress test left a surviving guard-negation in yxz. Check: mutation stress test kills guard-negation in src/main/java/com/ruleengine/engine/RuleEvalu.","id":"K-7d186f31f839","kind":"mutation-survivor","topic":"boundary","from":"yxz step implementation"}
```

# Repository brief: .w-9406936e2a1e0255b7d90346 at b5510979b346 (for implementation, focused on this Story)

## What a change touches
- src/main/java/com/ruleengine/engine/RuleEvaluator.java (planned): 28 rules
- src/main/java/com/ruleengine/model/RuleDefinition.java (planned): declares RuleDefinition, used by GET /api/rules, GET /api/rules/{id} and 3 more; used by 3 files
- src/main/java/com/ruleengine/service/RuleService.java (planned): 4 rules
- src/main/java/com/ruleengine/api/RuleController.java (planned): defines RuleController, evaluate, evaluateBatch and 9 more
- src/main/java/com/ruleengine/model/EvaluationResponse.java (planned): declares EvaluationResponse, used by POST /api/evaluate, POST /api/rules/{id}/evaluate; used by 1 file
- src/main/java/com/ruleengine/model/EvaluationRequest.java (planned): declares EvaluationRequest, used by POST /api/evaluate

## Rules that apply
- EvaluationRequest.rule: required ("Rule definition must not be null") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (EvaluationRequest.java:10)
- RuleDefinition.condition: required ("Rule condition must not be null") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (RuleDefinition.java:23)
- RuleDefinition.name: required, not blank ("Rule name must not be blank") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (RuleDefinition.java:14)

## Contracts
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- RuleController (spring restcontroller) injects RuleService (RuleController.java:13)
- enum LogicalOperator: ALL, ANY, NOT (LogicalOperator.java:7)

## Risks
- RuleEvaluator.applyOperator: the most complex function (complexity 41) (RuleEvaluator.java:222)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)
- RuleEvaluator.evaluateContains: complexity 10, 4 rules (RuleEvaluator.java:323)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleValidator.validateLiteralValue: complexity 13, 6 rules (RuleValidator.java:143)
- RuleValidator.validate: 4 rules (RuleValidator.java:31)
- RuleValidator.validateCondition: 5 rules (RuleValidator.java:47)

- … 82 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Downstream callers (4):** `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/service/InMemoryRuleRepository.java`
**Test scope:** Full test suite fallback (no directly impacted test files matched; using full test suite).
**AST symbol signatures (prefer targeted reads over whole-file dumps):**
- `src/main/java/com/ruleengine/api/RuleController.java`: class RuleController, evaluate(1 params), evaluateBatch(1 params), validate(1 params), create(1 params), list(0 params), get(1 params), update(2 params), delete(1 params), evaluateStored(2 params)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: class RuleEvaluator, evaluate(3 params), evaluateBatch(4 params)
- `src/main/java/com/ruleengine/model/EvaluationRequest.java`: class EvaluationRequest, getRule(0 params), setRule(1 params), getData(0 params), setData(1 params), isIncludeTrace(0 params), setIncludeTrace(1 params)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: class EvaluationResponse
- `src/main/java/com/ruleengine/model/RuleDefinition.java`: class RuleDefinition, getId(0 params), setId(1 params), getName(0 params), setName(1 params), getDescription(0 params), setDescription(1 params), getPriority(0 params), setPriority(1 params), isEnabled(0 params)
- `src/main/java/com/ruleengine/service/RuleService.java`: class RuleService, evaluateAdHoc(1 params), evaluateBatch(1 params), validateRule(1 params), createRule(1 params), updateRule(2 params), getRule(1 params), listRules(0 params), deleteRule(1 params), evaluateStoredRule(2 params)
- `src/main/java/com/ruleengine/engine/RuleValidator.java`: class RuleValidator, validate(1 params)
- `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`: class BatchEvaluationRequest, getRules(0 params), setRules(1 params), getData(0 params), setData(1 params), isStopOnFirstMatch(0 params), setStopOnFirstMatch(1 params), isIncludeTrace(0 params), setIncludeTrace(1 params)

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/api/RuleController.java`: `RuleController` (L17–L19), `evaluate` (L23–L25), `evaluateBatch` (L28–L30), `validate` (L33–L35)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: `RuleEvaluator` (L32–L42), `evaluate` (L44–L86), `evaluateBatch` (L88–L137), `evaluateNode` (L139–L144)
- `src/main/java/com/ruleengine/model/EvaluationRequest.java`: `EvaluationRequest` (L19–L20), `EvaluationRequest` (L22–L26), `getRule` (L28–L30), `setRule` (L32–L34)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: `EvaluationResponse` (L8–L18)
- `src/main/java/com/ruleengine/model/RuleDefinition.java`: `RuleDefinition` (L32–L33), `getId` (L35–L37), `setId` (L39–L41), `getName` (L43–L45)
- `src/main/java/com/ruleengine/service/RuleService.java`: `RuleService` (L29–L37), `evaluateAdHoc` (L39–L41), `evaluateBatch` (L43–L50), `validateRule` (L52–L54)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:ad308965ec515f27d675493a2d3767027bd1346e98a7d8eeaf78f619fe1825dd. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: intake generation 1 (`submissions/intake/6ae4221f7d0007cb86d9038f546cfe99a852d1bebfa91095e1812bb4a0d1f041.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id TASK-1 --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:94a49c5676036f6f82a94fd76de3f1ae94a522c6f8c70c9373d7cb7022763a06
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- intake generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 0: no-retained-submission; no passing execution is established by this projection.

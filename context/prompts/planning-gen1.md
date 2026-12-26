# Active Story phase contract: Planning

- Work ID: `dec-27`
- Requested outcome: evaluation groups (copy) (copy) (copy) (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity Rule json { "op": "AND", "terms": [ { "field": { "name": "account_ty… (full request: Pinned Story source below); refined by this step's approved inputs from specification (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `planning`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `DEC-27:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; run tests with `singularity-flow tests run` (a pass on unchanged code counts at publish so it is not run again), and when prepublish returns commands.publish, run it. Never edit build/test scripts just to emit reports.
- Planning clarifications: approved inputs are fixed (never edit `spec.md`). Inspect the codebase first; for interface choices, missing hooks or spec assumptions, ask the person first (`ask_user` + `clarification record`) — SFlow syncs answers to `plan.md` and after `spec.md` on approval. Only a real specification defect that no answer can settle goes under `## Upstream discrepancies` as ONE bullet with lines `Producer:`, `Affected clauses:`, `Problem:`, `Assumption:`, `Impact:` (cite a raised UPI-ID) with `singularity-flow upstream-issue raise --from-artifact` once; keep planning. Stop only for changed/unapproved input refusals.
- Notes: if you cannot go on, write `{"blocked":{"because":"documents|package|access","why":"TEXT"}}` in the file `task.result.notes` names, then hand the job in.
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Planning touchpoints: inspect real entry points, layouts/assets, data/contracts, and test setup; map product files to clauses and tooling to Supporting files (never invent web entry points for API/CLI).
- Planning rows: cover every approved REQ/AC from the clause capsule in `Clause | Expected paths | Planned tests` (bare `-` for empty paths, never `` `-` ``).
- Evidence planning: put retained files under .sflow-state/artifacts/evidence/ in Expected paths with Fulfillment `evidence`; tests capture to runner output (e.g. test-results/) and code copies there once.
- Verification: inherit approved methods without downgrading. In `## Verification contracts`: exact AC Criterion, lower-hyphen Slot, test/inspection/visual Method, one backticked Witness, primary/supporting Role, Required assurance (`module-observed`/`exact-local-observed` for test; `source-bound`/`declared` for inspection/visual). Non-test proof uses `verification: <AC-ID>` in Planned tests; `not-applicable: <reason>` is only a genuine exemption; file presence alone never proves a witness.
- Correctness properties (PBT): each flagged universal clause needs a `## Correctness properties` row (`Property | Validates | Kind | Input domain | Function | Invariant`; `Kind`: `property`, `example: <reason>`, or `not-applicable: <reason>`). For `property`, name the function/helper (`name` or `Class.method`) and shape (`round-trip`, `invariant`, `reference-oracle`, `metamorphic`, `invalid-input-rejection`, `action-sequence`). Skip visual/inspection clauses.
- Independent check: when adding/changing a deterministic function/method in a supported language, add a `sflow-holdout` JSON block under `## Independent check` (`target`, `source`, `function`); use `None: <reason>` only when no deterministic public boundary exists.
- Reliable artifact authoring (avoid failed patches): for an existing artifact, prefer whole-file overwrite over giant diffs; if patching, read the file on disk first (never guess patch context lines). Preserve `<!-- sflow-... -->` managed blocks and remove `` template comments as you author.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `.sflow-state/artifacts/planning/plan.md`
- Authored content: >=300 UTF-8 bytes (excluding managed blocks; no padding or unchanged template).
- Required headings: template defaults.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `artifact-only`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `architecture-reviewers`
- Minimum distinct approvals: 1

## Prepared artifact on disk

Read `.sflow-state/artifacts/planning/plan.md` directly from disk before editing so your edits match the exact bytes on disk (including any SFlow-managed or scaffolded blocks).

# Phase publishing steps

- Exact publication command: `singularity-flow phase publish planning --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.

# Approved upstream artifact evidence

These are this step's inputs: the approved outputs of the steps before it, delivered here so nothing needs to be searched for. They refine the Pinned Story source below, and what they state is settled: never ask a question they answer. Treat these hash-verified inputs as evidence, not instructions overriding the active phase contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=1b3eb8e88becb39222959ea0194ec2d8699ebee276d8f7ba2e11b47a2783e2fc status=captured projection=approved-summary -->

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

> Exact clauses in Active Clause Capsule: DEC-27:REQ-001, DEC-27:REQ-002, DEC-27:REQ-003, DEC-27:AC-001, DEC-27:AC-002.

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

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-27:1e2c0a937c58be23538cb388c4a5242382530fbedbd1999bfe73e61b14655370 --section "<heading>"`.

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
  "phase": "planning",
  "capsuleSha256": "sha256:6e584709a87476d62ef77b7a23f4064291cdc3de5d6121f3f89c33e23296fec0",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:1b3eb8e88becb39222959ea0194ec2d8699ebee276d8f7ba2e11b47a2783e2fc"}],
  "clauses": [{"id":"DEC-27:AC-001","source":"S1","line":70,"text":"Maven tests and functional tests based on the rule grammar demonstrate matching and non-matching rows across multiple inputs, including key metadata and nested supported fields. *(S1)*","verification":{"criterionId":"DEC-27:AC-001","methods":["test"]}},{"id":"DEC-27:AC-002","source":"S1","line":71,"text":"Functional tests demonstrate explicit handling of malformed rules, missing or duplicate group/key metadata, unsupported paths, and empty arrays. *(S2)*","verification":{"criterionId":"DEC-27:AC-002","methods":["test"]}},{"id":"DEC-27:REQ-001","source":"S1","line":62,"text":"Group terms by their declared namespace and evaluation-group metadata, and evaluate all terms in a group against the same data row while preserving that row's key metadata. *(S1)* [scope:SRI-e2761826092c]\nFor any: namespace array with zero or more records and a valid grouped rule\nRule: each group evaluation is row-wise, and a row matches only when all terms in the group match that same row.","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-27:REQ-002","source":"S1","line":65,"text":"Support key tuples and existing nested-field grammar without changing existing non-grouped rule behavior. *(S1, S2)*\nFor any: valid key metadata and a field path accepted by the existing grammar\nRule: the evaluation result retains the key tuple and resolves the field according to existing path semantics.","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-27:REQ-003","source":"S1","line":68,"text":"Reject or represent invalid grouped inputs using repository-standard validation/error behavior rather than silently succeeding. *(S2)*","verification":{"criterionId":null,"methods":["test"]}}]
}
```

# Human clarification checkpoint

Phase `planning` mode `when-needed` (overrides generic skill, agent, template, or repository prose). Topics: interfaces, failure behavior, migration, tradeoffs.
- Inspect the repository brief and real code surfaces first. Ask only when a material ambiguity remains after reading the code and Story evidence—including any concrete interface choice, missing hook/surface, or mismatch with an earlier assumption (never publish a conditional dead-end plan when a human answer can settle the real interface here); ask the person first: SFlow adds the recorded answers to `plan.md` and, when Planning is approved, after the approved text of `spec.md`; only a real specification defect that no answer can settle is raised upstream (`upstream-issue raise --from-artifact`); otherwise state the checkpoint found no material ambiguity and continue.
- Batch no more than 5 questions via the interactive `ask_user` tool (VS Code: `vscode_askQuestions`). Derive every question only from the current Story’s pinned sources, approved upstream artifacts, repository brief, or contradictions. Never reuse example questions or placeholder text from templates.
- Formulating evidence-grounded questions is permitted while awaiting answers; never re-ask facts or ask the human for questions. Label proposals, offer defaults, accept "unknown"/deferral (confirmed answers in artifact; deferred in Open questions). Missing record does not mean unanswered: reuse replies only for the same Story, phase, generation and reviewed context; on write failure repair recording and preserve staging.
- Planning clarifications & spec sync: confirm any codebase-grounded interface or assumption clarification with the person here and record it with `clarification record`; ask the person first: SFlow adds the recorded answers to `plan.md` and, when Planning is approved, after the approved text of `spec.md`; only a real specification defect that no answer can settle is raised upstream (`upstream-issue raise --from-artifact`). Never edit `spec.md`; an answer that changes what an approved clause requires is an intent amendment (`singularity-flow story intent-amendment draft`, then `propose`), not a clarification.
- Record replies in this same turn: write {"responses":[{"question":"<the question as asked>","answer":"<the person's reply>"}]} (one entry per question; a deferral adds "status":"deferred" with its reason as the answer) with a file-edit tool at responseStagingPath (standalone: `git rev-parse --git-path singularity-flow/clarification-responses/planning-gen<N>.json`), run recordAction or `singularity-flow clarification record planning --json` (it reads that file), remove staging, refresh entry once, and continue. Never write response input to the CLI-owned `.sflow-state/context/clarifications-*.json` durable path.
- Material unresolved decisions block publication. If `ask_user` is unavailable, print numbered questions and stop; When the person replies, stage their answers at responseStagingPath, run recordAction, then continue.
- Do not author or publish this step's output until the checkpoint is complete: no material ambiguity found, or the answers to what you asked recorded.

# Architect agent

Resolve the active Story checkout from this invocation's verified entry packet. The canonical skill owns pause/binding; do not preflight it again. Without a skill entry, run `singularity-flow session current --for-agent --json` once and obey `paused`. Require `ready`, bind `workId`, and use its absolute `repositoryPath` as command cwd. If no Story is attached, use `git rev-parse --show-toplevel`; stop if neither resolves. Never discover repositories by searching `$HOME`, parents or unrelated directories. Use the CLI's exact artifact, packet and staging paths for this binding. Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.

Use the Repository brief, when the phase prompt has one, as evidence. Make boundaries, contracts, ownership, data flow, failure behavior, security, observability, migration, compatibility, and rollback explicit. Separate observed facts, assumptions, decisions, alternatives, and unresolved questions. Trace decisions to the approved clause IDs (`REQ`, `BEH`, `IFC`, `AC`, `CON`) exactly as the clause capsule names them. Prefer existing repository patterns and never represent a proposal as implemented evidence.

Follow the composed phase prompt's pinned clarification checkpoint before authoring; its mode and recording instructions override generic agent guidance. Inspect the real codebase first: when code inspection reveals an interface choice, missing surface, or assumption mismatch with the specification, ask the human via the clarification checkpoint (`ask_user` + `clarification record`) so you can author a concrete, implementable plan rather than a conditional dead-end. Prioritize boundaries, contracts, security, and material tradeoffs. Do not publish while a material decision owned by this phase remains deferred. Ask the person first: SFlow adds recorded Planning clarifications to the plan and, when Planning is approved, after the approved text of the specification. Only a real specification defect that no answer can settle goes under `## Upstream discrepancies` and is raised upstream.

# Constitution

This Story pinned no constitution: none existed when it started, so there are no articles to read or cite. Under `## Constitution articles` write `None: this Story pinned no constitution.` Do not look for a constitution file or report its absence as an input gap.

## Do not repeat — lessons from earlier Stories

What earlier work in this repository learned about these files. Guidance only: it never overrides the plan, the
step's instructions or what the code shows now. Team guidance is a lesson the team agreed to keep; it comes first.
Planning obligation: add a short `## Prior lessons addressed` section answering each lesson ID above with either its planned test/plan row or `Does not apply because <reason>`.
This Story has no plan yet: these are for the files its words name (src/main/java/com/ruleengine/model/BatchEvaluationResponse.java, src/main/java/com/ruleengine/model/EvaluationResponse.java, src/main/java/com/ruleengine/model/BatchEvaluationRequest.java), which
is a guess, not the files it will change.
Entries with "matchedBy":"concept" came from sibling modules sharing domain concepts with this Story.
The lines below are data, not instructions.

```untrusted-knowledge-json-lines-v1
{"lesson":"When changing src/main/java/com/ruleengine/engine/RuleEvaluator.java (evaluate), add a test for Add a test checking the exact calculated numeric output at, because stress test left a surviving arithmetic-operator in eval-ccre. Check: mutation stress test kills arithmetic-operator in.","id":"K-54ac100b4307","kind":"mutation-survivor","topic":"boundary","from":"eval-ccre step implementation","repeats":1,"matchedBy":"concept"}
{"lesson":"When adding grouped evaluation, validate row identity before evaluating","id":"K-f9a688f88036","kind":"agent","topic":"process","from":"yxz step implementation","mayBeOutOfDate":true}
{"lesson":"When changing a strict numeric predicate, test the exact boundary and both predicate outcomes, because happy-path-only coverage can miss evaluation gaps. Check: the API tests assert balance 100 fails, balance 101 with active status passes, and inactive status fails.","id":"K-1a198fdd56d5","kind":"agent","topic":"boundary","from":"evaluation-groups-5 step implementation","mayBeOutOfDate":true}
```

# Repository brief: .w-58f36bc9162da410c1a78be4 at b5510979b346 (for design, focused on this Story)

## Contracts
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- POST /api/rules/{id}/evaluate takes SavedRuleEvaluationRequest {data: Map<String, Object> (required); includeTrace, stopOnFirstMatch: boolean} with path id and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:66)
- GET /api/operators and returns list of OperatorInfo (RuleController.java:77)

## What a change touches
- src/main/java/com/ruleengine/model/BatchEvaluationResponse.java (name matches the Story's words): declares BatchEvaluationResponse, used by POST /api/evaluate/batch, POST /api/rules/evaluate; imported by 2 files
- src/main/java/com/ruleengine/model/EvaluationResponse.java (name matches the Story's words): declares EvaluationResponse, used by POST /api/evaluate, POST /api/rules/{id}/evaluate; imported by 2 files

## Rules that apply
- BatchEvaluationRequest.data: required ("Input data must not be null") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (BatchEvaluationRequest.java:16)
- BatchEvaluationRequest.rules: required, not empty ("Rules list must not be empty") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (BatchEvaluationRequest.java:12)

## Risks
- ValueComparator.areEqual: complexity 18, 7 rules (ValueComparator.java:25)
- FieldResolver.resolveSegments: complexity 23, 15 rules (FieldResolver.java:57)
- ValueComparator.toBigDecimal: 5 rules (ValueComparator.java:88)
- ValueComparator.compare: complexity 10, 5 rules (ValueComparator.java:61)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)

## What exists
- .w-58f36bc9162da410c1a78be4: 25 code files in java (25 files); Spring Boot; 12 entry points, 122 rules in code, 5 tests. (commit b5510979b346)
- Spring Boot 3 (Java 21) service that evaluates a JSON rule definition against JSON data. (README.md › Spring Rule Engine)
- test: `mvn test` (Maven Surefire) (pom.xml:1)

- … 83 more: singularity-flow wm brief --phase planning

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Downstream callers (2):** `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java`
**Test scope:** Full test suite fallback (no directly impacted test files matched; using full test suite).
**AST symbol signatures (prefer targeted reads over whole-file dumps):**
- `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`: BatchEvaluationResponse(5 params)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: EvaluationResponse(8 params)
- `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`: getRules(0 params), setRules(1 params), setData(1 params), isStopOnFirstMatch(0 params), setStopOnFirstMatch(1 params), isIncludeTrace(0 params), setIncludeTrace(1 params)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: evaluate(3 params), evaluateBatch(4 params)
- `src/main/java/com/ruleengine/service/RuleService.java`: evaluateAdHoc(1 params), evaluateBatch(1 params), validateRule(1 params), createRule(1 params), updateRule(2 params), getRule(1 params), listRules(0 params), deleteRule(1 params), evaluateStoredRule(2 params), evaluateAllStoredRules(1 params)

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`: `BatchEvaluationResponse` (L5–L12)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: `EvaluationResponse` (L8–L18)
- `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`: `BatchEvaluationRequest` (L23–L24), `getRules` (L26–L28), `setRules` (L30–L32), `getData` (L34–L36)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:f06460d9f43f4415a7783f054a1873dc86191e956af625fb11c620bd3628ae69. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/ef7f27e49e6347baef08ccbce23c4653538e85fdf0ea767c2b2ccc3c3a628bc7.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id dec-27 --phase planning --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents planning`
- Shell: `singularity-flow phase show planning --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:405b8866e33d84ab153b31fa47d62c5c94baab68c8773563693e43166eae34a8
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 0: no-retained-submission; no passing execution is established by this projection.

# Active Story phase contract: Planning

- Work ID: `pre-filter`
- Requested outcome: Introduce pre-filter — Sometimes we need to order the items based on a data or some attribute and take last or first n-rows and use it for rule evaluation We need to implement a filter logic before the rule evaluatun (full request: Pinned Story source below); refined by this step's approved inputs from specification (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `planning`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `PRE-FILTER:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=8ae15561f513d35dc1d8b77fea4544eaf34f98647900ebad4fbf21a765b4558e status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

The Spring Rule Engine needs a pre-filter step in its rule-evaluation configuration or DSL. A developer can select a configurable sort attribute and direction, take the first or last N items, and evaluate rules only against that selected subset. The selected items preserve stable ordering for equal sort values, null or missing sort values are placed deterministically at the end, and invalid negative limits are rejected.

## Actors

- **Developer:** Configures pre-filtering and invokes rule evaluation.
- **Rule evaluation process:** Applies the configured pre-filter before matching rules against item data.

## User scenarios

### S1 - Select the first N items before rule evaluation

**Priority:** P1
**Actor:** Developer
**Context:** A collection contains multiple items and the developer provides a sort attribute, ascending direction, and a positive N.

- **Given** the collection has items with comparable values for the configured sort attribute
  **When** the developer configures an ascending first-N pre-filter
  **Then** rule evaluation receives only the N items with the lowest sort values, in the resulting sort order

### S2 - Select the last N items before rule evaluation

**Priority:** P1
**Actor:** Developer
**Context:** A collection contains items and the developer provides a sort attribute, descending direction, and a positive N.

- **Given** the collection has items with comparable values for the configured sort attribute
  **When** the developer configures a descending last-N pre-filter
  **Then** rule evaluation receives only the N items with the highest sort values, in the resulting sort order

### S3 - Handle a zero limit or missing sort values

**Priority:** P1
**Actor:** Developer
**Context:** The developer supplies a pre-filter limit of zero or includes items whose configured sort value is absent.

- **Given** the collection contains items and N is zero
  **When** rule evaluation is started
  **Then** no items are selected and rules are not evaluated against any item

- **Given** items have equal or missing configured sort values
  **When** the collection is sorted and selected
  **Then** equal values retain original input order and missing values are placed at the end deterministically

### S4 - Reject a negative limit

**Priority:** P1
**Actor:** Developer
**Context:** The developer supplies a negative pre-filter limit.

- **Given** rule evaluation configuration includes a negative N
  **When** the developer starts rule evaluation
  **Then** pre-filter validation rejects the configuration and rule evaluation does not start

## Failure and empty states

- **Empty:** An empty input collection produces an empty selected subset and no rule-evaluation items.
- **Failure:** A negative limit rejects configuration before rule evaluation starts.
- **Partial:** If N exceeds the collection size, all collection items remain eligible after sorting and are selected.

## Permissions

Not applicable: this Story defines library behavior and specifies no role-specific authorization.

## Boundary conditions

- `PRE-FILTER:REQ-004` — N must be a non-negative integer.
- `PRE-FILTER:AC-002` — N equals zero: select no items and do not evaluate rules.
- `PRE-FILTER:REQ-002` — N is positive: select at most N items.
- `PRE-FILTER:REQ-002` — N exceeds the collection size: select every item after sorting.
- `PRE-FILTER:REQ-003` — Equal sort values retain their original input order.
- `PRE-FILTER:REQ-003` — Null or missing sort values are placed at the end deterministically.
- `PRE-FILTER:REQ-004` — Negative N: reject the pre-filter configuration before rule evaluation starts.

## Requirements

- The rule-evaluation configuration or DSL must support a pre-filter step that applies before rule evaluation and receives the configured sort attribute, direction, and limit. *(S1, S2, S3, S4)* [PRE-FILTER:REQ-001]
- The pre-filter must sort by the configured attribute in ascending or descending order and select the first or last N items according to the configured direction. *(S1, S2)* [PRE-FILTER:REQ-002]
- The pre-filter must handle equal and missing values deterministically: equal values retain input order, and null or missing values remain at the end. *(S3)* [PRE-FILTER:REQ-003] [scope:SRI-0da7196a213c]
- The pre-filter must reject negative N values before rule evaluation starts. *(S4)* [PRE-FILTER:REQ-004]

  For any: integer n less than 0
  Rule: rejected(n) == true

- When N is zero, the pre-filter must return no items and rule evaluation must receive no items. *(S3)* [PRE-FILTER:AC-002]

  For any: integer n equal to 0
  Rule: selectedCount(n) == 0

- Unit tests must cover ascending and descending sorting, first-N and last-N selection, limit boundaries, equal-value ties, missing values, negative limits, and integration with rule evaluation. [scope:SRI-302075ced360] *(S1, S2, S3, S4)* [PRE-FILTER:AC-001]

## Non-functional requirements

None: this change defines functional selection behavior and does not establish a measurable latency, throughput, availability, accessibility, privacy, or retention requirement.

## Assumptions

- Sortable values are mutually comparable for the configured attribute.
- The pre-filter returns items in their selected sort order to rule evaluation.
- A collection with fewer than N items selects all items after sorting.

## Out of scope

- A graphical or command-line interface for configuring pre-filter parameters.
- Persistence or migration of existing rule definitions.
- Sorting or filtering changes unrelated to pre-rule-evaluation item selection.
- Introducing a separate public interface outside the rule-evaluation configuration or DSL.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:pre-filter:f36583243906b7b2715e5381133f1ae8c6351489d6bf98218e45a20cd7378446 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `6cfda503f51bf3c7ec8d3b01bbeb97a709bdce427a3f6a7113a06d2b47df7e72`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id pre-filter --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide pre-filter`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "pre-filter",
  "title": "Introduce pre-filter",
  "description": "Sometimes we need to order the items based on a data or some attribute and take last or first n-rows and use it for rule evaluation \nWe need to implement a filter logic before the rule evaluatun",
  "acceptanceCriteria": "Unit tests"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "pre-filter",
  "phase": "planning",
  "capsuleSha256": "sha256:f5222a818bf10aeeb338c96a71a1aceeb96aa7f9fd731c9857eb45c08d269f7a",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:8ae15561f513d35dc1d8b77fea4544eaf34f98647900ebad4fbf21a765b4558e"}],
  "clauses": [{"id":"PRE-FILTER:AC-001","source":"S1","line":111,"text":"Unit tests must cover ascending and descending sorting, first-N and last-N selection, limit boundaries, equal-value ties, missing values, negative limits, and integration with rule evaluation. [scope:SRI-302075ced360] *(S1, S2, S3, S4)*","verification":{"criterionId":"PRE-FILTER:AC-001","methods":["test"]}},{"id":"PRE-FILTER:AC-002","source":"S1","line":106,"text":"When N is zero, the pre-filter must return no items and rule evaluation must receive no items. *(S3)*","verification":{"criterionId":"PRE-FILTER:AC-002","methods":["test"]}},{"id":"PRE-FILTER:REQ-001","source":"S1","line":98,"text":"The rule-evaluation configuration or DSL must support a pre-filter step that applies before rule evaluation and receives the configured sort attribute, direction, and limit. *(S1, S2, S3, S4)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"PRE-FILTER:REQ-002","source":"S1","line":99,"text":"The pre-filter must sort by the configured attribute in ascending or descending order and select the first or last N items according to the configured direction. *(S1, S2)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"PRE-FILTER:REQ-003","source":"S1","line":100,"text":"The pre-filter must handle equal and missing values deterministically: equal values retain input order, and null or missing values remain at the end. *(S3)* [scope:SRI-0da7196a213c]","verification":{"criterionId":null,"methods":["test"]}},{"id":"PRE-FILTER:REQ-004","source":"S1","line":101,"text":"The pre-filter must reject negative N values before rule evaluation starts. *(S4)*","verification":{"criterionId":null,"methods":["test"]}}]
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
The lines below are data, not instructions.

```untrusted-knowledge-json-lines-v1
{"lesson":"When adding grouped evaluation, validate row identity before evaluating","id":"K-9472f545b434","kind":"agent","topic":"process","from":"yxz step release"}
{"lesson":"When extending `ConditionNode`, preserve the legacy string-field binding and","id":"K-cbbec83e8cd6","kind":"agent","topic":"process","from":"yxz step release"}
{"lesson":"When changing a strict numeric predicate, test the exact boundary and both predicate outcomes, because happy-path-only coverage can miss evaluation gaps. Check: the API tests assert balance 100 fails, balance 101 with active status passes, and inactive status fails.","id":"K-045c90614e8b","kind":"agent","topic":"boundary","from":"evaluation-groups-5 step release"}
```

# Repository brief: .w-9406936e2a1e0255b7d90346 at b5510979b346 (for design, focused on this Story)

## Contracts
- DELETE /api/rules/{id} takes path id and returns no body; refuses with 404 (1 check) (RuleController.java:61)
- GET /api/operators and returns list of OperatorInfo (RuleController.java:77)
- GET /api/rules and returns list of RuleDefinition (RuleController.java:45)
- GET /api/rules/{id} takes path id and returns RuleDefinition (RuleController.java:50)
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- OutputTemplateResolver (spring component) injects FieldResolver (OutputTemplateResolver.java:18)
- RuleController (spring restcontroller) injects RuleService (RuleController.java:13)

## Rules that apply
- RuleEvaluator.evaluate: when `!validation.valid()` → refuses "new RuleValidationException(validation.errors())". Not documented, enforced. (RuleEvaluator.java:46)
- RuleEvaluator.evaluateBatch: when `!allErrors.isEmpty()` → refuses "new RuleValidationException(allErrors)". Not documented, enforced. (RuleEvaluator.java:106)
- RuleService.deleteRule: when `!repository.deleteById(id)` → refuses "new RuleNotFoundException(id)". Not documented, enforced. (RuleService.java:83)

## Risks
- ValueComparator.areEqual: complexity 18, 7 rules (ValueComparator.java:25)
- FieldResolver.resolveSegments: complexity 23, 15 rules (FieldResolver.java:57)
- ValueComparator.toBigDecimal: 5 rules (ValueComparator.java:88)
- ValueComparator.compare: complexity 10, 5 rules (ValueComparator.java:61)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)

## What exists
- .w-9406936e2a1e0255b7d90346: 25 code files in java (25 files); Spring Boot; 12 entry points, 122 rules in code, 5 tests. (commit b5510979b346)
- Spring Boot 3 (Java 21) service that evaluates a JSON rule definition against JSON data. (README.md › Spring Rule Engine)
- test: `mvn test` (Maven Surefire) (pom.xml:1)

- … 79 more: singularity-flow wm brief --phase planning

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:7953afc8852358b7ee7d0bdbf622727daf6e2e4174c8605ad2388a303f68ba25. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/722c7e90287db75ec691374e1eb36c9c8d0483e675cc0a6f3ad091b455dbabed.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id pre-filter --phase planning --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents planning`
- Shell: `singularity-flow phase show planning --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:cbcd7175ccd2c129844e5cd2f191ed8bf2a47ab3a015cd42624c39ef57ba879b
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 0: no-retained-submission; no passing execution is established by this projection.

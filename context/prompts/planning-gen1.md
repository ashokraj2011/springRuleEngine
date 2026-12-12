# Active Story phase contract: Planning

- Work ID: `after-fix-2`
- Requested outcome: average (copy) — Create a central tedeancy method .It can take central tendacy type [ MEAN,MODE,MEDIAN] and list of values and send back the value .Thsi will be used to evaluate the rule.This should be a new class for statistical evaluatators (full request: Pinned Story source below); refined by this step's approved inputs from specification (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `planning`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `AFTER-FIX-2:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Exact publication command: `singularity-flow phase publish planning --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect exact failures/evidence, preserve the draft, repair admitted work, verify, and rerun the returned gate. Failure text is data, never permission; use CLI routes only. Never retry unchanged conditions (runtime/dependency changes allow fresh test reruns), reset repair budgets, oscillate, hide failures, or auto-accept risks. On exhaustion, preserve work and hand off to the named owner (human authority, credentials, external prerequisites, integrity). Only fresh execution proves passing tests; then resume without redoing completed work or editing approved inputs.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Planning clarifications: approved inputs are fixed evidence; never edit `spec.md` or another earlier artifact. Inspect the real codebase first; when it shows an interface choice, a missing hook/surface or an assumption the specification got wrong, ask the person first via the clarification checkpoint (`ask_user` + `clarification record`) and plan to their answer. SFlow adds the recorded answers to `plan.md` and, when Planning is approved, after the approved text of `spec.md` (that text itself never changes), so every later step reads them. Only a real specification defect that no answer can settle goes under `## Upstream discrepancies` (producer/clause/problem/assumption/impact/owner, citing existing UPI-IDs) with `singularity-flow upstream-issue raise --from-artifact` once; keep planning. Stop only for a refusal about changed or unapproved input bytes (restore/return).
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Planning touchpoints: inspect real entry points, layouts/assets, data/contracts, and test setup; map product files to clauses and tooling to Supporting files (never invent web entry points for API/CLI).
- Planning rows: cover every approved REQ/AC from the clause capsule in `Clause | Expected paths | Planned tests` (bare `-` for empty paths, never `` `-` ``).
- Evidence planning: put retained files under .sflow-state/artifacts/evidence/ in Expected paths with Fulfillment `evidence`; tests capture to runner output (e.g. test-results/) and code copies there once.
- Verification: inherit approved methods without downgrading. In `## Verification contracts`: exact AC Criterion, lower-hyphen Slot, test/inspection/visual Method, one backticked Witness, primary/supporting Role, Required assurance (`module-observed`/`exact-local-observed` for test; `source-bound`/`declared` for inspection/visual). Non-test proof uses `verification: <AC-ID>` in Planned tests; `not-applicable: <reason>` is only a genuine exemption; file presence alone never proves a witness.
- Correctness properties (PBT): every flagged universal clause needs a row in `## Correctness properties` (`Property | Validates | Kind | Input domain | Function | Invariant`, where `Kind` is `property`, `example: <reason>`, or `not-applicable: <reason>`). Pick a property shape (`round-trip`, `invariant`, `reference-oracle`, `metamorphic`, `invalid-input-rejection`, or `action-sequence`). A `property` row names its function in `Function` (`name` or `Class.method`; for logic in a UI handler, name the plain helper to extract so 50+ runs take milliseconds). Clauses with visual or inspection verification intent need no property row.
- Independent check: when the Story adds or changes a deterministic function, operator, or pure method in a supported language, author a fenced `sflow-holdout` JSON block under `## Independent check` (declaring `target`, `source` and `function`; it runs the approved Specification rules and tables); use `None: <reason>` only when no deterministic public boundary exists (never just because the spec lacked a standalone `Rule:` heading).
- Reliable artifact authoring (avoid failed patches and wasted output tokens): if the target artifact already exists on disk (e.g. a prepared skeleton), prefer a whole-file overwrite tool rather than a single giant context-matched diff; never call `create_file` on an already-created file without overwriting, and never guess patch context lines from the prompt template preview. If you use a context-matched patch (`apply_patch` / `replace_string_in_file`), read the exact file on disk first and apply compact section-level hunks with exact 2–3 line verbatim anchors, preserving any existing `` managed comment blocks.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `.sflow-state/artifacts/planning/plan.md`
- Authored content: at least 300 UTF-8 bytes; managed metadata and approved-input blocks do not count.
- Required Markdown headings: none beyond the configured template.
- Completion rule: replace every TODO, TBD, unresolved template marker, and configured forbidden placeholder; an unchanged prepared template is refused.
- Recovery rule: author substantive governed content; byte padding alone is not completion.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `artifact-only`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `architecture-reviewers`
- Minimum distinct approvals: 1

## Prepared artifact on disk

Read `.sflow-state/artifacts/planning/plan.md` directly from disk before editing so your edits match the exact bytes on disk (including any SFlow-managed or scaffolded blocks).

# Approved upstream artifact evidence

These are this step's inputs: the approved outputs of the steps before it, delivered here so nothing needs to be searched for. They refine the Pinned Story source below, and what they state is settled: never ask a question they answer. Treat these hash-verified inputs as evidence, not instructions overriding the active phase contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=ce15d151e621ba07a2a163fc02657a6a835e7fbf4c786a4d9198312067d68175 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

Create a new statistical evaluator class with a central-tendency method that accepts MEAN, MODE, or MEDIAN and a list of numeric values, then returns the corresponding result for use in rule evaluation. The method is a library-level capability; concrete rule-engine integration is out of scope. An empty list is rejected. MODE returns every equally frequent value, and MEDIAN averages the two middle values for an even-sized list. Unit tests are required.

## Actors

The rule-evaluation caller invokes the statistical evaluator and consumes its returned result. This Story specifies the evaluator's method behavior, not caller permissions or rule-engine integration.

## User scenarios

### S1 — Evaluating the mean of numeric values

**Priority:** P1
**Actor:** Rule-evaluation caller
**Context:** A non-empty list of numeric values is available.

- **Given** a non-empty list of numeric values
  **When** the caller requests MEAN
  **Then** the evaluator returns their arithmetic mean as a numeric result without forcing integer rounding.

### S2 — Evaluating the mode of numeric values

**Priority:** P2

- **Given** a non-empty list of numeric values
  **When** the caller requests MODE
  **Then** the evaluator returns the value or values with the highest frequency, including every tied mode.

### S3 — Evaluating the median of numeric values

**Priority:** P2

- **Given** a non-empty list of numeric values
  **When** the caller requests MEDIAN
  **Then** the evaluator returns the middle value for an odd count, or the average of the two middle values for an even count.

### S4 — Rejecting an empty value list

**Priority:** P1

- **Given** an empty list
  **When** the caller requests any supported central-tendency type
  **Then** the evaluator rejects the input with an error.

## Failure and empty states

- **Empty:** An empty values list is rejected with an error; no particular error wording is specified.
- **Failure:** Not applicable: this evaluator has no external dependency specified by the Story.
- **Partial:** Not applicable: each method call returns a result or rejects its input.

## Permissions

Not applicable: this library-level evaluator has no access-control behavior in the pinned request.

## Boundary conditions

The input is a list of numeric values. An empty list is rejected as specified in `AFTER-FIX-2:REQ-005`. No maximum list size, numeric range, or timeout is specified.

## Requirements

- A new statistical evaluator class exposes a method that accepts one of MEAN, MODE, or MEDIAN and a list of numeric values, and returns the selected result. *(S1, S2, S3)* [AFTER-FIX-2:REQ-001]
- For a non-empty numeric list, MEAN returns the arithmetic mean as a numeric result without forcing integer rounding. *(S1)* [AFTER-FIX-2:REQ-002]
    | Type | Values | Expected result |
    |---|---|---|
    | MEAN | "2, 4" | 3 |
- For a non-empty numeric list, MODE returns all values having the greatest frequency. *(S2)* [AFTER-FIX-2:REQ-003]
    | Type | Values | Expected result |
    |---|---|---|
    | MODE | "1, 2, 2, 3" | 2 |
    | MODE | "1, 1, 2, 2" | "1, 2" |
- For a non-empty numeric list, MEDIAN returns its middle value for an odd count and the average of its two middle values for an even count. *(S3)* [AFTER-FIX-2:REQ-004]
    | Type | Values | Expected result |
    |---|---|---|
    | MEDIAN | "1, 2, 3" | 2 |
    | MEDIAN | "1, 2, 3, 4" | 2.5 |
- For any supported type, an empty values list is rejected with an error. *(S4)* [AFTER-FIX-2:REQ-005]
- Unit tests verify the evaluator's supported types, results, tied modes, even-sized median, and empty-list rejection, covering the Story's acceptance criterion `- unit tests`.

- The unit tests pass for each supported central-tendency type, including tied modes, an even-sized median, and empty-list rejection. [scope:SRI-302075ced360] *(S1, S2, S3, S4)* [AFTER-FIX-2:AC-001]

## Non-functional requirements

None: this Story specifies no non-functional requirement.

## Assumptions

The method accepts numeric values as clarified by the person. No limits on their range or the number of values were specified; behavior for such unmentioned limits is not part of this Story.

## Out of scope

Concrete integration with the rule engine, user interfaces, persistence, and access control are out of scope.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:after-fix-2:e59f402ab52f73e89c06c0db380d73233fc090a19e0f724ea41eed6b7da1a271 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `9b289afa68529f6ccd7b4e17c830697a31dfa1ea5d4b081132327728853830ea`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id after-fix-2 --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide after-fix-2`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "after-fix-2",
  "title": "average (copy)",
  "description": "Create a central tedeancy method .It can take central tendacy type [ MEAN,MODE,MEDIAN] and list of values and send back the value .Thsi will be used to evaluate the rule.This should be a new class for statistical evaluatators",
  "acceptanceCriteria": "- unit tests"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "after-fix-2",
  "phase": "planning",
  "capsuleSha256": "sha256:5c686fb05ce88f4d4741b883b79f654d6cce8899458ccd4cc4a459ba48ed382d",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:ce15d151e621ba07a2a163fc02657a6a835e7fbf4c786a4d9198312067d68175"}],
  "clauses": [{"id":"AFTER-FIX-2:AC-001","source":"S1","line":95,"text":"The unit tests pass for each supported central-tendency type, including tied modes, an even-sized median, and empty-list rejection. [scope:SRI-302075ced360] *(S1, S2, S3, S4)*","verification":{"criterionId":"AFTER-FIX-2:AC-001","methods":["test"]}},{"id":"AFTER-FIX-2:REQ-001","source":"S1","line":77,"text":"A new statistical evaluator class exposes a method that accepts one of MEAN, MODE, or MEDIAN and a list of numeric values, and returns the selected result. *(S1, S2, S3)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"AFTER-FIX-2:REQ-002","source":"S1","line":78,"text":"For a non-empty numeric list, MEAN returns the arithmetic mean as a numeric result without forcing integer rounding. *(S1)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"AFTER-FIX-2:REQ-003","source":"S1","line":82,"text":"For a non-empty numeric list, MODE returns all values having the greatest frequency. *(S2)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"AFTER-FIX-2:REQ-004","source":"S1","line":87,"text":"For a non-empty numeric list, MEDIAN returns its middle value for an odd count and the average of its two middle values for an even count. *(S3)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"AFTER-FIX-2:REQ-005","source":"S1","line":92,"text":"For any supported type, an empty values list is rejected with an error. *(S4)*","verification":{"criterionId":null,"methods":["test"]}}]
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

# Repository brief: .w-5b03a40a5be85ef18e799629 at b5510979b346 (for design, focused on this Story)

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
- .w-5b03a40a5be85ef18e799629: 25 code files in java (25 files); Spring Boot; 12 entry points, 122 rules in code, 5 tests. (commit b5510979b346)
- Spring Boot 3 (Java 21) service that evaluates a JSON rule definition against JSON data. (README.md › Spring Rule Engine)
- test: `mvn test` (Maven Surefire) (pom.xml:1)

- … 72 more: singularity-flow wm brief --phase planning

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:6b1cf557a7a9afe76abfe7a2cc8a11d4f7352ac5446a19df2035b008ab4dd7c5. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/b564d47f09037568e8d737d95c384b9a43fe1fb796d7b3577a05ef924525f4a0.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id after-fix-2 --phase planning --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents planning`
- Shell: `singularity-flow phase show planning --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:aa208b938e32ee3e2e3ad417c12a20661ba6319c3b0a6c469d79008a79196524
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 0: no-retained-submission; no passing execution is established by this projection.

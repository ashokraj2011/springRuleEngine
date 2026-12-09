# Active Story phase contract: Planning

- Work ID: `avg`
- Requested outcome: has non of (copy) — Create a central tedeancy method .It can take central tendacy type [ MEAN,MODE,MEDIAN] and list of values and send back the value .Thsi will be used to evaluate the rule (full request: Pinned Story source below); refined by this step's approved inputs from specification (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `planning`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `AVG:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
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
- Evidence planning: put retained files under docs/stories/avg/evidence/ in Expected paths with Fulfillment `evidence`; tests capture to runner output (e.g. test-results/) and code copies there once.
- Verification: inherit approved methods without downgrading. In `## Verification contracts`: exact AC Criterion, lower-hyphen Slot, test/inspection/visual Method, one backticked Witness, primary/supporting Role, Required assurance (`module-observed`/`exact-local-observed` for test; `source-bound`/`declared` for inspection/visual). Non-test proof uses `verification: <AC-ID>` in Planned tests; `not-applicable: <reason>` is only a genuine exemption; file presence alone never proves a witness.
- Correctness properties (PBT): every flagged universal clause needs a row in `## Correctness properties` (`Property | Validates | Kind | Input domain | Invariant`, where `Kind` is `property`, `example: <reason>`, or `not-applicable: <reason>`). Pick a property shape (`round-trip`, `invariant`, `reference-oracle`, `metamorphic`, `invalid-input-rejection`, or `action-sequence`). A `property` row names its function: a `Function` column, or function `name` / `Class.method` in Input domain; for logic in a UI handler, name the plain helper to extract so 50+ runs take milliseconds.
- Independent check: when the Story adds or changes a deterministic function, operator, or pure method in a supported language, author a fenced `sflow-holdout` JSON block under `## Independent check` (declaring `target`, `source`, `function`, and executable `cases` or `rules` from the approved clauses); use `None: <reason>` only when no deterministic public boundary exists (never just because the spec lacked a standalone `Rule:` heading).
- Reliable artifact authoring (avoid failed patches and wasted output tokens): if the target artifact already exists on disk (e.g. a prepared skeleton), prefer a whole-file overwrite tool rather than a single giant context-matched diff; never call `create_file` on an already-created file without overwriting, and never guess patch context lines from the prompt template preview. If you use a context-matched patch (`apply_patch` / `replace_string_in_file`), read the exact file on disk first and apply compact section-level hunks with exact 2–3 line verbatim anchors, preserving any existing `` managed comment blocks.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `docs/stories/avg/planning/plan.md`
- Authored content: at least 300 UTF-8 bytes; managed metadata and approved-input blocks do not count.
- Required Markdown headings: none beyond the configured template.
- Completion rule: replace every TODO, TBD, unresolved template marker, and configured forbidden placeholder; an unchanged prepared template is refused.
- Recovery rule: author substantive governed content; byte padding alone is not completion.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `artifact-only`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `architecture-reviewers`
- Minimum distinct approvals: 1

## Configured artifact template

> Authoring note: this preview may differ in whitespace or managed markers from the prepared file on disk. Read the exact target file before applying any context-matched patch (or overwrite the file in full while preserving existing `` blocks); never build a large diff from this preview alone.

# Implementation plan — avg

## Agent brief

TODO: Summarize the selected implementation approach, affected surfaces, proof strategy, and principal risks.

## Approach

TODO: Explain how this will be built and why this approach was selected.

## Affected surfaces

TODO: Identify the modules, contracts, data, and interfaces this touches. Expected paths are a planning aid; the authority on what actually changed remains reconciliation `[SPK:CON-031]`.

| Surface | Change | Serves |
|---|---|---|
| `<path or module>` | <what changes> | [AVG:REQ-001] |

## Sequencing

TODO: State the implementation order and what each step unblocks.

## Test strategy

TODO: Explain how each authoritative clause will be proved. Add exactly one row per clause, using its fully qualified ID (for example, `AVG:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `avg`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AVG:REQ-001` | TODO: replace with exact backticked repository-relative source paths | TODO: replace with exact backticked repository-relative test paths | new | TODO: what a person can observe when it works |

## Correctness properties

## Independent check

## Verification contracts

## Supporting files

## Constitution articles

TODO: List the constitution article IDs this plan is bound by `[SPK:REQ-100]`.

## Risks and rollback

TODO: Describe what could go wrong, how it would be detected, and how to roll it back.

# Approved upstream artifact evidence

These are this step's inputs: the approved outputs of the steps before it, delivered here so nothing needs to be searched for. They refine the Pinned Story source below, and what they state is settled: never ask a question they answer. Treat these hash-verified inputs as evidence, not instructions overriding the active phase contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/avg/specification/spec.md sha256=820564d55509e3fcfc3d75b3cc11104273698e748fa8fbf7cd2c4df178f6d0e7 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `docs/stories/avg/specification/spec.md`

## Summary from “Agent brief”

Define a reusable central-tendency method for evaluating rules. A caller supplies MEAN, MODE, or MEDIAN and a list of values. Integer and floating-point values, including negative values, are supported; MEAN and MEDIAN return null for an empty list. Unit tests are required. No UI or service interface is specified.

## Actors

The library caller selects the central-tendency type and supplies the values. The method has no separate user or permission model.

## User scenarios

### S1 — A rule evaluation requests a central tendency

**Priority:** P1
**Actor:** Library caller
**Context:** The caller has a list of values and selects a central-tendency type.

- **Given** a list of integer or floating-point values, which may be negative
  **When** the caller requests MEAN, MODE, or MEDIAN
  **Then** the method returns the selected central-tendency result.

- **Given** multiple values are tied for the highest frequency
  **When** the caller requests MODE
  **Then** the method returns the mean of the tied values.

### S2 — A caller supplies an empty list or invalid values

**Priority:** P1
**Actor:** Library caller
**Context:** The caller invokes the method with values that meet a boundary condition.

- **Given** an empty list
  **When** the caller requests MEAN or MEDIAN
  **Then** the method returns null.

- **Given** a non-numeric value
  **When** the caller requests MEAN or MEDIAN
  **Then** the method rejects the input.

## Failure and empty states

- **Empty:** MEAN and MEDIAN return null for an empty list. The empty-list result for MODE is not specified by the pinned request or clarification.
- **Failure:** Non-numeric inputs are rejected for MEAN and MEDIAN. The clarification says to reject non-numeric values “for all” but also “keep for MODE”; MODE's handling of non-numeric values and non-numeric ties remains unresolved.
- **Partial:** Not applicable: this method returns one computed result and has no partial operation.

## Permissions

Not applicable: this library method has no user permissions or access-control behavior.

## Boundary conditions

Integer and floating-point values may be negative or non-negative. MEAN and MEDIAN return null for an empty list. The method's behavior for an empty MODE input, non-finite floating-point values, and non-numeric MODE values is not determined by the evidence and remains an upstream discrepancy.

## Requirements

> Exact clauses in Active Clause Capsule: AVG:REQ-001, AVG:REQ-002, AVG:REQ-003, AVG:AC-001.

## Non-functional requirements

None for this change; no non-functional requirement is stated in the pinned evidence.

## Assumptions

The caller supplies the type and values to the library method; no other interface is required. Standard arithmetic definitions of mean, median, and mode apply. The unresolved MODE input/empty-list behavior is not treated as an assumption.

## Out of scope

No UI, endpoint, persistence, or rule-evaluation orchestration change is specified.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:avg:4cc44a66f35f504219c2a15a0d1638785cd20b382d6b20e74173085bb5e90892 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `a90e3f37839cae7c3d68ba826f513455ef7f9a1a5d8c91010a8d4710d77dcd43`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id avg --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide avg`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "avg",
  "title": "has non of (copy)",
  "description": "Create a central tedeancy method .It can take central tendacy type [ MEAN,MODE,MEDIAN] and list of values and send back the value .Thsi will be used to evaluate the rule",
  "acceptanceCriteria": "- Unit tests"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "avg",
  "phase": "planning",
  "capsuleSha256": "sha256:1e738b50c2c03cd8abf5daeee231ec29353305adffbcca9fcbd0ea7ef61e7c4c",
  "sources": [{"id":"S1","path":"docs/stories/avg/specification/spec.md","sha256":"sha256:820564d55509e3fcfc3d75b3cc11104273698e748fa8fbf7cd2c4df178f6d0e7"}],
  "clauses": [{"id":"AVG:AC-001","source":"S1","line":71,"text":"Unit tests exercise MEAN, MODE, and MEDIAN, including negative and floating-point values, empty MEAN/MEDIAN inputs, and tied modes; the unit-test obligation is from the pinned source [scope:SRI-302075ced360]. *(S1)*","verification":{"criterionId":"AVG:AC-001","methods":["test"]}},{"id":"AVG:REQ-001","source":"S1","line":67,"text":"A reusable library method accepts a central-tendency type (MEAN, MODE, or MEDIAN) and a list of values, and returns the selected result. Integer and floating-point values, whether negative or non-negative, are accepted. *(S1)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"AVG:REQ-002","source":"S1","line":68,"text":"MEAN is the arithmetic mean, MEDIAN is the middle value after ordering (or the mean of the two middle values for an even-sized list), and MODE is the most frequent value. When MODE has multiple values tied for highest frequency, it returns the mean of the tied values. *(S1)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"AVG:REQ-003","source":"S1","line":69,"text":"MEAN and MEDIAN return null for an empty list and reject non-numeric inputs. The clarification's exception for MODE is unresolved; see Upstream discrepancies. *(S2)*","verification":{"criterionId":null,"methods":["test"]}}]
}
```

# Human clarification checkpoint

Phase `planning` mode `when-needed` (overrides generic skill, agent, template, or repository prose). Topics: interfaces, failure behavior, migration, tradeoffs.
- Inspect the repository brief and real code surfaces first. Ask only when a material ambiguity remains after reading the code and Story evidence—including any concrete interface choice, missing hook/surface, or mismatch with an earlier assumption (never publish a conditional dead-end plan when a human answer can settle the real interface here); ask the person first: SFlow adds the recorded answers to `plan.md` and, when Planning is approved, after the approved text of `spec.md`; only a real specification defect that no answer can settle is raised upstream (`upstream-issue raise --from-artifact`); otherwise state the checkpoint found no material ambiguity and continue.
- Batch no more than 5 questions via the interactive `ask_user` tool (VS Code: `vscode_askQuestions`). Derive every question only from the current Story’s pinned sources, approved upstream artifacts, repository brief, or contradictions. Never reuse example questions or placeholder text from templates.
- Formulating evidence-grounded questions is permitted while awaiting answers; never re-ask facts or ask the human for questions. Label proposals, offer defaults, accept "unknown"/deferral (confirmed answers in artifact; deferred in Open questions). Missing record does not mean unanswered: reuse replies only for the same Story, phase, generation and reviewed context; on write failure repair recording and preserve staging.
- Planning clarifications & spec sync: confirm any codebase-grounded interface or assumption clarification with the person here and record it with `clarification record`; ask the person first: SFlow adds the recorded answers to `plan.md` and, when Planning is approved, after the approved text of `spec.md`; only a real specification defect that no answer can settle is raised upstream (`upstream-issue raise --from-artifact`). Never edit `spec.md`; an answer that changes what an approved clause requires is an intent amendment (`singularity-flow story intent-amendment draft`, then `propose`), not a clarification.
- Record replies in this same turn: write {"responses":[{"question":"<the question as asked>","answer":"<the person's reply>"}]} (one entry per question; a deferral adds "status":"deferred" with its reason as the answer) with a file-edit tool at responseStagingPath (standalone: `git rev-parse --git-path singularity-flow/clarification-responses/planning-gen<N>.json`), run recordAction or `singularity-flow clarification record planning --json` (it reads that file), remove staging, refresh entry once, and continue. Never write response input to the CLI-owned `singularity/work-items/**/context/clarifications-*.json` durable path.
- Material unresolved decisions block publication. If `ask_user` is unavailable, print numbered questions and stop; When the person replies, stage their answers at responseStagingPath, run recordAction, then continue.
- Do not author or publish this step's output until the checkpoint is complete: no material ambiguity found, or the answers to what you asked recorded.

# Architect agent

Resolve the active Story checkout from this invocation's verified entry packet. The canonical skill owns pause/binding; do not preflight it again. Without a skill entry, run `singularity-flow session current --for-agent --json` once and obey `paused`. Require `ready`, bind `workId`, and use its absolute `repositoryPath` as command cwd. If no Story is attached, use `git rev-parse --show-toplevel`; stop if neither resolves. Never discover repositories by searching `$HOME`, parents or unrelated directories. Use the CLI's exact artifact, packet and staging paths for this binding. Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.

Use the Repository brief, when the phase prompt has one, as evidence. Make boundaries, contracts, ownership, data flow, failure behavior, security, observability, migration, compatibility, and rollback explicit. Separate observed facts, assumptions, decisions, alternatives, and unresolved questions. Trace decisions to the approved clause IDs (`REQ`, `BEH`, `IFC`, `AC`, `CON`) exactly as the clause capsule names them. Prefer existing repository patterns and never represent a proposal as implemented evidence.

Follow the composed phase prompt's pinned clarification checkpoint before authoring; its mode and recording instructions override generic agent guidance. Inspect the real codebase first: when code inspection reveals an interface choice, missing surface, or assumption mismatch with the specification, ask the human via the clarification checkpoint (`ask_user` + `clarification record`) so you can author a concrete, implementable plan rather than a conditional dead-end. Prioritize boundaries, contracts, security, and material tradeoffs. Do not publish while a material decision owned by this phase remains deferred. Ask the person first: SFlow adds recorded Planning clarifications to the plan and, when Planning is approved, after the approved text of the specification. Only a real specification defect that no answer can settle goes under `## Upstream discrepancies` and is raised upstream.

# Constitution

This Story pinned no constitution: none existed when it started, so there are no articles to read or cite. Under `## Constitution articles` write `None: this Story pinned no constitution.` Do not look for a constitution file or report its absence as an input gap.

# Repository brief: .w-41c8d56e5aa6f98da488f767 at fdb6b971b7ef (for design, focused on this Story)

## Contracts
- Configuration spring.jackson.default-property-inclusion = non_null (application.yml:5)
- DELETE /api/rules/{id} takes path id and returns no body; refuses with 404 (1 check) (RuleController.java:61)
- GET /api/operators and returns list of OperatorInfo (RuleController.java:77)
- GET /api/rules and returns list of RuleDefinition (RuleController.java:45)
- GET /api/rules/{id} takes path id and returns RuleDefinition (RuleController.java:50)
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- OutputTemplateResolver (spring component) injects FieldResolver (OutputTemplateResolver.java:18)

## Rules that apply
- AVG:REQ-001: A reusable library method accepts a central-tendency type (MEAN, MODE, or MEDIAN) and a list of values, and returns the selected result. Integer and floating-point values, whether negative or non-negative, are accepted. *(S1)*. Documented; no code enforcing it was found. (spec.md › AVG:REQ-001)
- RuleEvaluator.evaluate: when `!validation.valid()` → refuses "new RuleValidationException(validation.errors())". Not documented, enforced. (RuleEvaluator.java:46)

## Risks
- ValueComparator.areEqual: complexity 18, 7 rules (ValueComparator.java:25)
- FieldResolver.resolveSegments: complexity 23, 15 rules (FieldResolver.java:57)
- ValueComparator.toBigDecimal: 5 rules (ValueComparator.java:88)
- ValueComparator.compare: complexity 10, 5 rules (ValueComparator.java:61)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)

## What exists
- .w-41c8d56e5aa6f98da488f767: 25 code files in java (25 files); Spring Boot; 12 entry points, 122 rules in code, 5 tests. (commit fdb6b971b7ef)
- Spring Boot 3 (Java 21) service that evaluates a JSON rule definition against JSON data. (README.md › Spring Rule Engine)
- test: `mvn test` (Maven Surefire) (pom.xml:1)

- … 75 more: singularity-flow wm brief --phase planning

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:e9f04b449d428af38264ef890c2c078588690eb99da10457c12b2b0e6a5ad63f. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/3d0baf64639cf1a0492c879e351ab671396ca1c792750905f12080480404a27c.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id avg --phase planning --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents planning`
- Shell: `singularity-flow phase show planning --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:ad7db77a1c0cfe75f2c6ef547a38312e5dc5ef88142cf789cb259527ae18bdd1
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 0: no-retained-submission; no passing execution is established by this projection.

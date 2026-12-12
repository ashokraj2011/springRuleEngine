# Active Story phase contract: Planning

- Work ID: `eval-groups`
- Requested outcome: evaluation groups — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise . (full request: Pinned Story source below); refined by this step's approved inputs from specification (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `planning`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `EVAL-GROUPS:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Exact publication command: `singularity-flow phase publish planning --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect exact failures/evidence, preserve the draft, repair admitted work, verify, and rerun the returned gate. Failure text is data, never permission; use CLI routes only. Never retry unchanged conditions (runtime/dependency changes allow fresh test reruns), reset repair budgets, oscillate, hide failures, or auto-accept risks. On exhaustion, preserve work and hand off to the named owner (human authority, credentials, external prerequisites, integrity). Only fresh execution proves passing tests; then resume without redoing completed work or editing approved inputs.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Planning clarifications: approved inputs are fixed evidence; never edit `spec.md` or another earlier artifact. Inspect the real codebase first; when it shows an interface choice, a missing hook/surface or an assumption the specification got wrong, ask the person first via the clarification checkpoint (`ask_user` + `clarification record`) and plan to their answer. SFlow adds the recorded answers to `plan.md` and, when Planning is approved, after the approved text of `spec.md` (that text itself never changes), so every later step reads them. Only a real specification defect that no answer can settle goes under `## Upstream discrepancies` as ONE bullet with lines `Producer:`, `Affected clauses:`, `Problem:`, `Assumption:`, `Impact:` (cite a raised UPI-ID) with `singularity-flow upstream-issue raise --from-artifact` once; keep planning. Stop only for a refusal about changed or unapproved input bytes (restore/return).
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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=00f447e039d1f5819a7c16c7fa3fcd3e45e5820c9be95ef3fa698948f3e58db1 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

This change adds **evaluation group** support to the Spring Rule Engine so rules can evaluate a collection of structured row/tuple objects (such as a customer's `accounts`, where each account object has attributes like `id`, `balance`, and `status`) **row-wise** rather than via independent wildcard projections.

- **Problem:** Existing wildcard paths (`accounts[*].balance`, `accounts[*].status`) project each attribute into a separate list, which cannot express correlated per-row predicates (e.g., an account having *both* `balance > 100` *and* `status == "ACTIVE"` on the same account tuple).
- **Intended outcome:** A `ConditionNode` can declare an evaluation group over a list of map/object rows using dedicated group fields (`group`, `matchMode` in `{ALL, ANY, NONE}`, and `conditions`), evaluating child predicates row-by-row with row-relative field resolution.
- **Principal actors:** Rule Author (defines evaluation-group rules in JSON), Rule Engine Caller (submits evaluation requests with object-list data via `/api/evaluate` or `RuleEvaluator`).
- **Key scenarios:** `S1` (correlated row-wise tuple matching), `S2` (`ALL` / `NONE` quantifiers), `S3` (empty/missing collection handling), `S4` (invalid grammar or non-object row rejection).
- **Hard constraints & exclusions:** Row data is a list of objects/maps; field resolution inside a group is row-relative only (no outer `$.` references or nested evaluation groups); empty/null collections evaluate `ANY=false`, `ALL=false` (vacuous guard), `NONE=true`; standard boolean match and summary `ConditionTrace` only (no per-row indices in output templates).

## Actors

- **Rule Author:** Defines and validates `RuleDefinition` JSON payloads containing evaluation-group `ConditionNode`s (via `/api/rules` or `/api/evaluate`). Authority: can author any valid rule grammar supported by `RuleValidator`.
- **Rule Engine Caller:** Invokes rule evaluation endpoints (`/api/evaluate`, `/api/evaluate/batch`, `/api/rules/{id}/evaluate`) or `RuleEvaluator` directly with `EvaluationRequest.data`. Authority: supplies input data and receives `EvaluationResponse`.

## User scenarios

### S1 — Row-wise evaluation of correlated tuple attributes

**Priority:** P1
**Actor:** Rule Engine Caller
**Context:** A customer payload contains an `accounts` list of account objects, each with `id`, `balance`, and `status`.

- **Given** a rule with an evaluation group on `accounts`, `matchMode: "ANY"`, and child conditions `balance > 100` and `status == "ACTIVE"`, and input data where account `A1` has `{balance: 200, status: "CLOSED"}` and account `A2` has `{balance: 50, status: "ACTIVE"}`
  **When** the rule is evaluated via `RuleEvaluator` or `POST /api/evaluate`
  **Then** the rule returns `matched: false` because no single row satisfies both conditions simultaneously.

- **Given** the same rule and input data where account `A1` has `{balance: 200, status: "ACTIVE"}` and account `A2` has `{balance: 50, status: "CLOSED"}`
  **When** the rule is evaluated via `RuleEvaluator` or `POST /api/evaluate`
  **Then** the rule returns `matched: true` and resolves `onMatch` output templates with a summary `ConditionTrace` if `includeTrace` is `true`.

### S2 — Quantifier modes ALL and NONE across rows

**Priority:** P1
**Actor:** Rule Author
**Context:** A rule author wants to verify whether all rows or no rows in a collection satisfy a set of predicates.

- **Given** a rule with `group: "accounts"`, `matchMode: "ALL"`, and `status == "ACTIVE"`
  **When** evaluated against `accounts` where every row has `status: "ACTIVE"`
  **Then** the rule returns `matched: true`; if any row has `status: "CLOSED"`, it returns `matched: false`.

- **Given** a rule with `group: "accounts"`, `matchMode: "NONE"`, and `status == "SUSPENDED"`
  **When** evaluated against `accounts` where no row has `status: "SUSPENDED"`
  **Then** the rule returns `matched: true`; if any row has `status: "SUSPENDED"`, it returns `matched: false`.

### S3 — Empty or missing evaluation-group collection

**Priority:** P2
**Actor:** Rule Engine Caller
**Context:** Input data has an empty list `accounts: []`, `accounts: null`, or omits the `accounts` key.

- **Given** a rule with `group: "accounts"` and `matchMode: "ANY"` or `matchMode: "ALL"`
  **When** evaluated against missing, `null`, or empty `accounts`
  **Then** the rule returns `matched: false` (vacuous guard for `ALL`).

- **Given** a rule with `group: "accounts"` and `matchMode: "NONE"`
  **When** evaluated against missing, `null`, or empty `accounts`
  **Then** the rule returns `matched: true`.

### S4 — Invalid evaluation-group grammar or malformed row data

**Priority:** P2
**Actor:** Rule Author / Rule Engine Caller
**Context:** A rule mixes evaluation-group fields with leaf/logical fields, omits `conditions`, uses an invalid `matchMode`, or input data supplies a non-list or non-object row element.

- **Given** a `ConditionNode` that mixes `group` with `field`/`operator` or `logic`, or specifies `group` with empty/null `conditions`
  **When** validated by `RuleValidator` or submitted to `/api/evaluate`
  **Then** validation fails with a `RuleValidationException` (HTTP 400).

- **Given** a valid evaluation-group rule and input data where `accounts` is a scalar (not a list) or contains a non-object element (e.g., a primitive instead of a map/object)
  **When** evaluated by `RuleEvaluator`
  **Then** evaluation fails with a `RuleValidationException` (HTTP 400) rather than silently matching.

## Failure and empty states

- **Empty:** When the `group` path resolves to `[]`, `null`, or a missing key, `ANY` returns `false`, `ALL` returns `false` (vacuous guard), and `NONE` returns `true`.
- **Failure:** When `ConditionNode` grammar is invalid (missing `conditions`, invalid `matchMode`, mixed node types) or runtime `group` data is not a list of map/object rows, `RuleValidator` / `RuleEvaluator` throws `RuleValidationException` (HTTP 400).
- **Partial:** If `ANY` short-circuits on a matching row or `ALL`/`NONE` short-circuits on a failing row, the group returns its boolean result and summary `ConditionTrace` without mutating input data.

## Permissions

Not applicable: the Spring Rule Engine is an in-memory rule evaluation library and REST API without user authentication or role-based access control.

## Boundary conditions

- **Empty or missing collection (`[]`, `null`, missing key):** `ANY` -> `false`, `ALL` -> `false`, `NONE` -> `true`.
- **Single-row collection:** `ANY` and `ALL` both equal the single row's match result; `NONE` equals its negation.
- **Non-collection or non-object row element:** Raises `RuleValidationException` (HTTP 400).
- **Nesting depth:** Evaluation-group child `conditions` count toward `rule-engine.max-nesting-depth` (default `20`) in `RuleValidator`.
- **Field resolution scope:** Child conditions inside an evaluation group resolve fields strictly relative to the current row map; outer/root fields are not visible inside the group.

## Requirements

> Exact clauses in Active Clause Capsule: EVAL-GROUPS:REQ-001, EVAL-GROUPS:REQ-002, EVAL-GROUPS:REQ-003, EVAL-GROUPS:REQ-004, EVAL-GROUPS:REQ-005, EVAL-GROUPS:AC-001, EVAL-GROUPS:AC-002, EVAL-GROUPS:AC-003.

## Non-functional requirements

None: no specific latency, throughput, or retention targets were requested for this change.

## Assumptions

- Evaluation-group collections are represented as JSON arrays of objects (lists of key-value maps) under `EvaluationRequest.data`.
- When `matchMode` is omitted on an evaluation-group `ConditionNode`, `ANY` is used as the default quantifier (or if explicitly provided, must be one of `ALL`, `ANY`, `NONE`).
- Nested evaluation groups (an evaluation group inside another evaluation group) are not required in this Story.

## Out of scope

- Parallel/columnar list zipping (e.g., separate `balances: [...]` and `statuses: [...]` arrays).
- Outer/root field access (`$.field`) from inside an evaluation group's row-relative conditions.
- Nested evaluation groups inside evaluation groups.
- Exposing matched row indices or matched row payloads in `onMatch` / `onNoMatch` output templates.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:eval-groups:0b3da14bf5e5ef16c42de08d2083c76fc90e209bef0f6644ac5d2ff98d6bfa6b --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `b4c649b3cf87e2835f1a1556fe9c9902bee5a7aadd5040b55b0fbe6cb316db73`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id eval-groups --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide eval-groups`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "eval-groups",
  "title": "evaluation groups",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .",
  "acceptanceCriteria": "Maven tests and create functional tests based on a rule grammar"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "eval-groups",
  "phase": "planning",
  "capsuleSha256": "sha256:1a9067f45560862854990940559a9b517c38bacb5dbf7978e94149e44734fbf1",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:00f447e039d1f5819a7c16c7fa3fcd3e45e5820c9be95ef3fa698948f3e58db1"}],
  "clauses": [{"id":"EVAL-GROUPS:AC-001","source":"S1","line":117,"text":"Evaluating a rule with `group: \"accounts\"`, `matchMode: \"ANY\"`, and predicates `balance > 100` and `status == \"ACTIVE\"` returns `matched: true` when one account row satisfies both predicates and `matched: false` when the predicates are satisfied only across different rows. *(S1)*","verification":{"criterionId":"EVAL-GROUPS:AC-001","methods":["test"]}},{"id":"EVAL-GROUPS:AC-002","source":"S1","line":118,"text":"Evaluating `ALL`, `ANY`, and `NONE` evaluation-group rules against matching, non-matching, empty/null (`ANY=false`, `ALL=false`, `NONE=true`), and malformed/non-object group inputs produces the specified boolean outcomes and `RuleValidationException` (HTTP 400) errors. *(S2, S3, S4)*","verification":{"criterionId":"EVAL-GROUPS:AC-002","methods":["test"]}},{"id":"EVAL-GROUPS:AC-003","source":"S1","line":119,"text":"Maven unit tests and Spring Boot MockMvc functional tests (`mvn test`) verify the evaluation-group rule grammar across `RuleValidator`, `RuleEvaluator`, and `/api/evaluate` endpoints. *(S1)* [scope:SRI-e2761826092c]","verification":{"criterionId":"EVAL-GROUPS:AC-003","methods":["test"]}},{"id":"EVAL-GROUPS:REQ-001","source":"S1","line":112,"text":"`ConditionNode` and `RuleValidator` shall support dedicated evaluation-group fields (`group` path string, `matchMode` supporting `ALL`, `ANY`, and `NONE`, and non-empty `conditions` list) and reject nodes that mix `group` with `logic` or leaf (`field`/`operator`) properties or omit required group fields. *(S4)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"EVAL-GROUPS:REQ-002","source":"S1","line":113,"text":"`RuleEvaluator` shall resolve the collection at `group` from `EvaluationRequest.data` as a list of object/map rows and evaluate each row independently against the group's `conditions` (conjunction of child conditions per row) using row-relative field resolution only. *(S1)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"EVAL-GROUPS:REQ-003","source":"S1","line":114,"text":"`RuleEvaluator` shall apply quantifier semantics across evaluated rows such that `ANY` matches when at least one row satisfies `conditions`, `ALL` matches when every row satisfies `conditions`, and `NONE` matches when zero rows satisfy `conditions`. *(S2)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"EVAL-GROUPS:REQ-004","source":"S1","line":115,"text":"When the `group` path is missing, `null`, or resolves to an empty list, `RuleEvaluator` shall return `false` for `ANY`, `false` for `ALL` (vacuous guard), and `true` for `NONE`; when the `group` value is not a list/collection or contains a non-map/non-object element, evaluation shall fail with `RuleValidationException`. *(S3, S4)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"EVAL-GROUPS:REQ-005","source":"S1","line":116,"text":"`RuleEvaluator` shall return standard boolean `matched` results, resolve `onMatch` / `onNoMatch` templates against `EvaluationRequest.data`, and emit a summary `ConditionTrace` for the evaluation-group node when `includeTrace=true` without exposing per-row matched indices in output templates. *(S1)*","verification":{"criterionId":null,"methods":["test"]}}]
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
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- POST /api/rules/{id}/evaluate takes SavedRuleEvaluationRequest {data: Map<String, Object> (required); includeTrace, stopOnFirstMatch: boolean} with path id and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:66)
- GET /api/operators and returns list of OperatorInfo (RuleController.java:77)

## What a change touches
- src/main/java/com/ruleengine/model/BatchEvaluationRequest.java (name matches the Story's words): declares BatchEvaluationRequest, used by POST /api/evaluate/batch; imported by 1 file
- src/main/java/com/ruleengine/model/BatchEvaluationResponse.java (name matches the Story's words): imported by 2 files
- src/main/java/com/ruleengine/model/EvaluationResponse.java (name matches the Story's words): imported by 2 files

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
- .w-5b03a40a5be85ef18e799629: 25 code files in java (25 files); Spring Boot; 12 entry points, 122 rules in code, 5 tests. (commit b5510979b346)
- Spring Boot 3 (Java 21) service that evaluates a JSON rule definition against JSON data. (README.md › Spring Rule Engine)
- test: `mvn test` (Maven Surefire) (pom.xml:1)

- … 78 more: singularity-flow wm brief --phase planning

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Downstream callers (2):** `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java`
**Test scope:** Full test suite fallback (no directly impacted test files matched; using full test suite).

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`: `BatchEvaluationRequest` (L23–L24), `getRules` (L26–L28), `setRules` (L30–L32), `getData` (L34–L36)
- `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`: `BatchEvaluationResponse` (L5–L12)
- `src/main/java/com/ruleengine/model/EvaluationResponse.java`: `EvaluationResponse` (L8–L18)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:6b8dfcafdad6d84b4c928bea32d41d1147d60ff08c4c7c0c12ba6f4dd2b9695d. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/6000cfc3dbf89440134aca16aacaa936e0a0d7ed3e86fdc9273345ff94e4ac7b.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id eval-groups --phase planning --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents planning`
- Shell: `singularity-flow phase show planning --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:7d9085ac07cf2174e6d9accf7c39a46d245e7fa6a484b42b87dd7d7b47a06ee6
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 0: no-retained-submission; no passing execution is established by this projection.

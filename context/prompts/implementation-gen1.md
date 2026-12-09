# Active Story phase contract: Implementation

- Work ID: `has_non_of`
- Requested outcome: has non of — HAS NONE OF operator takes a list of values and checkes aginst another list and send true if none the values exist in other list (full request: Pinned Story source below); refined by this step's approved inputs from specification, planning (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `implementation`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Open a code generation before application edits.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Code completion: preserve existing implementation and tests on resume. Complete the configured implementation summary and Agent brief in one patch (keeping managed blocks), reconcile exact planned source/test paths and traceability, then prepublish. Passing a manual test command does not publish the phase or justify ending with no next action.
- Visual evidence capture: when a criterion requires screenshots or browser verification, write and run one self-contained Playwright script (start/connect, navigate, interact, save every required PNG to its exact authorized path, close) in one shell call instead of interactive click-by-click browser calls or repeated tool searches.
- Property-based tests required by plan (3): No candidate occurrence (HAS_NON_OF:REQ-001; helper: RuleEvaluator.evaluate; domain: Two lists of JSON-compatible values; invariant: Result is `true` iff no candidate is comparator-equal to any expected value.) | Empty and invalid contracts (HAS_NON_OF:REQ-002; helper: RuleEvaluator.evaluate; domain: Empty lists, reordered/duplicated lists, null/non-list expected values; invariant: Empty candidate or expected list returns `true`; invalid expected values are rejected before evaluation.) | Acceptance behavior (HAS_NON_OF:AC-001; helper: RuleEvaluator.evaluate; domain: Two lists of JSON-compatible values, including empty, duplicate, reordered, and invalid expected values; invariant: Unit tests establish matching/non-matching, empty-list, duplicate/order, and invalid-input outcomes for every supported input category.). Target budget: ~200 runs/property. Use a deterministic seeded loop over >= 50 generated inputs (including boundary values 0, -0, 1, -1, Number.MAX_SAFE_INTEGER, empty/unicode strings) and assert the invariant on every iteration. Specification input classes to cover: empty. Point property tests at plain functions (extract pure logic out of UI/screen handlers so 200 runs take milliseconds). Shapes: round-trip (There and back again), invariant (Always or never), reference-oracle (Same answer as a simpler reference), metamorphic (Known change in -> known change out), invalid-input-rejection (Every invalid input refused the same way), action-sequence (Any order of actions). Example skeleton:
```
// @ac:HAS_NON_OF:REQ-001
test('invariant property (200 runs)', () => {
  const samples = [0, 1, -1, 2, -2, 100, -100, 10000, -10000, ...Array.from({ length: 200 }, (_, i) => i - 100)];
  for (const x of samples) {
    const out = evaluate(x); assert.ok(typeof out === 'number' && Number.isFinite(out) && out >= 0, `Invariant failed for ${x}: ${out}`);
  }
});

// @ac:HAS_NON_OF:REQ-002
test('invariant property (200 runs)', () => {
  const samples = [0, 1, -1, 2, -2, 100, -100, 10000, -10000, ...Array.from({ length: 200 }, (_, i) => i - 100)];
  for (const x of samples) {
    const out = evaluate(x); assert.ok(typeof out === 'number' && Number.isFinite(out) && out >= 0, `Invariant failed for ${x}: ${out}`);
  }
});

// @ac:HAS_NON_OF:AC-001
test('invariant property (200 runs)', () => {
  const samples = [0, 1, -1, 2, -2, 100, -100, 10000, -10000, ...Array.from({ length: 200 }, (_, i) => i - 100)];
  for (const x of samples) {
    const out = evaluate(x); assert.ok(typeof out === 'number' && Number.isFinite(out) && out >= 0, `Invariant failed for ${x}: ${out}`);
  }
});
```
- Optional, for the Story's "What this change does" page: in `docs/stories/has_non_of/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `HAS_NON_OF:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Exact publication command: `singularity-flow phase publish implementation --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect exact failures/evidence, preserve the draft, repair admitted work, verify, and rerun the returned gate. Failure text is data, never permission; use CLI routes only. Never retry unchanged conditions (runtime/dependency changes allow fresh test reruns), reset repair budgets, oscillate, hide failures, or auto-accept risks. On exhaustion, preserve work and hand off to the named owner (human authority, credentials, external prerequisites, integrity). Only fresh execution proves passing tests; then resume without redoing completed work or editing approved inputs.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Departures: approved inputs are fixed. What they lack or get wrong (plan row, test, wording, clause) is a departure, not an upstream issue, and never a reason to stop. Record once via `singularity-flow departure record --kind <kind> --reason <why>` (`--clause`, or `--target <step> --file <draft copy>`) and keep coding. Never edit the earlier document. A file you change that no plan row names is no departure: under `## Changes outside the plan` in this step's document, list it in backticks and say why; SFlow takes it up with the step and shows your reason at its approval. Changed/unapproved input refusals use their restore/return route.
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Reliable artifact authoring (avoid failed patches and wasted output tokens): if the target artifact already exists on disk (e.g. a prepared skeleton), prefer a whole-file overwrite tool rather than a single giant context-matched diff; never call `create_file` on an already-created file without overwriting, and never guess patch context lines from the prompt template preview. If you use a context-matched patch (`apply_patch` / `replace_string_in_file`), read the exact file on disk first and apply compact section-level hunks with exact 2–3 line verbatim anchors, preserving any existing `` managed comment blocks.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `docs/stories/has_non_of/implementation/implementation-summary.md`
- Authored content: at least 250 UTF-8 bytes; managed metadata and approved-input blocks do not count.
- Required Markdown headings: none beyond the configured template.
- Completion rule: replace every TODO, TBD, unresolved template marker, and configured forbidden placeholder; an unchanged prepared template is refused.
- Recovery rule: author substantive governed content; byte padding alone is not completion.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `source-and-artifact`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `engineering-reviewers`
- Minimum distinct approvals: 1

## Configured artifact template

> Authoring note: this preview may differ in whitespace or managed markers from the prepared file on disk. Read the exact target file before applying any context-matched patch (or overwrite the file in full while preserving existing `` blocks); never build a large diff from this preview alone.

# has_non_of — Implementation Summary

## Agent brief

TODO: Write the Agent brief here as visible text; text inside the comment above is not read.

## Changed components and decisions

TODO: List what changed, why, and the decisions made.

## Tests and operational notes

TODO: Name the tests added or changed, and any operational notes.

## Learnings to carry forward

None.

# Approved upstream artifact evidence

These are this step's inputs: the approved outputs of the steps before it, delivered here so nothing needs to be searched for. They refine the Pinned Story source below, and what they state is settled: never ask a question they answer. Treat these hash-verified inputs as evidence, not instructions overriding the active phase contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/has_non_of/specification/spec.md sha256=fa0cb6fae2dbab3167961df5784a171c3f57bf54992569252eb62bdd845afd23 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `docs/stories/has_non_of/specification/spec.md`

## Summary from “Agent brief”

Specify a library/operator function that accepts a candidate list and a comparison list and returns whether none of the candidate values occur in the comparison list. Internal application code is the sole actor and no special permission is required. Normal value equality applies; empty lists follow standard set semantics, invalid or null inputs are rejected using repository-standard validation, and unit tests verify the boolean behavior and edge cases. Ordering and duplicates do not affect the result.

## Actors

**Internal application code:** may invoke the HAS NONE OF operator with two lists and consume its boolean result. No user-facing actor or special authorization is defined for this library operation.

## User scenarios

### S1 — Determine whether no candidate values occur in another list

**Priority:** P1
**Actor:** Internal application code
**Context:** Two lists of values are available and the operator is invoked.

- **Given** a candidate list whose values have no matches in the comparison list
  **When** the operator is invoked
  **Then** it returns `true`.

- **Given** a candidate list with at least one value present in the comparison list
  **When** the operator is invoked
  **Then** it returns `false`.

### S2 — Evaluate empty and invalid inputs

**Priority:** P1
**Actor:** Internal application code
**Context:** The operator receives an empty list or an input outside the accepted list contract.

- **Given** an empty candidate list, or a non-empty candidate list and an empty comparison list
  **When** the operator is invoked
  **Then** it returns `true`.

- **Given** either input is null, missing, or not a list
  **When** the operator is invoked
  **Then** it rejects the input using the repository-standard validation/error behavior.

## Failure and empty states

- **Empty:** An empty candidate list and an empty comparison list are valid; the result is `true`. A non-empty candidate list against an empty comparison list also returns `true`.
- **Failure:** Null, missing, or non-list input is rejected using the repository-standard validation/error behavior.
- **Partial:** Not applicable: the operation returns one boolean and does not produce partial results.

## Permissions

Not applicable: this is an internal library/operator operation with no user-facing permissions or authorization boundary.

## Boundary conditions

Both inputs must be lists; null, missing, and non-list values are rejected. Lists may be empty. The candidate list is `true` when it contains no value occurring in the comparison list, including when the comparison list is empty. Duplicate values and list ordering do not change the boolean result. No size, timeout, or other limit is specified by the Story.

## Requirements

> Exact clauses in Active Clause Capsule: HAS_NON_OF:REQ-001, HAS_NON_OF:REQ-002, HAS_NON_OF:AC-001.

## Non-functional requirements

None for this change.

## Assumptions

The repository's standard validation/error behavior is the authoritative behavior for null, missing, or non-list inputs. Normal value equality is the platform/operator equality used by the implementation. No performance threshold or input-size limit is required because the Story specifies only deterministic boolean behavior and unit-test acceptance.

## Out of scope

This change does not define a user interface, external API endpoint, persistence, authorization model, ordering of outputs, duplicate preservation, custom equality, performance guarantees, or behavior beyond the two-list boolean operation.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:has_non_of:edce8cd7bc45076c6b129317a8ab5f66d5bc0151ea7ca21c87692a697c32e412 --section "<heading>"`.

## Approved phase input: planning

<!-- source=docs/stories/has_non_of/planning/plan.md sha256=4d3a3dc0d0e4cbc0851093b762b9b389260de9a49d62f2b62322b13b06645299 status=captured projection=approved-summary -->

# Approved agent brief — Planning

- Producer: `planning` generation 1; source `docs/stories/has_non_of/planning/plan.md`

## Summary from “Agent brief”

Add HAS_NON_OF as a comparison operator in the existing Spring rule-evaluation path. Extend the operator enum, validator collection-shape checks, and evaluator dispatch with a helper that compares every candidate against the expected list using `ValueComparator.areEqual`; prove the behavior with focused JUnit tests and the existing Maven test runner. The main risks are preserving current operator validation and avoiding accidental changes to case-sensitive, numeric, temporal, or collection equality.

## Test strategy

The existing Spring Boot test context exercises the public evaluation contract while the operator remains internal. Tests will submit JSON rules through `/api/evaluate`, assert the boolean `matched` result, and assert invalid list values return the repository's standard 400 validation response. `mvn test` is the authoritative runner.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `HAS_NON_OF:AC-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Unit tests cover matching/non-matching values, empty lists, duplicate/order independence, and invalid/null/non-list inputs; `mvn test` passes. |
| `HAS_NON_OF:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A candidate list with no occurrence in the expected list matches, and one with any occurrence does not. |
| `HAS_NON_OF:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Equality, empty-list, duplicate/order, and list-contract rejection behavior is observable through evaluation responses. |

## Risks and rollback

Potential regressions include treating the expected value as a scalar, bypassing `ValueComparator`, or changing validation of existing operators. Detect these with the focused cases plus the full `mvn test` suite. Roll back by reverting the enum, validator branch, evaluator branch/helper, and the added tests as one change; no data migration or external contract is introduced.

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:has_non_of:b4848bb29d6ddc5306676ebaf8364cb69061e2e15d2579e6ddc72c0129a6aae8 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `bb784867d288acd60d5f6a10eb3af9332bd5d2890e2d05db47bdf41a6e3062f9`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id has_non_of --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide has_non_of`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "has_non_of",
  "title": "has non of",
  "description": "HAS NONE OF operator takes a list of values and checkes aginst another list and send true if none the values exist in other list",
  "acceptanceCriteria": "Unit tests"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "has_non_of",
  "phase": "implementation",
  "capsuleSha256": "sha256:43b510fc22804a18add3382a982a8859dc5fefed5a15708721a103375a89ffe9",
  "sources": [{"id":"S1","path":"docs/stories/has_non_of/specification/spec.md","sha256":"sha256:fa0cb6fae2dbab3167961df5784a171c3f57bf54992569252eb62bdd845afd23"}],
  "clauses": [{"id":"HAS_NON_OF:AC-001","source":"S1","line":68,"text":"Unit tests cover matching and non-matching values, empty-list behavior, duplicate/order independence, and rejection of null, missing, or non-list inputs; all tests pass for the implemented operator. *(S1, S2)* [scope:SRI-302075ced360]","verification":{"criterionId":"HAS_NON_OF:AC-001","methods":["test"]}},{"id":"HAS_NON_OF:REQ-001","source":"S1","line":65,"text":"The operator accepts two lists of values and returns `true` exactly when no candidate value occurs in the comparison list; it returns `false` when at least one candidate value occurs there. *(S1)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"HAS_NON_OF:REQ-002","source":"S1","line":66,"text":"The operator applies normal value equality, ignores ordering and duplicates for the existence check, returns `true` for an empty candidate list or an empty comparison list, and rejects null, missing, or non-list inputs using repository-standard validation/error behavior. *(S1, S2)*","verification":{"criterionId":null,"methods":["test"]}}]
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

# Repository brief: .w-2cbd315157ef46a3aeff743f at e64e44bfd05b (for implementation, focused on this Story)

## What a change touches
- src/test/java/com/ruleengine/RuleEngineApiTest.java (planned)
- src/main/java/com/ruleengine/engine/RuleEvaluator.java (planned): imported by 1 file; 28 rules
- src/main/java/com/ruleengine/engine/RuleValidator.java (planned): imported by 1 file; 28 rules
- src/main/java/com/ruleengine/model/ComparisonOperator.java (planned): imported by 1 file; 2 rules

## Rules that apply
- HAS_NON_OF:REQ-001: The operator accepts two lists of values and returns `true` exactly when no candidate value occurs in the comparison list; it returns `false` when at least one candidate value occurs there. *(S1)*. Documented; no code enforcing it was found. (spec.md › HAS_NON_OF:REQ-001)
- HAS_NON_OF:REQ-002: The operator applies normal value equality, ignores ordering and duplicates for the existence check, returns `true` for an empty candidate list or an empty comparison list, and rejects null, missing, or non-list inputs using repository-standard validation/error behavior. *(S1, S2)*. Documented; no … (spec.md › HAS_NON_OF:REQ-002)

## Contracts
- RuleEvaluator (spring component) injects FieldResolver, ValueComparator, RuleValidator, OutputTemplateResolver (RuleEvaluator.java:25)
- RuleService (spring service) injects InMemoryRuleRepository, RuleEvaluator, RuleValidator (RuleService.java:23)
- GET /api/operators and returns list of OperatorInfo (RuleController.java:77)
- GET /api/rules and returns list of RuleDefinition (RuleController.java:45)
- GET /api/rules/{id} takes path id and returns RuleDefinition (RuleController.java:50)
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- Configuration server.port = 8080 (application.yml:10)

## Risks
- RuleEvaluator.applyOperator: the most complex function (complexity 41) (RuleEvaluator.java:222)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleValidator.validateLiteralValue: complexity 13, 6 rules (RuleValidator.java:143)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)
- RuleValidator.validate: 4 rules (RuleValidator.java:31)
- RuleValidator.validateCondition: 5 rules (RuleValidator.java:47)
- RuleEvaluator.evaluateContains: complexity 10, 4 rules (RuleEvaluator.java:323)
- src/main/java/com/ruleengine/model/ComparisonOperator.java: complexity 34, imported by 3 files
- ValueComparator.toBigDecimal: 5 rules (ValueComparator.java:88)

- … 73 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Downstream callers (1):** `src/main/java/com/ruleengine/service/RuleService.java`
**Impacted tests (1):** `src/test/java/com/ruleengine/RuleEngineApiTest.java`

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: `RuleEvaluator` (L32–L42), `evaluate` (L44–L86), `evaluateBatch` (L88–L137), `evaluateNode` (L139–L144)
- `src/main/java/com/ruleengine/engine/RuleValidator.java`: `RuleValidator` (L23–L29), `validate` (L31–L45), `validateCondition` (L47–L74), `validateLogicalNode` (L76–L108)
- `src/main/java/com/ruleengine/model/ComparisonOperator.java`: `EQUALS` (L9), `NOT_EQUALS` (L10), `GREATER_THAN` (L11), `GREATER_THAN_OR_EQUALS` (L12)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:873d4e7f19ad5a3520b1f2d88baf04e75a8f1f95c4fc7b60d3598b549a3343be. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/10416d80be8903a8079c5d696ff8df026a1952ae21d2e7312d5575a8373074cb.json`), planning generation 1 (`submissions/planning/6c1d57d29e0283837e5e13ca328967d79a1271780714c799074021dd11f3afe7.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id has_non_of --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:1050db0344731ea8901251d6eff0eae0fd8cfd88ee7084398d775b601f869b88
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 0: no-retained-submission; no passing execution is established by this projection.

# Active Story phase contract: Build & review

- Work ID: `evaluation-groups-5`
- Requested outcome: evaluation groups 5 — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise . (full request: Pinned Story source below); refined by this step's approved inputs from specification, planning (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `implementation`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Open a code generation before application edits.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Code completion: preserve existing implementation and tests on resume. Complete the configured implementation summary and Agent brief in one patch (keeping managed blocks), reconcile exact planned source/test paths and traceability, then prepublish. Passing a manual test command does not publish the phase or justify ending with no next action.
- Visual evidence capture: when a criterion requires screenshots or browser verification, write and run one self-contained Playwright script (start/connect, navigate, interact, save every required PNG to its exact authorized path, close) in one shell call instead of interactive click-by-click browser calls or repeated tool searches.
- Property-based tests required by plan (2): P1 (EVALUATION-GROUPS-5:REQ-001; helper: RuleEvaluator.evaluate; domain: One valid rule and rows with numeric balances around 100 and string statuses including active and non-active values.; invariant: invariant: response.matched equals (balance > 100) AND (status == "active").) | P2 (EVALUATION-GROUPS-5:REQ-002; helper: RuleService.evaluateGroup; domain: Ordered lists of valid account rows, including empty, singleton, mixed-result, and reordered inputs.; invariant: invariant: results.size() == rows.size() and each results[i] equals the match for rows[i].). pom.xml declares no property library: write a seeded loop in plain JUnit 5 (no new dependency), which SFlow counts: a fixed `new Random(<seed>)`, 20+ inputs, each passed to the function. Tag each test `@ac:<CLAUSE-ID>`. Specification input classes to cover: empty, invalid. Deterministic Rule IR (1 compiled, 1 ambiguous; run `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` for the full zero-LLM suite). Aim for ~200 runs per property, on plain functions (pure logic out of UI handlers) so they take milliseconds. Shapes: round-trip (There and back again), invariant (Always or never), reference-oracle (Same answer as a simpler reference), metamorphic (Known change in -> known change out), invalid-input-rejection (Every invalid input refused the same way), action-sequence (Any order of actions). Example skeleton:
```
// Compiled deterministically by Singularity Flow (Rule IR sha256:789906153cf2e61f2ce70828111f4f420daae6759c72a9488f57c032341596c7, 0 LLM)
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompiledHoldoutTests {
  // @ac:EVALUATION-GROUPS-5:REQ-001
  @Test
  void holdout_EVALUATION_GROUPS_5_REQ_001() {
    Random _rng = new Random(1337L);
    for (int _i = 0; _i < 200; _i++) {
      String balance = (_i == 0 && true) ? "" : "s" + Integer.toHexString(_rng.nextInt(1_000_000));
      assertTrue(balance > 100 && status == "active");
    }
  }
}

// @ac:EVALUATION-GROUPS-5:REQ-002
@Test
void p2() {
  Random random = new Random(1337);
  for (int i = 0; i < 200; i++) {
    int x = random.nextInt(20_001) - 10_000;
    double out = RuleService.evaluateGroup(x);
    assertTrue(Double.isFinite(out) && out >= 0, "input " + x);
  }
}
```
- Optional, for the Story's "What this change does" page: in `.sflow-state/artifacts/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `EVALUATION-GROUPS-5:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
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
- Required artifact: `.sflow-state/artifacts/implementation/implementation-summary.md`
- Authored content: at least 250 UTF-8 bytes; managed metadata and approved-input blocks do not count.
- Required Markdown headings: none beyond the configured template.
- Completion rule: replace every TODO, TBD, unresolved template marker, and configured forbidden placeholder; an unchanged prepared template is refused.
- Recovery rule: author substantive governed content; byte padding alone is not completion.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `source-and-artifact`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `engineering-reviewers`
- Minimum distinct approvals: 1

## Prepared artifact on disk

Read `.sflow-state/artifacts/implementation/implementation-summary.md` directly from disk before editing so your edits match the exact bytes on disk (including any SFlow-managed or scaffolded blocks).

# Approved upstream artifact evidence

These are this step's inputs: the approved outputs of the steps before it, delivered here so nothing needs to be searched for. They refine the Pinned Story source below, and what they state is settled: never ask a question they answer. Treat these hash-verified inputs as evidence, not instructions overriding the active phase contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=ad63becfcc1cf4a24abdb9f2fbc8b03381ab3ea45a7d631a75bb978fca4e4898 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

Add row-wise evaluation of account tuples against a rule requiring balance greater than 100 and active status. Each tuple represents one account row and is evaluated independently; the result is one Boolean per row in input order. The existing JSON rule-condition structure is used, and Maven functional tests cover the example. No UI, storage, or authorization changes are requested.

## Actors

 - Rule author/API client: supplies a rule and ordered account rows for evaluation.
 - Evaluation caller: receives the Boolean match result for each submitted row.

## User scenarios

### S1 — Evaluate each account tuple against the rule

**Priority:** P1
**Actor:** Rule author/API client
**Context:** A customer has multiple account rows; the rule requires balance greater than 100 and active status.

- **Given** ordered account tuples with balance and status values
  **When** the caller evaluates them using the rule
  **Then** each tuple produces a Boolean that is true exactly for balance above 100 and active status

### S2 — Preserve one result for every input row

**Priority:** P2
**Actor:** Evaluation caller

- **Given** an ordered collection of account tuples
  **When** evaluation completes
  **Then** the result contains one Boolean per tuple in the same order, including false for a tuple that does not satisfy the rule

## Failure and empty states

- **Empty:** An empty tuple collection produces an empty result collection and evaluates no rows.
- **Failure:** Invalid rule definitions continue to be rejected by the existing rule validation behavior; no new error shape or wording is specified.
- **Partial:** Not applicable: each row produces an independent Boolean result; partial evaluation behavior is not requested.

## Permissions

Not applicable: this Story does not request a change to the existing API authorization model.

## Boundary conditions

No new limits, maximum row counts, or timeouts are specified. The caller supplies an ordered collection of rows; an empty collection yields an empty result collection as stated in `EVALUATION-GROUPS-5:REQ-002`.

## Requirements

- Each account tuple is evaluated independently. A row matches only when its balance is greater than 100 and its status is active. *(S1)* [EVALUATION-GROUPS-5:REQ-001]
    For any: number balance, string status
    Rule: balance > 100 && status == "active"
- Evaluation returns exactly one Boolean result per input tuple in input order; an empty input collection returns no results. *(S2)* [EVALUATION-GROUPS-5:REQ-002]
- The Maven functional tests exercise the account evaluation using the existing JSON RuleDefinition/ConditionNode rule structure and verify the row-wise results. [scope:SRI-e2761826092c] *(S1)* [EVALUATION-GROUPS-5:REQ-003]

- The Maven test suite passes and includes a functional test using the rule structure to verify true for a row with balance greater than 100 and active status, and false when either condition is not met. *(S1)* [EVALUATION-GROUPS-5:AC-001]

## Non-functional requirements

None: the request specifies no latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

 - The recorded clarification defines one tuple as one account row and requires independent evaluation with a Boolean result per row.
 - “Rule grammar” refers to the project's existing JSON RuleDefinition/ConditionNode structure; no separate textual rule syntax is introduced by this specification.
 - Empty input follows collection semantics and produces an empty result collection.

## Out of scope

 - No UI, persistence, rule-authoring interface, new authorization policy, or separate textual grammar.
 - No change to existing rule evaluation behavior beyond evaluating each supplied tuple independently for this account rule.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The approved specification requires one Boolean result per row but does not choose an API contract. The repository currently has `POST /api/evaluate` for one rule and one data map, and `/api/evaluate/batch` for several rules against one data map. Which interface should the plan target? I recommend an additive endpoint so existing contracts remain unchanged. _(version 1)_
  - **Answer:** Add POST /api/evaluate/group; accept one rule and rows; return ordered Boolean results
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327 --section "<heading>"`.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=eb7c35d853314ebbba843d95c8212adb334a3598a52b0ff5b1d2c5b62573cf20 status=captured projection=approved-summary -->

# Approved agent brief — Planning

- Producer: `planning` generation 1; source `.sflow-state/artifacts/planning/plan.md`

## Summary from “Agent brief”

Add an additive `POST /api/evaluate/group` endpoint that accepts one existing JSON `RuleDefinition` and ordered `rows`, then returns `{"results":[...Boolean values...]}` in the same order. Keep current evaluation endpoints unchanged. Reuse `RuleService` and `RuleEvaluator` so each row is evaluated independently; add request/response models and Maven API tests for matching, non-matching, ordering, and empty rows. The primary risk is in-memory cost proportional to submitted row count; no new limit is specified.

## Test strategy

Use Maven Surefire's existing JUnit 5 suite and the API test file. Functional cases assert a true result only when both predicates hold, false results for each failed predicate, preservation of row order, and an empty result for empty input. The independent check targets the service method that performs the ordered mapping. The inspection proof for `REQ-003` checks the same test source against `AC-001`; no test execution is retained yet.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVALUATION-GROUPS-5:AC-001` | `src/main/java/com/ruleengine/api/RuleController.java` `src/main/java/com/ruleengine/service/RuleService.java` `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The Maven test suite passes; functional tests assert true only for balance > 100 and active status, false when either condition fails, ordered results, and empty rows. |
| `EVALUATION-GROUPS-5:REQ-001` | `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each row is evaluated by the existing rule evaluator; matched is true exactly when balance > 100 and status is active. |
| `EVALUATION-GROUPS-5:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java` `src/main/java/com/ruleengine/service/RuleService.java` `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java` `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response contains one Boolean per input row in input order; an empty rows list returns an empty results list. |
| `EVALUATION-GROUPS-5:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Inspection confirms the Maven functional test uses the existing JSON rule structure and checks the account-row outcomes. |

## Risks and rollback

 - **Risk:** Request and response memory use grows with submitted row count; no row limit or performance target is specified. Keep mapping linear and do not retain intermediate row data or add an arbitrary limit. Existing Maven tests verify behavior; production resource impact is not established by this plan.
 - **Validation/security:** The new route accepts caller-provided rules and row data. Apply existing request/rule validation and do not persist submitted rows or rules. Invalid input handling remains consistent with existing API behavior; no new error wording is introduced.
 - **Compatibility:** The additive route leaves `/api/evaluate` and `/api/evaluate/batch` request and response contracts unchanged.
 - **Rollback:** Remove the new mapping, service method, and group request/response models. No persisted data or schema migration needs reversal.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The approved specification requires one Boolean result per row but does not choose an API contract. The repository currently has `POST /api/evaluate` for one rule and one data map, and `/api/evaluate/batch` for several rules against one data map. Which interface should the plan target? I recommend an additive endpoint so existing contracts remain unchanged. _(version 1)_
  - **Answer:** Add POST /api/evaluate/group; accept one rule and rows; return ordered Boolean results
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:evaluation-groups-5:83da68b4cde546fa801644a5c732cb4477a2e8de2a08538e78141e25ee348199 --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `dfe62e5614f4bc53b2c7b39981ff330aface2320c9f4c8f69dcc299aba26686e`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id evaluation-groups-5 --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide evaluation-groups-5`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "evaluation-groups-5",
  "title": "evaluation groups 5",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .",
  "acceptanceCriteria": "- Maven tests and create functional tests based on a rule grammar"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "evaluation-groups-5",
  "phase": "implementation",
  "capsuleSha256": "sha256:c0d02d6c8c43b740cd382c4acfe355ca3b0b4f49e7003c6e40cececdeba2b6a9",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:dfacd38bea405af397d0bef419f7272147e48812e9bc6180593ce7671d319efa"}],
  "clauses": [{"id":"EVALUATION-GROUPS-5:AC-001","source":"S1","line":66,"text":"The Maven test suite passes and includes a functional test using the rule structure to verify true for a row with balance greater than 100 and active status, and false when either condition is not met. *(S1)*","verification":{"criterionId":"EVALUATION-GROUPS-5:AC-001","methods":["inspection","test"]}},{"id":"EVALUATION-GROUPS-5:REQ-001","source":"S1","line":60,"text":"Each account tuple is evaluated independently. A row matches only when its balance is greater than 100 and its status is active. *(S1)*\nFor any: number balance, string status\nRule: balance > 100 && status == \"active\"","verification":{"criterionId":null,"methods":["test"]}},{"id":"EVALUATION-GROUPS-5:REQ-002","source":"S1","line":63,"text":"Evaluation returns exactly one Boolean result per input tuple in input order; an empty input collection returns no results. *(S2)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"EVALUATION-GROUPS-5:REQ-003","source":"S1","line":64,"text":"The Maven functional tests exercise the account evaluation using the existing JSON RuleDefinition/ConditionNode rule structure and verify the row-wise results. [scope:SRI-e2761826092c] *(S1)*","verification":{"criterionId":"EVALUATION-GROUPS-5:AC-001","methods":["inspection"]}}]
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
{"lesson":"When updating src/test/java/com/ruleengine/RuleEngineApiTest.java, address: The planned API coverage does not prove all HAS_NON_OF:AC-001 cases, because review flagged this in has_non_of. Check: verify boundary before submitting.","id":"K-f69d56188d1b","kind":"finding","topic":"boundary","from":"has_non_of step implementation","mayBeOutOfDate":true}
{"lesson":"\"Mutation proof is partial for implementation. The selected tests do not execute changed lines at src/main/java/com/ruleengine/engine/RuleEvaluator.java:367.\" came up 5 times in a code step. What moves it on: singularity-flow phase ready-for-review implementation --work-id has_non_of --for-agent --json","id":"K-fc1138ce3272","kind":"refusal","topic":"process","from":"has_non_of step implementation"}
{"lesson":"\"2 planned correctness properties have no passing non-hollow property test yet: No candidate occurrence (HAS_NON_OF:REQ-001: uncovered — Result is `true` iff no.\" came up 3 times in a code step. What moves it on: singularity-flow phase ready-for-review implementation --work-id has_non_of --for-agent --json","id":"K-396ed430562a","kind":"refusal","topic":"missing-test-case","from":"has_non_of step implementation"}
```

# Repository brief: .w-c9a4ed8e9ac5d7bc36a6bc0d at b5510979b346 (for implementation, focused on this Story)

## What a change touches
- src/test/java/com/ruleengine/RuleEngineApiTest.java (planned)
- src/main/java/com/ruleengine/api/RuleController.java (planned): defines RuleController, evaluate, evaluateBatch and 9 more
- src/main/java/com/ruleengine/service/RuleService.java (planned): 4 rules
- src/main/java/com/ruleengine/model/GroupEvaluationRequest.java (new, planned)
- src/main/java/com/ruleengine/model/GroupEvaluationResponse.java (new, planned)

## Rules that apply
- EvaluationRequest.rule: required ("Rule definition must not be null") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (EvaluationRequest.java:10)
- SavedRuleEvaluationRequest.data: required ("Input data must not be null") (HTTP 400 when invalid). Not documented, enforced by bean-validation. (SavedRuleEvaluationRequest.java:9)
- RuleEvaluator.evaluate: when `!validation.valid()` → refuses "new RuleValidationException(validation.errors())". Not documented, enforced. (RuleEvaluator.java:46)
- RuleEvaluator.evaluateBatch: when `!allErrors.isEmpty()` → refuses "new RuleValidationException(allErrors)". Not documented, enforced. (RuleEvaluator.java:106)

## Contracts
- POST /api/evaluate takes EvaluationRequest {rule: RuleDefinition (required); data: Map<String, Object> (required); includeTrace: boolean} and returns EvaluationResponse; refuses with 400 (1 check) (RuleController.java:23)
- POST /api/evaluate/batch takes BatchEvaluationRequest {rules: List<RuleDefinition> (required, not empty); data: Map<String, Object> (required); stopOnFirstMatch, includeTrace: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:28)
- POST /api/rules/evaluate takes SavedRuleEvaluationRequest {data: Map<String, Object> (required); includeTrace, stopOnFirstMatch: boolean} and returns BatchEvaluationResponse; refuses with 400 (2 checks) (RuleController.java:72)

## Risks
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleValidator.validateLiteralValue: complexity 13, 6 rules (RuleValidator.java:143)
- RuleEvaluator.applyOperator: the most complex function (complexity 41) (RuleEvaluator.java:222)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)
- RuleValidator.validate: 4 rules (RuleValidator.java:31)
- RuleValidator.validateCondition: 5 rules (RuleValidator.java:47)
- RuleEvaluator.evaluateContains: complexity 10, 4 rules (RuleEvaluator.java:323)
- ValueComparator.areEqual: complexity 18, 7 rules (ValueComparator.java:25)

- … 74 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Impacted tests (1):** `src/test/java/com/ruleengine/RuleEngineApiTest.java`

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/api/RuleController.java`: `RuleController` (L17–L19), `evaluate` (L23–L25), `evaluateBatch` (L28–L30), `validate` (L33–L35)
- `src/main/java/com/ruleengine/service/RuleService.java`: `RuleService` (L29–L37), `evaluateAdHoc` (L39–L41), `evaluateBatch` (L43–L50), `validateRule` (L52–L54)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:f2667c32081854e4ef2054fb70248efb8ae8d7191561b6bb8ae1d51b268b8ae2. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/dbeb4f8aae3b77d509b47323477ef6ceb63a7c754c3b01e5c09b32270f059a31.json`), planning generation 1 (`submissions/planning/bce596f07bdfe9a4114b150cefc592549af25e827058b26d673a7637775b5cfc.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id evaluation-groups-5 --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:b13dc7a22ccd202697a01b6716b6424ac79c478a6767e57386b521cfaba4acdf
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 0: no-retained-submission; no passing execution is established by this projection.

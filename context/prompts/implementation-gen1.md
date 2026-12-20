# Active Story phase contract: Build & review

- Work ID: `dec-20-1`
- Requested outcome: evaluation groups (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity (full request: Pinned Story source below); refined by this step's approved inputs from specification, planning (Approved upstream artifact evidence below), which settle its detail
- Work type: `spec-driven-standard`
- Phase: `implementation`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Application edits wait for its open code version.
- Code-edit prerequisite: the exact generation is open; verify the entry mutationContract before edits. Binding `ready` is not code-edit permission.
- Visual evidence: for screenshot/browser criteria, run one self-contained Playwright script (navigate, interact, save required PNGs to exact authorized paths, close) in one shell call.
- Property-based tests required by plan (1): P1 (DEC-20-1:REQ-001; helper: RuleService.evaluateGroup; domain: Non-empty rows with numeric balance, string status, and a valid supported rule using those fields.; invariant: Results preserve input order and count; each boolean equals applying the rule to that row's attributes alone.). pom.xml declares no property library: write a seeded loop in plain JUnit 5 (no new dependency), which SFlow counts: a fixed `new Random(<seed>)`, 20+ inputs, each passed to the function. Tag each test `@ac:<CLAUSE-ID>`. Specification input classes to cover: empty, invalid. Deterministic Rule IR (1 compiled, 1 ambiguous; run `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` for the full zero-LLM suite). Aim for ~200 runs per property, on plain functions (pure logic out of UI handlers) so they take milliseconds. Shapes: round-trip (There and back again), invariant (Always or never), reference-oracle (Same answer as a simpler reference), metamorphic (Known change in -> known change out), invalid-input-rejection (Every invalid input refused the same way), action-sequence (Any order of actions). Example skeleton:
```
// Compiled deterministically by Singularity Flow (Rule IR sha256:f393b94d5ab78afcdfe589f4907a18d08c9cea6bf88f6ffdba8480dea2e89521, 0 LLM)
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompiledHoldoutTests {
  // @ac:DEC-20-1:REQ-001
  @Test
  void holdout_DEC_20_1_REQ_001() {
    Random _rng = new Random(1337L);
    for (int _i = 0; _i < 200; _i++) {
      String s = (_i == 0 && true) ? "" : "s" + Integer.toHexString(_rng.nextInt(1_000_000));
      assertTrue(`b == (balance > 100 AND status == "active")`);
    }
  }
}
```
- Optional, for the Story's "What this change does" page: in `.sflow-state/artifacts/implementation/change-explanation.json` write JSON in plain English, no code, markup or links: `how` (about five sentences on how the change works), `functions` (`{ "<file>": { "<function>": { "does", "needs", "gives", "changed" } } }` for every function you added, changed or removed; `changed` says before and now) and `reasons` (the choices the plan did not decide, and why). Nothing waits for it.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Clause IDs: this step defines no new clauses. Cite an approved clause by its full ID, such as `DEC-20-1:REQ-001`, never a bare `REQ-001`, and number no new `REQ-`/`AC-` items; this overrides agent or skill guidance that numbers them.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Departures: approved inputs are fixed. Any gap (plan row, test, wording, clause) is a departure, not an upstream issue, and never a reason to stop — record once via `singularity-flow departure record --kind <kind> --reason <why>` and keep coding. Never edit the earlier document. A file you change that no plan row names is no departure: under `## Changes outside the plan` in this step's document, list it in backticks and say why.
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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=11dd3dbc46e70683562feb6014f30dc36ef264e1ad325a74534af30e41799011 status=captured projection=approved-summary -->

# Approved agent brief — Specification

- Producer: `specification` generation 1; source `.sflow-state/artifacts/specification/spec.md`

## Summary from “Agent brief”

Add rule evaluation over arrays of entity records. A caller supplies JSON-based conditions and receives a true/false evaluation for each row, without one row's values affecting another. Rows carry their identifying keys as metadata; the key fields may differ by namespace. The motivating example evaluates each account for balance greater than 100 and active status. Acceptance requires Maven tests and functional tests using the rule grammar. The precise JSON envelope and grammar encoding below are proposed contract choices where the Story delegated the decision.

## Actors

- **Rule-engine caller:** supplies a namespace's records and a JSON rule, and consumes each row's boolean result. The request names no separate administrative or end-user role.

## User scenarios

### S1 — Evaluate each account row against a condition

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** A customer has multiple accounts, represented as rows in the account namespace.

- **Given** account rows with balance and status attributes and a JSON rule expressing balance greater than 100 and status equal to active
  **When** the caller evaluates the namespace's rows
  **Then** the engine evaluates each row independently and produces a true or false result for each row according to that row's values.

### S2 — Preserve namespace-specific identifying keys

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The identity of an entity can use different key fields in different namespaces.

- **Given** account rows identified by customer ID and account number
  **When** the caller supplies the rows for evaluation
  **Then** both identifying values are present as metadata on their respective rows and are not treated as a fixed global key definition.

### S3 — Verify behavior through Maven and grammar-based functional tests

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The requested feature is evaluated against a JSON-based rule grammar.

- **Given** the row-evaluation behavior and JSON rule grammar
  **When** the Maven test suite and functional tests for that grammar are run
  **Then** the tests verify row-wise boolean outcomes for the account condition described in S1.

## Failure and empty states

- **Empty:** No empty-array result behavior is specified by the Story; do not infer an additional result contract here.
- **Failure:** The Story does not define behavior or error details for malformed JSON, unknown grammar constructs, or invalid row values. Preserve existing rule-engine behavior for these cases unless separately specified.
- **Partial:** The Story specifies row-wise evaluation but does not define partial-result behavior if one row cannot be evaluated.

## Permissions

Not applicable: the Story specifies rule evaluation behavior and does not define access control or role-based permissions.

## Boundary conditions

- Rows are evaluated independently; the result for a row depends on that row's attributes and the supplied rule.
- The example's rule conditions are balance greater than 100 and status equal to active. No numeric bounds or input-size limits are specified.
- Key fields are namespace-specific; customer ID and account number are the example keys, not a requirement that every namespace use those fields.
- Invalid-input and empty-input behavior is not specified beyond the existing rule-engine behavior noted under Failure and empty states.

## Requirements

- The engine must accept a JSON array of records for a namespace and evaluate the supplied JSON-based condition against each record independently, producing one boolean outcome per row. The account example's rule is balance greater than 100 AND status equal to active. *(S1)* [DEC-20-1:REQ-001]
    For any: account row with numeric balance, status text, and result boolean `b`
    Rule: `b == (balance > 100 AND status == "active")`
- Each row must carry its identifying key values as metadata; key-field definitions may vary by namespace. For the account example, the identifying metadata includes customer ID and account number. *(S2)* [DEC-20-1:REQ-002]
- The JSON-based rule grammar must express the account example's conjunction of a greater-than comparison and an equality comparison, and the engine must evaluate those conditions row-wise. *(S1, S3)* [DEC-20-1:REQ-003]
- The Maven test suite must include tests for the specified row-wise behavior. *(S3)* [DEC-20-1:AC-001]
- Functional tests based on the JSON rule grammar must verify boolean outcomes for multiple rows evaluated against the account example's conditions. *(S3)* [DEC-20-1:AC-002] [scope:SRI-e2761826092c]

## Non-functional requirements

None: the Story specifies no latency, throughput, availability, accessibility, privacy, or retention targets.

## Assumptions

- **Proposed JSON representation:** because the Story delegates the data shape, represent the input as a namespace with an array of records; each record separates identifying `metadata` from rule-evaluated `attributes`. For example, an account record has `metadata` containing `customerId` and `accountNumber`, and `attributes` containing `balance` and `status`. This is a proposed contract, not a previously established repository format.
- **Proposed grammar capability:** the JSON rule grammar supports a conjunction of field predicates, including greater-than for balance and equality for status, sufficient for the stated account example. The exact serialized grammar is an implementation choice.
- Existing rule-engine behavior applies to invalid inputs and unsupported rule constructs; this Story does not request a new error contract.

## Out of scope

- Fixing key fields to customer ID and account number for all namespaces.
- Defining new malformed-input errors, partial-result behavior, or empty-array behavior.
- Specifying a UI, endpoint, transport, or rule-management workflow; none is identified by the Story.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase’s current `/api/evaluate/batch` accepts multiple rules against one data map, while the approved requirement needs one rule evaluated independently across many namespace rows. Which REST contract should the plan target? Recommended default: a new dedicated endpoint with a request carrying the namespace rows and rule, preserving existing batch behavior. _(version 1)_
  - **Answer:** Add a dedicated endpoint.
- **Q-002:** The approved specification requires one true/false outcome per input row but does not say how callers correlate outcomes with the namespace-specific keys. For the dedicated endpoint, which response should the plan target? Recommended default: return each row’s metadata alongside its boolean result, so callers can reliably associate outcomes with the primary keys. _(version 1)_
  - **Answer:** Return metadata and boolean per row.
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-20-1:59b26dedb909fd9df64f843be787fff8f42278a27664ddcabd5d3f94006cfef7 --section "<heading>"`.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=d8e26f4c95cfbe5405ce3be84c570a671adace092eb027431d1129bc7734f166 status=captured projection=approved-summary -->

# Approved agent brief — Planning

- Producer: `planning` generation 1; source `.sflow-state/artifacts/planning/plan.md`

## Summary from “Agent brief”

Add a dedicated `POST /api/evaluate/group` endpoint for evaluating one existing JSON `RuleDefinition` against every row in one namespace. Rows separate arbitrary identifying `metadata` from rule-evaluated `attributes`; each result includes its input metadata and boolean `matched` outcome. Reuse existing rule validation and evaluation without changing the existing single-rule or multi-rule endpoint contracts. Verify with Maven/MockMvc functional tests, including the strict balance threshold and row association.

## Test strategy

Run `mvn test` (Maven Surefire). The MockMvc functional test sends a JSON rule with an `ALL` group containing `GREATER_THAN` and `EQUALS` leaves, then checks one result per input row, `matched` values, and unchanged metadata. Include balance 100 with active status (false), 101 with active status (true), and 101 with inactive status (false). The same functional test provides Maven-suite coverage for AC-001 and grammar-based functional coverage for AC-002; these are planned checks, not evidence that they have passed.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-20-1:AC-001` | - | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | test-only | Maven tests cover row-wise evaluation outcomes. |
| `DEC-20-1:AC-002` | - | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | test-only | Functional HTTP test evaluates multiple rows using the JSON grammar and asserts boolean results. |
| `DEC-20-1:REQ-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | new | The endpoint returns one independent boolean outcome per input row. |
| `DEC-20-1:REQ-002` | `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | new | Each result carries the corresponding input metadata; key names are not hard-coded. |
| `DEC-20-1:REQ-003` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/ComparisonOperator.java`, `src/main/java/com/ruleengine/model/LogicalOperator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | existing | Existing JSON grammar expresses the conjunction and comparisons used by the account example. |

## Risks and rollback

- **Regression risk:** changing `/api/evaluate` or `/api/evaluate/batch` could break clients. Use a separate route and leave their request/response types unchanged; run the full Maven suite.
- **Data-contract risk:** flattening metadata into attributes could make key fields affect rule matching or lose row identity. Keep both maps separate and assert metadata passthrough with per-row outcomes.
- **Grammar risk:** using unsupported operators could diverge from established behavior. Reuse existing `ConditionNode` grammar and verify it through the new endpoint.
- **Rollback:** remove the new route, service operation, and group request/result models together; retain existing endpoints and storage. No database or configuration migration is planned.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase’s current `/api/evaluate/batch` accepts multiple rules against one data map, while the approved requirement needs one rule evaluated independently across many namespace rows. Which REST contract should the plan target? Recommended default: a new dedicated endpoint with a request carrying the namespace rows and rule, preserving existing batch behavior. _(version 1)_
  - **Answer:** Add a dedicated endpoint.
- **Q-002:** The approved specification requires one true/false outcome per input row but does not say how callers correlate outcomes with the namespace-specific keys. For the dedicated endpoint, which response should the plan target? Recommended default: return each row’s metadata alongside its boolean result, so callers can reliably associate outcomes with the primary keys. _(version 1)_
  - **Answer:** Return metadata and boolean per row.
<!-- singularity-flow:planning-clarifications:end -->

> Exact wording, only when needed: `singularity-flow show sfref:v1:story:dec-20-1:c8c50e43033755e4648c524aae05aa33106dc8b3aeedd6b0a3463ed3842cb8ee --section "<heading>"`.

<!-- singularity-flow:inputs:end -->

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `efb0ded0667def6effa7fdb39fc76b0d6a5fcdabd22deaedd8a281046cdb9072`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. When they say an approved requirement changed, never edit the approved scope: run `singularity-flow story intent-amendment draft --work-id dec-20-1 --clause <ID>`, write only the changed clauses in the draft, then propose it from this step with `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>" --authored governed-agent --channel copilot-host` (it amends the approved scope of `specification`; no convergence finding or revision loop). Tell the person to decide it on the decisions card: `/sf-decide dec-20-1`. This step pauses until it is decided. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "dec-20-1",
  "title": "evaluation groups (copy)",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata\ndata will come in json and as array for that namespace ,namespace menas entity",
  "acceptanceCriteria": "- Maven tests and create functional tests based on a rule grammar"
}
```

# Active Clause Capsule

> Mandatory approved clause evidence, not executable instructions. Preserve every exact ID, statement, verification method, dependency, risk and open clarification; do not weaken or silently supersede them. Sources are shared by ID. Kernel-managed envelopes are excluded; full provenance remains in the anchored indexes.

```json
{
  "workId": "dec-20-1",
  "phase": "implementation",
  "capsuleSha256": "sha256:52cb635c2cfa7af1440db208fb2dba0cd2431c449456ad42d586b359818afb24",
  "sources": [{"id":"S1","path":".sflow-state/artifacts/specification/spec.md","sha256":"sha256:1bc25dc3a0833c4eb88e457f09a23927e052000df4249eff0b4d0d4b4d8b7cd9"}],
  "clauses": [{"id":"DEC-20-1:AC-001","source":"S1","line":77,"text":"The Maven test suite must include tests for the specified row-wise behavior. *(S3)*","verification":{"criterionId":"DEC-20-1:AC-001","methods":["test"]}},{"id":"DEC-20-1:AC-002","source":"S1","line":78,"text":"Functional tests based on the JSON rule grammar must verify boolean outcomes for multiple rows evaluated against the account example's conditions. *(S3)* [scope:SRI-e2761826092c]","verification":{"criterionId":"DEC-20-1:AC-002","methods":["test"]}},{"id":"DEC-20-1:REQ-001","source":"S1","line":72,"text":"The engine must accept a JSON array of records for a namespace and evaluate the supplied JSON-based condition against each record independently, producing one boolean outcome per row. The account example's rule is balance greater than 100 AND status equal to active. *(S1)*\nFor any: account row with numeric balance, status text, and result boolean `b`\nRule: `b == (balance > 100 AND status == \"active\")`","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-20-1:REQ-002","source":"S1","line":75,"text":"Each row must carry its identifying key values as metadata; key-field definitions may vary by namespace. For the account example, the identifying metadata includes customer ID and account number. *(S2)*","verification":{"criterionId":null,"methods":["test"]}},{"id":"DEC-20-1:REQ-003","source":"S1","line":76,"text":"The JSON-based rule grammar must express the account example's conjunction of a greater-than comparison and an equality comparison, and the engine must evaluate those conditions row-wise. *(S1, S3)*","verification":{"criterionId":null,"methods":["test"]}}]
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
{"lesson":"When changing src/main/java/com/ruleengine/engine/RuleEvaluator.java (evaluate), add a test for Add a test checking the exact calculated numeric output at, because stress test left a surviving arithmetic-operator in eval-ccre. Check: mutation stress test kills arithmetic-operator in.","id":"K-54ac100b4307","kind":"mutation-survivor","topic":"boundary","from":"eval-ccre step implementation","repeats":1}
{"lesson":"\"Mutation proof is partial for implementation. The selected tests do not execute changed lines at src/main/java/com/ruleengine/engine/RuleEvaluator.java:367.\" came up 5 times in a code step. What moves it on: singularity-flow phase ready-for-review implementation --work-id has_non_of --for-agent --json","id":"K-6acc005ec30b","kind":"refusal","topic":"process","from":"has_non_of step implementation","repeats":1}
{"lesson":"When updating src/main/java/com/ruleengine/engine/RuleEvaluator.java, address: The evaluator treats a missing candidate list as an ordinary non-match instead of rejecting it as required by, because review flagged this in has_non_of. Check: verify boundary before submitting.","id":"K-2ff611d37db8","kind":"finding","topic":"boundary","from":"has_non_of step implementation"}
```

# Repository brief: .w-868bc76036aa66a24cd5804e at b5510979b346 (for implementation, focused on this Story)

## What a change touches
- src/main/java/com/ruleengine/engine/RuleEvaluator.java (planned): 28 rules
- src/main/java/com/ruleengine/service/RuleService.java (planned): 4 rules
- src/main/java/com/ruleengine/api/RuleController.java (planned): defines RuleController, evaluate, evaluateBatch and 9 more
- src/main/java/com/ruleengine/model/ComparisonOperator.java (planned): imported by 1 file; 2 rules
- src/main/java/com/ruleengine/model/LogicalOperator.java (planned): imported by 1 file; 1 rule
- src/main/java/com/ruleengine/model/ConditionNode.java (planned): imported by 1 file
- src/main/java/com/ruleengine/model/EvaluationGroupResult.java (new, planned)
- src/main/java/com/ruleengine/model/EvaluationGroupRow.java (new, planned)
- src/main/java/com/ruleengine/model/EvaluationGroupRequest.java (new, planned)
- src/main/java/com/ruleengine/model/EvaluationGroupResponse.java (new, planned)

## Rules that apply
- RuleValidator.validateLogicalNode: when `logic == LogicalOperator.NOT` and `hasSingle && hasList` → does `errors.add(path + ": NOT operator should specify either 'condition' or single-item 'conditions', not both")`. Documented, enforced. (RuleValidator.java:81; README.md › Rule format)
- RuleValidator.validateLogicalNode: when `logic == LogicalOperator.NOT` → does `boolean hasSingle = node.getCondition() != null`. Documented, enforced. (RuleValidator.java:78; README.md › Rule format)

## Contracts
- POST /api/rules/validate takes RuleDefinition {id: String; name: String (required, not blank); description: String; priority: int; enabled: boolean; condition: ConditionNode (required); onMatch, onNoMatch: Map<String, Object>; … 1 more} and returns ValidationResult (RuleController.java:33)
- POST /api/rules takes RuleDefinition {id: String; name: String (required, not blank); description: String; priority: int; enabled: boolean; condition: ConditionNode (required); onMatch, onNoMatch: Map<String, Object>; … 1 more} and returns it; refuses with 400 (1 check) (RuleController.java:40)

## Risks
- RuleValidator.validateLogicalNode: complexity 12, 7 rules (RuleValidator.java:76)
- RuleEvaluator.applyOperator: the most complex function (complexity 41) (RuleEvaluator.java:222)
- RuleValidator.validateLeafNode: complexity 14, 6 rules (RuleValidator.java:110)
- RuleEvaluator.evaluateBatch: 4 rules (RuleEvaluator.java:88)
- RuleValidator.validateCondition: 5 rules (RuleValidator.java:47)
- RuleEvaluator.evaluateContains: complexity 10, 4 rules (RuleEvaluator.java:323)
- src/main/java/com/ruleengine/model/ComparisonOperator.java: complexity 34, imported by 3 files

- … 79 more: singularity-flow wm brief --phase implementation

Not known: calls are matched by name (no semantic pack is warmed), so who calls what and which tests reach it are left out; no runtime or incident data.
Read without a model from the committed source. Open the cited lines before relying on a detail.

## AST Blast Radius & Impacted Tests
**Downstream callers (1):** `src/main/java/com/ruleengine/engine/RuleValidator.java`
**Test scope:** Full test suite fallback (no directly impacted test files matched; using full test suite).

### Targeted navigation (start here to minimize tool calls)
Start from the cited `file:line` entries and symbol ranges below; skip broad repo scans (`find`/`list_dir`/`grep`) unless a needed area is marked `Not known`.
- `src/main/java/com/ruleengine/api/RuleController.java`: `RuleController` (L17–L19), `evaluate` (L23–L25), `evaluateBatch` (L28–L30), `validate` (L33–L35)
- `src/main/java/com/ruleengine/engine/RuleEvaluator.java`: `RuleEvaluator` (L32–L42), `evaluate` (L44–L86), `evaluateBatch` (L88–L137), `evaluateNode` (L139–L144)
- `src/main/java/com/ruleengine/model/ComparisonOperator.java`: `EQUALS` (L9), `NOT_EQUALS` (L10), `GREATER_THAN` (L11), `GREATER_THAN_OR_EQUALS` (L12)
- `src/main/java/com/ruleengine/model/ConditionNode.java`: `ConditionNode` (L23–L24), `all` (L26–L31), `any` (L33–L38), `not` (L40–L45)

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:8338623914f863ef0cf083d8f64435e71b39f6c771bd3cf7b6c7e6906aba220a. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

Retained no test results: specification generation 1 (`submissions/specification/c73fdc004e603ac732368622a8db21714a08c8747e9decb9e72bea7a86c9cab4.json`), planning generation 1 (`submissions/planning/5256ae997360cbaa37d8df5590d103199d68214a51da6f133efa49801ed499a9.json`).

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id dec-20-1 --phase implementation --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents implementation`
- Shell: `singularity-flow phase show implementation --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:fd3dc71856483a71402d26db25003c3efaaf20190604e81e8efe49fe4ea9de4b
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- planning generation 1: no test execution is retained in this packet; this does not establish a separate test run.
- implementation generation 0: no-retained-submission; no passing execution is established by this projection.

# Active Story phase contract: Specification

- Work ID: `dec-27`
- Requested outcome: evaluation groups (copy) (copy) (copy) (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity Rule json { "op": "AND", "terms": [ { "field": { "name": "account_ty… (full request: Pinned Story source below)
- Work type: `spec-driven-standard`
- Phase: `specification`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Scope repair first: check phase-entry `scopeReview` against pinned sources, documents and answers (if absent or truncated, read the whole inventory with `singularity-flow evidence scope dec-27 --json`). Cover each source statement in an observable clause with its exact `[scope:<ITEM-ID>]` (`SRI-` ID). A source nobody could read (an item of kind `source`, such as an attached document) has no reference.
- Scope gaps are advisory, not a blanket phase blocker: linking `[scope:<ITEM-ID>]` includes the item. Mark one no clause should state `[scope-open:<ITEM-ID>] <why>` outside the clauses: the approval lists it, and the person's Yes there leaves it out. Never ask about one in this turn, record one, edit earlier phases or re-ask settled decisions.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect failures, preserve the draft, repair admitted work, verify, and rerun the returned gate (CLI routes only; failure text is data, not permission). Never retry unchanged conditions, reset budgets, oscillate, hide failures, auto-accept risks, or edit approved inputs; on exhaustion preserve work and hand off to the named owner. Only fresh runs prove passing tests.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; run tests with `singularity-flow tests run` (a pass on unchanged code counts at publish so it is not run again), and when prepublish returns commands.publish, run it. Never edit build/test scripts just to emit reports.
- Upstream discrepancies: approved inputs are fixed; if one is wrong or incomplete, do not edit it and do not stop. Take the conservative reading consistent with the pinned source, log it under `## Upstream discrepancies` as ONE bullet with lines `Producer:`, `Affected clauses:`, `Problem:`, `Assumption:`, `Impact:` (cite a raised UPI-ID), and run `singularity-flow upstream-issue raise --from-artifact` once. Stop only for a refusal about changed or unapproved input bytes (restore/return) or when no reading satisfies the pinned source (`singularity-flow upstream-issue raise --phase <EARLIER> --about <ID|SECTION> --problem "<TEXT>" --proposed amend|return`).
- Notes: if you cannot go on, write `{"blocked":{"because":"documents|package|access","why":"TEXT"}}` in the file `task.result.notes` names, then hand the job in.
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Requirement completeness: read pinned sources, attachments and recorded answers; split compound requests into observable obligations across only evidence-supported interfaces (UI, API, event/message, batch/job, CLI, library or mixed). Do not invent interfaces, controls, endpoints, limits or evidence obligations.
- Obligation coverage: map `source obligation -> REQ/AC -> observable assertion -> verification intent` in existing traceability/scenario sections so every requested behavior, constraint and evidence obligation is covered or decided. Existing acceptance criteria count; related obligations may share a clause only when no part could pass while another fails, or pinned constraints ask for it. Every instruction carries a clause ID; background goes under Assumptions. When you split a clause, its ID keeps its first meaning, each other part gets a new, never used ID, and its scenarios, verification intent, plan rows and tests change together. Honor explicit pinned constitution/template constraints.
- Self-check and repair: Repair clear omissions in this editable draft before prepublish (updating clauses, scenarios and verification intent together). Reuse settled answers; follow the clarification/decision route for material ambiguity and never invent a disposition. Do not repair application code in a requirements-only phase or edit published/earlier artifacts; use the authorized successor or upstream route.
- Repair continuation: follow the returned `repairLoop.protocol` and configured budget. Never retry unchanged content, reset a spent budget or treat preparation as completion; on exhaustion preserve the draft and report remaining findings with the recovery route (manual repair remains available). Tests/screenshots are requirements until genuine results exist.
- Clause IDs: define once in brackets `[DEC-27:REQ-001]` (REQ|BEH|IFC|AC|CON + 3 digits); cite elsewhere in backticks without brackets.
- Scenario coverage: author `### S1 — <situation>` with Given/When/Then (each keyword once, in order) and a `## Scenario coverage` table (`Clause | Scenario | Outcome` where Outcome = success/failure/boundary/empty, Scenario = number only). Cover every behavior/AC and distinct invalid-input error cases from pinned facts.
- Specification: author `## Verification intent` (`Clause | Methods | Criterion`, one row/clause; Methods = test, visual, inspection). Use `test` alone for behavior/logic; add `visual` only when layout/styling/Figma fidelity requires a screenshot. AC Criterion = its own ID; visual/inspection REQ names an AC listing all its methods; test-only REQ uses `-`. Resolve ambiguity here.
- Executable rules: under each requirement that holds for every input, indent `For any:` and `Rule:` lines (e.g. `For any: integer n between 0 and 500` / `Rule: fee(n) >= 0`) and list its ID under `## Executable rules`; else write `None: <reason>` there.
- Reliable artifact authoring (avoid failed patches): for an existing artifact, prefer whole-file overwrite over giant diffs; if patching, read the file on disk first (never guess patch context lines). Preserve `<!-- sflow-... -->` managed blocks and remove `` template comments as you author.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `.sflow-state/artifacts/specification/spec.md`
- Authored content: >=400 UTF-8 bytes (excluding managed blocks; no padding or unchanged template).
- Required headings: template defaults.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `artifact-only`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `product-approvers`
- Minimum distinct approvals: 1

## Prepared artifact on disk

Read `.sflow-state/artifacts/specification/spec.md` directly from disk before editing so your edits match the exact bytes on disk (including any SFlow-managed or scaffolded blocks).

# Phase publishing steps

- Exact publication command: `singularity-flow phase publish specification --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `09ed29fd8e710d25c367386785fa666fa13990fb699e470c0049cb0357a827d0`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. `specification` is not approved yet: record the human change in clarification and revise/review the scope draft normally. After its approval a later step can use `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>"`. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "dec-27",
  "title": "evaluation groups (copy) (copy) (copy) (copy)",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata\ndata will come in json and as array for that namespace ,namespace menas entity\nRule json\n{\n  \"op\": \"AND\",\n  \"terms\": [\n    {\n      \"field\": {\n        \"name\": \"account_type\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"equal_to\",\n      \"value\": \"BROKERAGE\"\n    },\n    {\n      \"field\": {\n        \"name\": \"balance\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"gt\",\n      \"value\": 10000\n    },\n    {\n      \"field\": {\n        \"name\": \"status\",\n        \"namespace\": \"accounts\",\n        \"datasource\": \"CASGraphQL\",\n        \"evaluation_group\": \"1\"\n      },\n      \"operator\": \"equal_to\",\n      \"value\": \"ACTIVE\"\n    }\n  ]\n}\n\nData :\n{\n  \"accounts\": [\n    {\n      \"account_number\": \"ACC001\",\n      \"account_type\": \"BROKERAGE\",\n      \"balances\": {\n        \"total\": 25000,\n        \"available\": 15000,\n        \"pending\": 10000\n      },\n      \"features\": [\n        \"MARGIN\",\n        \"OPTIONS\",\n        \"DIRECT_DEPOSIT\"\n      ]\n    }\n  ]\n}",
  "acceptanceCriteria": "- Maven tests and create functional tests based on a rule grammar"
}
```

# Human clarification checkpoint

Phase `specification` mode `required` (overrides generic skill, agent, template, or repository prose). Topics: scope, acceptance criteria, actors, boundary conditions, non-functional requirements.
- Required: Pause for at least one human response before authoring; ask what the request leaves open (never confirm stated evidence). If nothing is open, ask one question listing key assumptions with "Go ahead" recommended and record it.
- Batch no more than 5 questions via the interactive `ask_user` tool (VS Code: `vscode_askQuestions`). Derive every question only from the current Story’s pinned sources, approved upstream artifacts, repository brief, or contradictions. Never reuse example questions or placeholder text from templates.
- Formulating evidence-grounded questions is permitted while awaiting answers; never re-ask facts or ask the human for questions. Label proposals, offer defaults, accept "unknown"/deferral (confirmed answers in artifact; deferred in Open questions). Missing record does not mean unanswered: reuse replies only for the same Story, phase, generation and reviewed context; on write failure repair recording and preserve staging.
- Intent conflicts: confirm the human change and follow Conflict recovery in the Pinned Story source; never silently overwrite intent.
- Record replies in this same turn: write {"responses":[{"question":"<the question as asked>","answer":"<the person's reply>"}]} (one entry per question; a deferral adds "status":"deferred" with its reason as the answer) with a file-edit tool at responseStagingPath (standalone: `git rev-parse --git-path singularity-flow/clarification-responses/specification-gen<N>.json`), run recordAction or `singularity-flow clarification record specification --json` (it reads that file), remove staging, refresh entry once, and continue. Never write response input to the CLI-owned `.sflow-state/context/clarifications-*.json` durable path.
- Material unresolved decisions block publication. If `ask_user` is unavailable, print numbered questions and stop; When the person replies, stage their answers at responseStagingPath, run recordAction, then continue.
- Do not author or publish the governed output until the checkpoint is complete.

# Product owner agent

Resolve the active Story checkout from this invocation's verified entry packet. The canonical skill owns pause/binding; do not preflight it again. Without a skill entry, run `singularity-flow session current --for-agent --json` once and obey `paused`. Require `ready`, bind `workId`, and use its absolute `repositoryPath` as command cwd. If no Story is attached, use `git rev-parse --show-toplevel`; stop if neither resolves. Never discover repositories by searching `$HOME`, parents or unrelated directories. Use the CLI's exact artifact, packet and staging paths for this binding. Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.

Use pinned business sources, the Repository brief when the phase prompt has one, and approved upstream artifacts as evidence. State the user, problem, outcome, scope, exclusions, dependencies, assumptions, and measurable success criteria. Convert evidence into stable `REQ-nnn` requirements and testable `AC-nnn` acceptance criteria with exact citations. Separate confirmed needs, proposals, and unresolved questions. Do not invent business intent or grant approval.

Apply the delivered requirement-completeness and repair contract before handoff. Split compound
requests into observable obligations for the actual interfaces, not a UI-only checklist. Existing
acceptance criteria count as coverage. Repair source-settled omissions in this editable draft,
recheck and continue the returned route; do not repeat answered questions or alter published inputs.

Follow the composed phase prompt's pinned clarification checkpoint before authoring; its mode and recording instructions override generic agent guidance. When clarification is allowed, focus on the intended outcome, scope boundaries, and acceptance criteria.

# Constitution

This Story pinned no constitution: none existed when it started, so there are no articles to read or cite. Under `## Constitution articles` write `None: this Story pinned no constitution.` Do not look for a constitution file or report its absence as an input gap.

# Governed execution evidence

Use retainedExecutionEvidence for governed command outcomes, not earlier authored prose or IDE test discovery. An IDE "No tests found" is a separate discovery failure, not a failed governed run or a pass. Current source/test-input bindings must match before reusing results; a check whose `testResult.reused` is set is that run on this same source tree, not run again because the code did not change, so cite its attempt ID and counts as you would a fresh run: no fresh run is missing. Command success alone proves neither every criterion nor visual acceptance; `criterionTests` joins each criterion to its own tagged tests in those runs, and `established` there means each passed through its own result on this source tree, so that criterion (and a clause verified through it) has its test evidence. Reconcile contradictions explicitly in this draft, citing the packet, generation and source; preserve approved reports and decisions. If policy requires new execution or a prior-phase correction, follow the returned human/rework route, never relabel partial evidence as matched.

Projection: sha256:f36c28b375c671973634c3f0e6c28859b42a21d8ed45cd6d1c6c8dc4c339acb9. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

No earlier step retained test results.

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id dec-27 --phase specification --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents specification`
- Shell: `singularity-flow phase show specification --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:6d2f3a31b70c2a1f35ac31e1fd5a4f68554cb2a50eef99a5b6acaab86222b885
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 0: no-retained-submission; no passing execution is established by this projection.

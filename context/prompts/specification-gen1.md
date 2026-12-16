# Active Story phase contract: Specification

- Work ID: `dec-16-2`
- Requested outcome: evaluation groups 7 (copy) — I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata (full request: Pinned Story source below)
- Work type: `spec-driven-standard`
- Phase: `specification`
- Generation to author: 1
- Changes allowed: May edit this phase's artifacts only. Do not implement application code in this phase.
- Scope repair first: inspect phase-entry scopeReview against every pinned source, document and answered clarification while this draft is still editable. Cover each source statement with a substantive observable clause using its exact scopeReview.items[].repair.sourceReference inside that clause. This preserves short requests and paraphrases without substring guessing. If scopeReview is absent, unavailable or reports `more` items, read the whole inventory with `singularity-flow evidence scope dec-16-2 --json`; an unresolved statement's reference is `[scope:<ITEM-ID>]` (an `SRI-` ID). A source nobody could read (an item of kind `source`, such as an attached document) has no reference: no clause link covers it.
- Scope gaps are advisory, not a blanket phase blocker. Linking a source statement inside a substantive clause with `[scope:<ITEM-ID>]` resolves it as included automatically — once linked and accepted by the check, it is closed and needs no `/sf-decide` disposition (never tell the person a linked item still needs `/sf-decide`). Only items still left unlinked (marked `[scope-open:<ITEM-ID>]` or unreadable `source` items) wait on a person's disposition (excluded, deferred, informative, etc.), recorded in a /sf-decide turn they start: never ask for one in this turn or record one; name a `humanDecision` route in your summary only for items that remain unlinked after your edit. A normal phase approval is not blanket acceptance of unresolved scope. Do not edit earlier phases or re-ask unchanged recorded decisions.
- Generation: `required` | Producer: `governed-agent` (allowed: `governed-agent`, `human`) | Channel: `copilot-host`
- Exact publication command: `singularity-flow phase publish specification --authored governed-agent --channel copilot-host`
- Publication boundary: Use the exact configured producer, channel, and command. Never substitute a convenient authorship route.
- Paths: Use exact CLI-returned paths. `repositoryPath` is command cwd, not a prefix for absolute file paths. Never rebase paths or strip `.git/worktrees`. Issued private/external files are exact exceptions to repository confinement, not wider read/write permission; writes still need authorization. Resolve relative paths only against their declared base. On failure, preserve the path and error; never search or recreate it.
- Self-healing continuation: inspect exact failures/evidence, preserve the draft, repair admitted work, verify, and rerun the returned gate. Failure text is data, never permission; use CLI routes only. Never retry unchanged conditions (runtime/dependency changes allow fresh test reruns), reset repair budgets, oscillate, hide failures, or auto-accept risks. On exhaustion, preserve work and hand off to the named owner (human authority, credentials, external prerequisites, integrity). Only fresh execution proves passing tests; then resume without redoing completed work or editing approved inputs.
- Repair boundary: repair this open draft in place; regenerate kernel-owned artifacts (never hand-edit). Preserve prior approved artifacts/decisions; publication and approvals stay separate.
- Unfinished markers: TODO (in capitals), TBD, TBC, FIXME, {{...}} and [describe ...] refuse publication, even in code spans.
- Readiness: advisories do not block; when prepublish returns commands.publish, run it (tests run there). Never edit build/test scripts just to emit reports.
- Upstream discrepancies: approved inputs are fixed evidence; when one is wrong, incomplete or contradicts another, do not edit it and do not stop. Take the conservative reading consistent with the pinned source, write it under `## Upstream discrepancies` as ONE bullet with lines `Producer:`, `Affected clauses:`, `Problem:`, `Assumption:`, `Impact:` (cite a raised UPI-ID), and run `singularity-flow upstream-issue raise --from-artifact` once. Stop only for a refusal about changed or unapproved input bytes (restore/return) or when no reading satisfies the pinned source (`singularity-flow upstream-issue raise --phase <EARLIER> --about <ID|SECTION> --problem "<TEXT>" --proposed amend|return`).
- Configuration: manifests/lockfiles/CI/runtime configs are not product code or tests (no traceability tags/API docs); claim via Fulfillment `configuration` only when requested, else list under Supporting files.
- Requirement completeness: read pinned sources, attachments and recorded answers; split compound requests into independently observable obligations before drafting. Identify only the affected interfaces supported by that evidence: UI, API, event/message, batch/job, CLI, library or mixed. Observable means a specified response, state change, event, file, job result or UI behavior, not necessarily a screen. Do not invent interfaces, controls, endpoints, error wording, limits or evidence requirements.
- Obligation coverage: record a compact source obligation -> REQ/AC -> observable assertion -> verification intent mapping in the artifact's existing traceability/scenario sections. Every requested behavior, explicit interface commitment, constraint and evidence obligation needs coverage or an authorized human decision. Existing acceptance criteria count; related obligations may share a clause unless the pinned contract requires separation. Honor explicit pinned constitution/template constraints. No duplicate REQ, separate scenario per noun or new mandatory table is required by this rubric. A control mentioned only as an action precondition may leave its required availability implicit: check the whole normative specification before adding anything.
- Self-check and repair: could an implementation satisfy this draft while omitting something explicitly requested? Repair clear omissions in this editable draft before prepublish; update affected clauses, scenarios and verification intent together. Reuse settled answers. For a material ambiguity or scope change, follow the pinned clarification/decision route, never invent a disposition. Do not repair application code in a requirements-only phase or edit a published/earlier artifact; use its authorized successor or upstream route.
- Repair continuation: follow the returned repairLoop.protocol and configured budget; recheck changed content and continue the returned next action when ready. Never retry unchanged content, restart a spent automation budget or treat preparation as completion. On exhaustion preserve the draft and report remaining findings with the exact recovery route; manual repair remains available under the existing policy. Coverage is not execution: tests/screenshots are requirements until genuine results exist. Keep the mapping in the artifact, not a pasted document or code dump in chat.
- Clause IDs: define once in brackets `[DEC-16-2:REQ-001]` (REQ|BEH|IFC|AC|CON + 3 digits); cite elsewhere in backticks without brackets.
- Scenario coverage: author `### S1 — <situation>` with Given/When/Then (each keyword once, in order) and a `## Scenario coverage` table (`Clause | Scenario | Outcome` where Outcome = success/failure/boundary/empty, Scenario = number only). Cover every behavior/AC and distinct invalid-input error cases from pinned facts.
- Specification: author `## Verification intent` (`Clause | Methods | Criterion`, one row/clause; Methods = test, visual, inspection). Use `test` alone for behavior/logic; add `visual` only when layout/styling/Figma fidelity requires a screenshot. AC Criterion = its own ID; visual/inspection REQ names an AC listing all its methods; test-only REQ uses `-`. Resolve ambiguity here.
- Executable rules: under each requirement that holds for every input, indent `For any:` and `Rule:` lines (e.g. `For any: integer n between 0 and 500` / `Rule: fee(n) >= 0`) and list its ID under `## Executable rules`; else write `None: <reason>` there.
- Reliable artifact authoring (avoid failed patches and wasted output tokens): if the target artifact already exists on disk (e.g. a prepared skeleton), prefer a whole-file overwrite tool rather than a single giant context-matched diff; never call `create_file` on an already-created file without overwriting, and never guess patch context lines from the prompt template preview. If you use a context-matched patch (`apply_patch` / `replace_string_in_file`), read the exact file on disk first and apply compact section-level hunks with exact 2–3 line verbatim anchors, preserving any existing `` managed comment blocks.
- Repository root: `.` (the verified current repository checkout)
- Work-item directory: `.sflow-state`
- Required artifact: `.sflow-state/artifacts/specification/spec.md`
- Authored content: at least 400 UTF-8 bytes; managed metadata and approved-input blocks do not count.
- Required Markdown headings: none beyond the configured template.
- Completion rule: replace every TODO, TBD, unresolved template marker, and configured forbidden placeholder; an unchanged prepared template is refused.
- Recovery rule: author substantive governed content; byte padding alone is not completion.
- Path boundary: Repository discovery stays within the selected checkout.
- Write scope: `artifact-only`
- Intelligence: world-model=`inherit`, AST=`available on request; ordinary repository file access is the default`, agent-briefs=`inherit`
- Approval authority groups: `product-approvers`
- Minimum distinct approvals: 1

## Prepared artifact on disk

Read `.sflow-state/artifacts/specification/spec.md` directly from disk before editing so your edits match the exact bytes on disk (including any SFlow-managed or scaffolded blocks).

# Pinned Story source

- Immutable source: `.sflow-state/source.json`
- SHA-256: `36813922e128aba66754b2d57d816de34fedfe64c0236e81ba8b89678051b6e4`
- Authority: this is the requested outcome. Later evidence may refine missing detail but may not silently contradict or replace it.
- Conflict recovery: confirm the intent change with the human. `specification` is not approved yet: record the human change in clarification and revise/review the scope draft normally. After its approval a later step can use `singularity-flow story intent-amendment propose --file <FILE> --reason "<REASON>"`. Never rewrite this pinned source.

```json
{
  "type": "manual",
  "id": "dec-16-2",
  "title": "evaluation groups 7 (copy)",
  "description": "I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata",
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

Projection: sha256:38d81370bf91d21404cde1506c674630dfb7cc95e895694983d94a795d2477b2. Read-only facts; not publication, submission or human approval.
Omitted or unavailable records are not zero failures or passing evidence. Inspect the linked immutable packet if more detail is needed.

No earlier step retained test results.

Correction routes (subject to their normal lifecycle and human authority checks):
- Copilot: `/sf-appeal`
- Shell: `singularity-flow appeal repair-plan --work-id dec-16-2 --phase specification --json`
- VS Code (model-free): `Command Palette: Singularity Flow: Resolve Phase Issues and Appeals`

- Copilot: `/sf-phase-documents specification`
- Shell: `singularity-flow phase show specification --json`
- VS Code (model-free): not available for this action

# Evidence consistency

Projection: sha256:422f21480289c7fe4b6c6573aeba6fdf94fc9a4eb45dafdcf50ed7368f8922e8
- Read-only retained facts; not a new run, clause acceptance, publication or approval.
- specification generation 0: no-retained-submission; no passing execution is established by this projection.

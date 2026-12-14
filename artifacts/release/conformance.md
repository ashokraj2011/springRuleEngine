<!-- singularity-flow:record-document sha256:e74084636e110a6d256aa150971d4a27f9c29ae2f4ec52444b73c7701bf24961 -->
# Release conformance — evaluation-groups-5

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `EVALUATION-GROUPS-5:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-5d6306a9aae9f2a2226f`: passed); source `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `EVALUATION-GROUPS-5:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-5d6306a9aae9f2a2226f`: passed); source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `EVALUATION-GROUPS-5:REQ-003` | through `EVALUATION-GROUPS-5:AC-001`; source no source path | matched |
| `EVALUATION-GROUPS-5:AC-001` | com.ruleengine.RuleEngineApiTest#groupEvaluationReturnsMatchesInInputOrder, run `TA-5d6306a9aae9f2a2226f`: passed; com.ruleengine.RuleEngineApiTest#groupEvaluationAcceptsEmptyRows, run `TA-5d6306a9aae9f2a2226f`: passed; com.ruleengine.RuleEngineApiTest#groupEvaluationRejectsInvalidRuleEvenWithEmptyRows, run `TA-5d6306a9aae9f2a2226f`: passed; inspection sign-off `WIT-001` (`src/test/java/com/ruleengine/RuleEngineApiTest.java`), confirmed by a person; source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |

## Constitution conformance

No constitution article requires evidence in this Story.

## Exceptions

None recorded.

## Deviations

None accepted at convergence.

## Self-approval disclosures

Recorded from the retained approvals. Keep every line.

- `implementation`: self-approved by ashokraj2011; not an independent review.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=ad63becfcc1cf4a24abdb9f2fbc8b03381ab3ea45a7d631a75bb978fca4e4898 status=captured projection=approved-summary representation-sha256=sha256:9a157917fae1f893204fac9cfeb0906d0968ae1dfb4b80be5c7b49d00982fb5b brief-sha256=65b90419697a7cffaf2c69fc459f1573c555738f644438d83a316fbf4e79e2e4 expansion=sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-5`
- Producer: `specification` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `dfacd38bea405af397d0bef419f7272147e48812e9bc6180593ce7671d319efa`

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

> Exact source expansion: `sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327`. Use `singularity-flow show sfref:v1:story:evaluation-groups-5:d98fef359a2e19845e479dbbc63a532dbe29d5990e2ac740f0a77ed1fb477327 --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=eb7c35d853314ebbba843d95c8212adb334a3598a52b0ff5b1d2c5b62573cf20 status=captured projection=approved-summary representation-sha256=sha256:ddf733592fdafdabbab78a074fbf519c7de677cc02ee20d8d3392750a1c7abd9 brief-sha256=43a1f2a9130ac01c274eaaa1f1cea2f3e6cf7b24d63d1a9675ce4f4473cc0936 expansion=sfref:v1:story:evaluation-groups-5:83da68b4cde546fa801644a5c732cb4477a2e8de2a08538e78141e25ee348199 -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-5`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `eb7c35d853314ebbba843d95c8212adb334a3598a52b0ff5b1d2c5b62573cf20`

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

> Exact source expansion: `sfref:v1:story:evaluation-groups-5:83da68b4cde546fa801644a5c732cb4477a2e8de2a08538e78141e25ee348199`. Use `singularity-flow show sfref:v1:story:evaluation-groups-5:83da68b4cde546fa801644a5c732cb4477a2e8de2a08538e78141e25ee348199 --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=fc037781fffc287910c44e908b51294833a489d09b463b2e67ccdca56e6c221d status=captured projection=full representation-sha256=sha256:4983d230e391c56e8ab5f73526ff3ee1aa5abd6bfcddb2721f0dbca826e32e48 expansion=sfref:v1:story:evaluation-groups-5:4c12209b83579245f81091330b20395d3a8f395e3f6dca159c9fa46fddbb48e8 -->

# evaluation-groups-5 — Implementation Summary

## Agent brief

Added `POST /api/evaluate/group` for one existing JSON rule and an ordered list of account rows, returning one Boolean match result per row. The service validates the rule and evaluates each row with the existing evaluator, preserving input order and existing endpoint contracts. Seeded JUnit tests exercise the account predicate and ordered mapping; empty rows remain valid.

## Changed components and decisions

- `src/main/java/com/ruleengine/api/RuleController.java`: added the group evaluation route for the planned request and result contract; clause comments explain the functional route coverage and ordered/empty result behavior (`EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`).
- `src/main/java/com/ruleengine/model/GroupEvaluationRequest.java`: added a required, validated rule and required rows list; empty lists remain allowed (`EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`).
- `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java`: added the ordered Boolean results response (`EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`).
- `src/main/java/com/ruleengine/service/RuleService.java`: added `evaluateGroup`, which validates the rule, evaluates each row with the existing evaluator, and collects `matched` values; clause comments explain the row predicate and order preservation (`EVALUATION-GROUPS-5:REQ-001`, `EVALUATION-GROUPS-5:REQ-002`).
- `src/test/java/com/ruleengine/RuleEngineApiTest.java`: added API cases for matching, empty rows, and invalid rules; seeded 200-iteration tests for row predicate behavior and ordered mapping; and a regression check that group evaluation does not request traces (`EVALUATION-GROUPS-5:AC-001`, `EVALUATION-GROUPS-5:REQ-002`).
- Kept the API additive and used plain JUnit 5 loops rather than adding a property-testing dependency. No files outside the approved plan were changed.

## Tests and operational notes

`mvn test` completed successfully: 10 tests, 0 failures, 0 errors. The suite covers the strict balance boundary (100 does not match; 101 can match), active versus inactive status, empty input, invalid rules, and seeded row-list comparisons. `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` reported one deterministic rule and one ambiguous clause; its emitted example required real function/input bindings, so the repository tests use the approved helper functions directly. No new runtime configuration or row limit was added; memory use scales with request and response size.

## Learnings to carry forward

 - When changing a strict numeric predicate, test the exact boundary and both predicate outcomes, because happy-path-only coverage can miss evaluation gaps. Check: the API tests assert balance 100 fails, balance 101 with active status passes, and inactive status fails.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The approved specification requires one Boolean result per row but does not choose an API contract. The repository currently has `POST /api/evaluate` for one rule and one data map, and `/api/evaluate/batch` for several rules against one data map. Which interface should the plan target? I recommend an additive endpoint so existing contracts remain unchanged. _(version 1)_
  - **Answer:** Add POST /api/evaluate/group; accept one rule and rows; return ordered Boolean results
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:evaluation-groups-5:4c12209b83579245f81091330b20395d3a8f395e3f6dca159c9fa46fddbb48e8`. Use `singularity-flow show sfref:v1:story:evaluation-groups-5:4c12209b83579245f81091330b20395d3a8f395e3f6dca159c9fa46fddbb48e8 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

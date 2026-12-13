# Specification — evaluation-groups-5

## Agent brief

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

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `EVALUATION-GROUPS-5:REQ-001` | S1 | success |
| `EVALUATION-GROUPS-5:REQ-001` | S1 | failure |
| `EVALUATION-GROUPS-5:REQ-002` | S2 | success |
| `EVALUATION-GROUPS-5:REQ-002` | S2 | empty |
| `EVALUATION-GROUPS-5:REQ-003` | S1 | success |
| `EVALUATION-GROUPS-5:AC-001` | S1 | success |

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

## Executable rules

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `EVALUATION-GROUPS-5:REQ-001` | test | - |
| `EVALUATION-GROUPS-5:REQ-002` | test | - |
| `EVALUATION-GROUPS-5:REQ-003` | inspection | `EVALUATION-GROUPS-5:AC-001` |
| `EVALUATION-GROUPS-5:AC-001` | test, inspection | `EVALUATION-GROUPS-5:AC-001` |

## Non-functional requirements

None: the request specifies no latency, throughput, availability, accessibility, privacy, or retention target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

 - The recorded clarification defines one tuple as one account row and requires independent evaluation with a Boolean result per row.
 - “Rule grammar” refers to the project's existing JSON RuleDefinition/ConditionNode structure; no separate textual rule syntax is introduced by this specification.
 - Empty input follows collection semantics and produces an empty result collection.

## Out of scope

 - No UI, persistence, rule-authoring interface, new authorization policy, or separate textual grammar.
 - No change to existing rule evaluation behavior beyond evaluating each supplied tuple independently for this account rule.

## Sources

- Pinned Story source: `.sflow-state/source.json` (requested outcome and Maven/rule-grammar functional-test criterion).
- Recorded clarification: `.sflow-state/context/clarifications-specification-gen1.json` (one tuple per account row, independent row evaluation, Boolean result, existing grammar and example coverage).
- Repository evidence: `src/main/java/com/ruleengine/model/RuleDefinition.java`, `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/api/RuleController.java`, and `pom.xml`.
- No supporting documents were offered.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The approved specification requires one Boolean result per row but does not choose an API contract. The repository currently has `POST /api/evaluate` for one rule and one data map, and `/api/evaluate/batch` for several rules against one data map. Which interface should the plan target? I recommend an additive endpoint so existing contracts remain unchanged. _(version 1)_
  - **Answer:** Add POST /api/evaluate/group; accept one rule and rows; return ordered Boolean results
<!-- singularity-flow:planning-clarifications:end -->

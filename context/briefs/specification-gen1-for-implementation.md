# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `evaluation-groups-5`
- Producer: `specification` generation 1
- Consumer: `implementation`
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

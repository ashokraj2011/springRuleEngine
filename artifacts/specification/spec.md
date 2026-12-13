# Specification — eval-ccre

## Agent brief

The rule-engine user needs to evaluate account-attribute tuples row by row against an evaluation group. A row matches only when every condition in the group matches that same row; produce a result for each row. The agreed example grammar includes `balance > 100` conjoined with `status = active`. Keep the group evaluation and results tied to input rows. The pinned acceptance criteria also require Maven tests and functional tests based on a rule grammar. This specification does not define a UI, a new persistence model, broader operators, or invalid-input behavior.

## Actors

The rule-engine user supplies the tuples and evaluation group and consumes the row-wise results. No other actor or administrative authority is established by the Story.

## User scenarios

### S1 — Evaluate account tuples against a condition group

**Priority:** P1
**Actor:** Rule-engine user
**Context:** The user has account-attribute tuples and an evaluation group using the agreed example conditions.

- **Given** account-attribute tuples including one row with balance greater than 100 and active status and another row that does not satisfy both conditions, together with the group `balance > 100 AND status = active`
  **When** the user evaluates the group
  **Then** the engine produces a result for each input row, and a row matches only if both conditions hold for that same row; conditions are not combined across different rows.

### S2 — Additional situations

**Priority:** P2

Not applicable: the pinned Story and recorded clarification describe one row-wise evaluation situation; no separate user flow is established.

## Failure and empty states

- **Empty:** No tuple rows are supplied; behavior is unspecified by the Story.
- **Failure:** No dependency or failure behavior is specified by the Story.
- **Partial:** No partial-processing behavior is specified by the Story.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `EVAL-CCRE:REQ-001` | S1 | success |
| `EVAL-CCRE:REQ-001` | S1 | boundary |
| `EVAL-CCRE:REQ-002` | S1 | success |
| `EVAL-CCRE:REQ-003` | S1 | success |
| `EVAL-CCRE:AC-001` | S1 | success |

## Permissions

Not applicable: the Story specifies evaluation behavior for a rule-engine user and establishes no permission model or privileged operation.

## Boundary conditions

No limits, sizes, counts, or timeouts are specified by the Story. Behavior for an empty tuple collection is unspecified.

## Requirements

- An evaluation group MUST evaluate each input row independently. A row matches only when every condition in the group is true for that same row; conditions from different rows MUST NOT be combined. *(S1)* [EVAL-CCRE:REQ-001]
    For any: a row with balance `b` and status `s`
    Rule: rowMatches == (b > 100 AND s == "active")
- The evaluation input MUST support account-attribute tuples containing balance and status, and evaluation MUST produce a corresponding match result for every input row. *(S1)* [EVAL-CCRE:REQ-002]
    For any: an input collection with `n` rows
    Rule: numberOfResults == n
- The rule grammar MUST support the confirmed example `balance > 100 AND status = active`, with the comparison and conjunction applied to each row as specified above. The rule grammar MUST be covered by Maven tests and functional tests. [scope:SRI-e2761826092c] *(S1)* [EVAL-CCRE:REQ-003]

- Maven tests and functional tests MUST exercise the example rule grammar and verify row-wise results, including a row that satisfies both conditions and a row that does not. *(S1)* [EVAL-CCRE:AC-001]

## Executable rules

`EVAL-CCRE:REQ-001`, `EVAL-CCRE:REQ-002`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `EVAL-CCRE:REQ-001` | test | - |
| `EVAL-CCRE:REQ-002` | test | - |
| `EVAL-CCRE:REQ-003` | test | - |
| `EVAL-CCRE:AC-001` | test | `EVAL-CCRE:AC-001` |

## Non-functional requirements

None: the pinned Story and recorded clarification specify no non-functional requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The tuple is treated as one account record with balance and status fields, and the evaluation result is associated with each input row. The Story does not define names or types for any other tuple fields. An empty input collection and invalid rule or tuple behavior remain unspecified.

## Out of scope

This change does not define a user interface, rule persistence or authoring workflow, operators beyond the confirmed example grammar, cross-row aggregation, or behavior for empty input and invalid rules or tuples.

## Sources

Pinned Story: `.sflow-state/source.json` (description and acceptance criteria). Clarifications recorded for specification generation 1: evaluation group conditions match within the same row; the input consists of tuples and returns a result per row; the example grammar is `balance > 100 AND status = active`. No supporting documents were supplied.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should the new row-wise evaluation fit the existing endpoints? _(version 1)_
  - **Answer:** Add a dedicated endpoint accepting one existing rule and multiple rows (recommended proposal); preserve current endpoints unchanged.
- **Q-002:** The current API models data as JSON objects. What should each row look like? _(version 1)_
  - **Answer:** A JSON object per row with named attributes; identify each row by its position (recommended proposal).
<!-- singularity-flow:planning-clarifications:end -->

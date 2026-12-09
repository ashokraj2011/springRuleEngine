# Specification — opus

## Agent brief

Add a `cos` operator to the rule engine expression library. Rule authors can use `cos(value)` in rules, where `value` is an angle expressed in radians and the result is numeric. Rule executors receive the numeric result when evaluation succeeds. Missing or non-numeric values produce an evaluation error. Existing actor permissions remain unchanged. Unit tests must cover normal inputs, a zero-degree-equivalent radian input, and invalid inputs.

## Actors

- **Rule author:** Creates or edits rules that use expression operators, including `cos(value)`.
- **Rule executor:** Evaluates a rule containing `cos(value)` and receives the normal evaluation outcome or an evaluation error.

## User scenarios

### S1 — Evaluate cosine for a numeric radian input

**Priority:** P1
**Actor:** Rule executor
**Context:** A rule contains `cos(value)` and the expression has a numeric radian input.

- **Given** a rule expression is evaluating `cos(value)` and `value` is numeric
  **When** the rule executor evaluates the expression
  **Then** the rule engine returns the numeric cosine result

- **Given** a rule expression is evaluating `cos(value)` and `value` is `0`
  **When** the rule executor evaluates the expression
  **Then** the rule engine returns `1`

### S2 — Reject an invalid cosine input

**Priority:** P1
**Actor:** Rule executor
**Context:** A rule contains `cos(value)` but the input is missing or non-numeric.

- **Given** a rule expression is evaluating `cos(value)` and the input is missing or non-numeric
  **When** the rule executor evaluates the expression
  **Then** the rule engine returns an evaluation error and does not return a numeric cosine result

## Failure and empty states

- **Empty:** A missing input for `cos(value)` is treated as an invalid input and produces an evaluation error.
- **Failure:** A non-numeric input produces an evaluation error from the existing rule-evaluation mechanism.
- **Partial:** No partial cosine result is produced when input validation fails.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `OPUS:REQ-001` | S1 | success |
| `OPUS:REQ-002` | S1 | success |
| `OPUS:AC-001` | S1 | success |
| `OPUS:AC-002` | S1 | boundary |
| `OPUS:AC-003` | S2 | failure |

## Permissions

- Rule authors may add `cos(value)` wherever existing expression syntax permits rule operators; no new role or permission is introduced.
- Rule executors may evaluate rules containing `cos(value)` under the same permissions used for other rule expressions.
- No permission restriction changes the visibility or availability of the operator.

## Boundary conditions

- Cosine inputs are interpreted in radians only.
- `cos(value)` accepts a numeric value and returns a numeric value.
- `cos(0)` returns `1`.
- Missing or non-numeric inputs produce an evaluation error.
- Degrees are not accepted as a separate unit interpretation.
- The pinned source does not specify a numeric input limit or precision rule; this specification does not add one.

## Requirements

- The rule engine shall expose `cos(value)` as an expression operator usable by existing rule authors. *(S1)* [OPUS:REQ-001]
- When supplied a numeric radian input, the operator shall return the numeric cosine result. *(S1)* [OPUS:REQ-002]
- When supplied a missing or non-numeric input, the rule engine shall produce an evaluation error rather than a numeric result. *(S2)* [OPUS:AC-003]
- Unit tests shall cover normal numeric inputs, the zero radian input, and invalid inputs. *(S1, S2)* [OPUS:AC-001] [scope:SRI-302075ced360]
- The unit test suite shall verify the expected numeric result for a representative numeric radian input. *(S1)* [OPUS:AC-002]

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `OPUS:REQ-001` | test | `OPUS:AC-001` |
| `OPUS:REQ-002` | test | `OPUS:AC-002` |
| `OPUS:AC-001` | test | `OPUS:AC-001` |
| `OPUS:AC-002` | test | `OPUS:AC-002` |
| `OPUS:AC-003` | test | `OPUS:AC-003` |

## Non-functional requirements

None: this Story requests operator behavior and unit-test coverage, and the pinned evidence specifies no measurable performance, availability, privacy, accessibility, retention, or throughput requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing rule-expression implementation has a convention for evaluating operators and propagating evaluation errors, so this specification does not define a new error payload or error text.
- The numeric cosine result uses the rule engine's existing numeric result representation.
- Integration and visual testing are out of scope unless a later approved phase defines an affected interface or presentation.

## Out of scope

- Degree-based cosine interpretation.
- Multiple or alternate cosine function names.
- Numeric precision and rounding policies not established by existing rule-engine behavior.
- Integration-test setup, visual testing, and unrelated rule-engine operators.
- Changes to actor permissions or new administrative roles.

## Sources

- Pinned Story source: `opus` (`.sflow-state/source.json`)
- `- Unit tests` [scope:SRI-302075ced360]
- Human clarification, specification generation 1: radians-only input, `cos(value)` numeric result, evaluation errors for missing or non-numeric inputs, existing actor permissions, and unit tests for normal, zero, and invalid inputs.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase has no general expression parser; operators are currently leaf comparisons. Please settle how cos(value) should attach to a rule expression. _(version 1)_
  - **Answer:** A comparison operator named COS that transforms the actual field value and compares it numerically
<!-- singularity-flow:planning-clarifications:end -->

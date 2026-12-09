# Specification — atfer-opt

## Agent brief

Add a cosine operator to the rule engine. The operator is a library function with signature `float cos(float angle)`: it accepts an angle in radians as a float and returns a float result. Unit tests are required. No other behavior or constraints were specified.

## Actors

- Rule-engine integrator: invokes the cosine function from rule-engine code; no additional authority or user role was specified.

## User scenarios

### S1 — Evaluate the cosine of an angle in a rule

**Priority:** P1
**Actor:** Rule-engine integrator
**Context:** The rule engine provides the cosine function.

- **Given** a float angle expressed in radians
  **When** rule-engine code calls `cos(angle)`
  **Then** the function returns the cosine result as a float.

## Failure and empty states

- **Empty:** Not applicable: this function does not operate on a record collection.
- **Failure:** No failure behavior was specified in the request or clarification.
- **Partial:** Not applicable: the requested operation returns one float result.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `ATFER-OPT:REQ-001` | S1 | success |
| `ATFER-OPT:AC-001` | S1 | success |

## Permissions

Not applicable: no access-control behavior or distinct user authority was specified for this library function.

## Boundary conditions

The input is a float angle in radians and the result is a float. No additional boundary behavior, limits, or special-value handling was specified.

## Requirements

- Provide a callable `float cos(float angle)` function that accepts its angle in radians and returns the cosine result as a float. *(S1)* [ATFER-OPT:REQ-001]
- Unit tests verify the `float cos(float angle)` function accepts a radian angle as a float and returns a float cosine result. *(S1)* [ATFER-OPT:AC-001] [scope:SRI-302075ced360]

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `ATFER-OPT:REQ-001` | test | - |
| `ATFER-OPT:AC-001` | test | `ATFER-OPT:AC-001` |

## Non-functional requirements

None for this change.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

None.

## Out of scope

No behavior beyond the cosine function's stated signature, radian input, float result, and unit-test coverage is specified.

## Sources

- Pinned Story source: `.sflow-state/source.json` — requests adding the cosine operator and specifies unit tests.
- Human clarification for specification generation 1: the input is a radian angle represented as a float, the result is a float, and the method is `float cos(float angle)`.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Where should cosine be exposed? _(version 1)_
  - **Answer:** standalone
<!-- singularity-flow:planning-clarifications:end -->

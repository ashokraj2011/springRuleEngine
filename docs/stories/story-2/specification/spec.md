# Specification — story-2

## Agent brief

Add a cosine function to the rule engine's existing expression-function surface. The function accepts an input in radians and returns its standard cosine value. Verify the behavior with unit tests. No broader interface, permission model, or numeric limits are specified.

## Actors

The rule-expression evaluator invokes supported functions; no human actor or authorization behavior is specified.

## User scenarios

### S1 — Evaluate cosine in a rule expression

**Priority:** P1
**Actor:** Rule-expression evaluator
**Context:** The expression uses the existing function-call syntax supported by the rule engine.

- **Given** a supported rule expression calls `cos(x)` with `x` in radians
  **When** the rule engine evaluates the expression
  **Then** the function returns the standard cosine of `x`.

## Failure and empty states

- **Empty:** Not applicable: this function does not manage a collection of records.
- **Failure:** No additional failure behavior is specified for this function.
- **Partial:** Not applicable: evaluating the function returns one numeric result.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `STORY-2:REQ-001` | S1 | success |
| `STORY-2:AC-001` | S1 | success |

## Permissions

Not applicable: no actor permissions or authorization changes are requested.

## Boundary conditions

No limits, sizes, counts, or timeouts are specified for this change.

## Requirements

- The rule engine supports `cos(x)` wherever its rule expressions currently support functions; `x` is interpreted in radians and the result is the standard cosine value. This covers the requested cosine operator and its unit-test scope. [scope:SRI-302075ced360] *(S1)* [STORY-2:REQ-001]

- A focused unit test verifies that evaluating `cos(x)` for a radian input returns the standard cosine result. *(S1)* [STORY-2:AC-001]

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `STORY-2:REQ-001` | test | - |
| `STORY-2:AC-001` | test | `STORY-2:AC-001` |

## Non-functional requirements

None for this change.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The existing rule-expression function-call syntax is the intended way to invoke the new function.

## Out of scope

No other trigonometric functions, expression syntax changes, user-interface changes, or authorization changes are included.

## Sources

No supporting documents. Pinned Story source: `.sflow-state/source.json` (`story-2`).

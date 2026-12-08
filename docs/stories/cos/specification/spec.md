# Specification — cos

## Agent brief

Add a cosine operation to the rule engine's established operator convention. It accepts an angle in degrees and produces the cosine as a float through a numeric result path, not as a boolean condition result. Unit tests verify representative degree inputs and float results.

## Actors

The rule author or caller supplies an angle through the engine's established operator convention. The implementation and test author provide the numeric result; no separate authorization roles are specified.

## User scenarios

### S1 — Evaluate cosine as a numeric result

**Priority:** P1
**Actor:** Rule author or caller
**Context:** The rule engine's established operator convention is used to request the cosine of an angle.

- **Given** an angle supplied in degrees
  **When** the cosine operation evaluates that angle
  **Then** it returns the angle's cosine as a float through a numeric result path, not a boolean match result.

- **Given** the engine's established operator convention is used
  **When** the caller requests cosine evaluation
  **Then** the operation is available through that convention and produces the numeric result.

### S2 — Verify cosine with unit tests

**Priority:** P2
**Actor:** Test author
**Context:** The cosine operation is available to the rule engine.

- **Given** representative angles of 0, 60, and 90 degrees
  **When** unit tests evaluate cosine
  **Then** the results are respectively 1.0, 0.5, and 0.0, each represented as a float.

## Failure and empty states

- **Empty:** Not applicable: cosine evaluation does not depend on a collection of records.
- **Failure:** No failure behavior is specified by the pinned request or clarification.
- **Partial:** Not applicable: the requested operation returns one numeric result.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `COS:REQ-001` | S1 | success |
| `COS:REQ-002` | S1 | success |
| `COS:AC-001` | S2 | success |

## Permissions

Not applicable: this numeric operation has no authorization or role-based access behavior specified.

## Boundary conditions

The input angle is expressed in degrees and the result is a float. No input range, precision threshold, or timeout is specified by the pinned request or clarification.

## Requirements

- The cosine operation accepts an angle in degrees and returns its cosine as a float through a numeric result path, rather than a boolean condition result. *(S1)* [COS:REQ-001]
- The cosine operation is invoked through the rule engine's established operator convention. *(S1)* [COS:REQ-002]

- Unit tests verify float results of 1.0, 0.5, and 0.0 for inputs of 0, 60, and 90 degrees respectively. *(S2)* [COS:AC-001] [scope:SRI-302075ced360]

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `COS:REQ-001` | test | - |
| `COS:REQ-002` | test | - |
| `COS:AC-001` | test | `COS:AC-001` |

## Non-functional requirements

None for this change.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The named `cos` operation means the standard mathematical cosine function; its input is in degrees and its numeric result is a float, as clarified by the requester.

## Out of scope

This change does not define cosine as a boolean comparison operator. Additional trigonometric operations and unrequested input-range, precision, and error-handling policies are out of scope.

## Sources

No supporting documents were supplied.

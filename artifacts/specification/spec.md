# Specification — cluade-2

## Agent brief

Provide a reusable library/domain method for rule evaluation to calculate one central-tendency value from a non-empty list of finite numeric values. The caller selects MEAN, MODE, or MEDIAN. MEAN is the arithmetic mean; MODE selects the most frequent value, breaking ties by returning the smallest tied value; MEDIAN is the middle sorted value or the average of the two middle values. An empty list is rejected as invalid input using existing project conventions. Focused unit tests verify the method and its specified behavior. No UI or external endpoint is requested.

## Actors

- **Rule evaluation component:** invokes the library/domain method with a selected central-tendency type and values, then uses the returned value to evaluate a rule.

## User scenarios

### S1 — Rule evaluation needs a central-tendency value

**Priority:** P1
**Actor:** Rule evaluation component
**Context:** A non-empty list of finite numeric values is available.

- **Given** a non-empty list of finite numeric values
  **When** the caller selects MEAN, MODE, or MEDIAN
  **Then** the method returns the corresponding central-tendency value for use in rule evaluation.

### S2 — MODE has tied most-frequent values

**Priority:** P2
**Actor:** Rule evaluation component
**Context:** Two or more values share the highest frequency in the list.

- **Given** a non-empty finite numeric list with multiple tied modes
  **When** the caller selects MODE
  **Then** the method returns the smallest value among the tied modes.

### S3 — An empty list is supplied

**Priority:** P1
**Actor:** Rule evaluation component
**Context:** No values are available.

- **Given** an empty list
  **When** the caller invokes the method
  **Then** the method rejects the input as invalid using existing project conventions.

### S4 — Unit tests verify the method

**Priority:** P1
**Actor:** Developer
**Context:** The method is implemented.

- **Given** the supported central-tendency method
  **When** its focused unit tests run
  **Then** the tests verify the supported calculations, tie handling, even-sized median, and empty-list rejection.

## Failure and empty states

- **Empty:** An empty values list is rejected as invalid input, with the exact error form following existing project conventions.
- **Failure:** No dependency or service failure behavior is specified for this library/domain method.
- **Partial:** Not applicable: the method returns one computed value or rejects invalid empty input; no partial result is requested.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `CLUADE-2:REQ-001` | S1 | success |
| `CLUADE-2:REQ-002` | S1 | success |
| `CLUADE-2:REQ-002` | S2 | boundary |
| `CLUADE-2:REQ-003` | S3 | failure |
| `CLUADE-2:REQ-004` | S4 | success |
| `CLUADE-2:AC-001` | S4 | success |

## Permissions

Not applicable: the requested reusable method is an internal library/domain capability and no authorization boundary is specified.

## Boundary conditions

- The method accepts a non-empty list of finite numeric values. An empty list is rejected as invalid input (S3); exact error form follows existing project conventions.
- The supported selector values are MEAN, MODE, and MEDIAN. Other selector values are outside the requested scope; their behavior is unspecified.

## Requirements

- A reusable library/domain method accepts a central-tendency selector (MEAN, MODE, or MEDIAN) and a non-empty list of finite numeric values, and returns one value for rule evaluation. *(S1)* [CLUADE-2:REQ-001]
- The method computes MEAN as the arithmetic mean, MODE as a most-frequent value (choosing the smallest value when the highest frequency is tied), and MEDIAN as the middle sorted value for odd-sized lists or the average of the two middle sorted values for even-sized lists. *(S1, S2)* [CLUADE-2:REQ-002]
    For any: finite numeric value x
    Rule: centralTendency(MEAN, [x]) == x
- The method rejects an empty list as invalid input, following existing project conventions for the error form. *(S3)* [CLUADE-2:REQ-003]
- Focused unit tests verify all three calculations, tied-MODE selection, even-sized MEDIAN, and empty-list rejection. *(S4)* [CLUADE-2:REQ-004] [scope:SRI-302075ced360]

- Focused unit tests pass for MEAN, MODE (including a tie), MEDIAN (including an even-sized list), and rejection of an empty list. *(S4)* [CLUADE-2:AC-001]

## Executable rules

`CLUADE-2:REQ-002`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `CLUADE-2:REQ-001` | test | - |
| `CLUADE-2:REQ-002` | test | - |
| `CLUADE-2:REQ-003` | test | - |
| `CLUADE-2:REQ-004` | test | - |
| `CLUADE-2:AC-001` | test | `CLUADE-2:AC-001` |

## Non-functional requirements

None: the request specifies library behavior and unit-test evidence, with no measurable non-functional target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

None: the method behavior and input domain are stated in the pinned request and recorded clarification.

## Out of scope

- No UI, external endpoint, or additional central-tendency selector is requested.
- Behavior for non-finite or non-numeric inputs and unsupported selector values is not specified by the Story.

## Sources

- Pinned Story source: `.sflow-state/source.json` — requested central-tendency method and unit-test acceptance criterion.
- Recorded clarification: specification generation 1 — library/domain exposure, finite numeric non-empty input, smallest-value MODE tie-break, empty-list rejection, and even-sized MEDIAN averaging.
- No supporting documents were supplied.

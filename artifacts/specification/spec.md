# Specification — after-fix-2

## Agent brief

Create a new statistical evaluator class with a central-tendency method that accepts MEAN, MODE, or MEDIAN and a list of numeric values, then returns the corresponding result for use in rule evaluation. The method is a library-level capability; concrete rule-engine integration is out of scope. An empty list is rejected. MODE returns every equally frequent value, and MEDIAN averages the two middle values for an even-sized list. Unit tests are required.

## Actors

The rule-evaluation caller invokes the statistical evaluator and consumes its returned result. This Story specifies the evaluator's method behavior, not caller permissions or rule-engine integration.

## User scenarios

### S1 — Evaluating the mean of numeric values

**Priority:** P1
**Actor:** Rule-evaluation caller
**Context:** A non-empty list of numeric values is available.

- **Given** a non-empty list of numeric values
  **When** the caller requests MEAN
  **Then** the evaluator returns their arithmetic mean as a numeric result without forcing integer rounding.

### S2 — Evaluating the mode of numeric values

**Priority:** P2

- **Given** a non-empty list of numeric values
  **When** the caller requests MODE
  **Then** the evaluator returns the value or values with the highest frequency, including every tied mode.

### S3 — Evaluating the median of numeric values

**Priority:** P2

- **Given** a non-empty list of numeric values
  **When** the caller requests MEDIAN
  **Then** the evaluator returns the middle value for an odd count, or the average of the two middle values for an even count.

### S4 — Rejecting an empty value list

**Priority:** P1

- **Given** an empty list
  **When** the caller requests any supported central-tendency type
  **Then** the evaluator rejects the input with an error.

## Failure and empty states

- **Empty:** An empty values list is rejected with an error; no particular error wording is specified.
- **Failure:** Not applicable: this evaluator has no external dependency specified by the Story.
- **Partial:** Not applicable: each method call returns a result or rejects its input.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `AFTER-FIX-2:REQ-001` | S1 | success |
| `AFTER-FIX-2:REQ-002` | S1 | success |
| `AFTER-FIX-2:REQ-003` | S2 | success |
| `AFTER-FIX-2:REQ-004` | S3 | success |
| `AFTER-FIX-2:REQ-005` | S4 | failure |
| `AFTER-FIX-2:AC-001` | S1 | success |
| `AFTER-FIX-2:AC-001` | S2 | success |
| `AFTER-FIX-2:AC-001` | S3 | success |
| `AFTER-FIX-2:AC-001` | S4 | failure |

## Permissions

Not applicable: this library-level evaluator has no access-control behavior in the pinned request.

## Boundary conditions

The input is a list of numeric values. An empty list is rejected as specified in `AFTER-FIX-2:REQ-005`. No maximum list size, numeric range, or timeout is specified.

## Requirements

- A new statistical evaluator class exposes a method that accepts one of MEAN, MODE, or MEDIAN and a list of numeric values, and returns the selected result. *(S1, S2, S3)* [AFTER-FIX-2:REQ-001]
- For a non-empty numeric list, MEAN returns the arithmetic mean as a numeric result without forcing integer rounding. *(S1)* [AFTER-FIX-2:REQ-002]
    | Type | Values | Expected result |
    |---|---|---|
    | MEAN | "2, 4" | 3 |
- For a non-empty numeric list, MODE returns all values having the greatest frequency. *(S2)* [AFTER-FIX-2:REQ-003]
    | Type | Values | Expected result |
    |---|---|---|
    | MODE | "1, 2, 2, 3" | 2 |
    | MODE | "1, 1, 2, 2" | "1, 2" |
- For a non-empty numeric list, MEDIAN returns its middle value for an odd count and the average of its two middle values for an even count. *(S3)* [AFTER-FIX-2:REQ-004]
    | Type | Values | Expected result |
    |---|---|---|
    | MEDIAN | "1, 2, 3" | 2 |
    | MEDIAN | "1, 2, 3, 4" | 2.5 |
- For any supported type, an empty values list is rejected with an error. *(S4)* [AFTER-FIX-2:REQ-005]
- Unit tests verify the evaluator's supported types, results, tied modes, even-sized median, and empty-list rejection, covering the Story's acceptance criterion `- unit tests`.

- The unit tests pass for each supported central-tendency type, including tied modes, an even-sized median, and empty-list rejection. [scope:SRI-302075ced360] *(S1, S2, S3, S4)* [AFTER-FIX-2:AC-001]

## Executable rules

`AFTER-FIX-2:REQ-002`, `AFTER-FIX-2:REQ-003`, `AFTER-FIX-2:REQ-004`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `AFTER-FIX-2:REQ-001` | test | - |
| `AFTER-FIX-2:REQ-002` | test | - |
| `AFTER-FIX-2:REQ-003` | test | - |
| `AFTER-FIX-2:REQ-004` | test | - |
| `AFTER-FIX-2:REQ-005` | test | - |
| `AFTER-FIX-2:AC-001` | test | `AFTER-FIX-2:AC-001` |

## Non-functional requirements

None: this Story specifies no non-functional requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The method accepts numeric values as clarified by the person. No limits on their range or the number of values were specified; behavior for such unmentioned limits is not part of this Story.

## Out of scope

Concrete integration with the rule engine, user interfaces, persistence, and access control are out of scope.

## Sources

No supporting documents were provided.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The method takes one type and one list, but MODE may return multiple tied values. Which Java return contract should it use? _(version 1)_
  - **Answer:** List<BigDecimal> for every type; MEAN/MEDIAN return one element, MODE returns all tied values
- **Q-002:** Which exception should the standalone evaluator throw for an empty list? _(version 1)_
  - **Answer:** IllegalArgumentException
- **Q-003:** The existing numeric utility normalizes numbers to BigDecimal. For a mean such as 1, 2, 2, BigDecimal cannot represent the exact repeating decimal 1.666…; choosing a precision affects the public result. What should the evaluator do? _(version 1)_
  - **Answer:** Use MathContext.DECIMAL128 (34 significant digits, HALF_EVEN)
<!-- singularity-flow:planning-clarifications:end -->

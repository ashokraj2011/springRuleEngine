# Specification — after-fix1

## Agent brief

Provide a library-level statistical evaluator as a new class that accepts a central-tendency type (MEAN, MODE, or MEDIAN) and a list of numeric values, returning the corresponding value for rule evaluation. Unit tests must verify the supported calculations and rejection of empty or nonnumeric input. Fractional results remain precise; when MODE has tied most-frequent values, any tied value is acceptable.

## Actors

- Rule evaluator: invokes the statistical evaluator and consumes its returned value. The pinned request identifies rule evaluation as the use; it does not prescribe evaluator or caller names.
- Library caller/test: supplies the selected type and numeric values; tests verify the result and invalid-input behavior.

## User scenarios

### S1 — Calculate a requested central tendency for rule evaluation

**Priority:** P1
**Actor:** Rule evaluator or library caller
**Context:** A non-empty list of numeric values is available.

- **Given** numeric values and a request for MEAN, MODE, or MEDIAN
  **When** the statistical evaluator is called
  **Then** it returns the requested central-tendency value, with fractional results retained precisely; for a MODE tie, it may return any tied value.

### S2 — Reject an empty values list

**Priority:** P1
**Actor:** Library caller
**Context:** No values are supplied.

- **Given** an empty list
  **When** the statistical evaluator is called
  **Then** it rejects the input with a documented error.

### S3 — Reject values outside the supported numeric domain

**Priority:** P1
**Actor:** Library caller
**Context:** The input list contains a nonnumeric value.

- **Given** a list containing a nonnumeric value
  **When** the statistical evaluator is called
  **Then** it rejects the input with a documented error.

## Failure and empty states

- **Empty:** An empty values list is rejected with a documented error; no result is returned.
- **Failure:** Nonnumeric input is rejected with a documented error; no result is returned.
- **Partial:** Not applicable: this synchronous library calculation returns one value or rejects the input.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `AFTER-FIX1:REQ-001` | S1 | success |
| `AFTER-FIX1:REQ-002` | S1 | success |
| `AFTER-FIX1:REQ-003` | S1 | success |
| `AFTER-FIX1:REQ-004` | S1 | success |
| `AFTER-FIX1:REQ-005` | S2 | empty |
| `AFTER-FIX1:REQ-005` | S3 | failure |
| `AFTER-FIX1:AC-001` | S1 | success |
| `AFTER-FIX1:AC-001` | S2 | empty |
| `AFTER-FIX1:AC-001` | S3 | failure |

## Permissions

Not applicable: this library calculation has no user roles or authorization behavior specified.

## Boundary conditions

The evaluator accepts numeric values only. Empty input and nonnumeric values are rejected with a documented error. The request and answers specify no further list-size, numeric-range, NaN, or infinity behavior.

## Requirements

- A new statistical-evaluator class accepts a central-tendency type and a list of numeric values for use in rule evaluation. *(S1)* [AFTER-FIX1:REQ-001]
- For MEAN, the evaluator returns the arithmetic mean of the supplied values and retains fractional results precisely. *(S1)* [AFTER-FIX1:REQ-002]
- For MEDIAN, the evaluator returns the middle value when the sorted list has odd length, or the precise arithmetic mean of the two middle values when it has even length. *(S1)* [AFTER-FIX1:REQ-003]
- For MODE, the evaluator returns a value with the highest frequency; if multiple values tie, any tied value is acceptable. *(S1)* [AFTER-FIX1:REQ-004]
- The evaluator rejects an empty list or a list containing a nonnumeric value with a documented error and returns no statistical result. *(S2)* [AFTER-FIX1:REQ-005]

- Unit tests verify MEAN, MODE, and MEDIAN outcomes, including a fractional result and tied MODE, and verify rejection of empty and nonnumeric inputs. The pinned acceptance criterion is `- unit tests` [scope:SRI-302075ced360]. *(S1, S2)* [AFTER-FIX1:AC-001]

## Executable rules

None: numeric examples and input sizes are unspecified; each algorithm and input rejection is verified by unit tests against representative cases.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `AFTER-FIX1:REQ-001` | test | - |
| `AFTER-FIX1:REQ-002` | test | - |
| `AFTER-FIX1:REQ-003` | test | - |
| `AFTER-FIX1:REQ-004` | test | - |
| `AFTER-FIX1:REQ-005` | test | - |
| `AFTER-FIX1:AC-001` | test | `AFTER-FIX1:AC-001` |

## Non-functional requirements

None: the pinned request and recorded answers specify no non-functional requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

None: numeric-only input, rejection behavior, MODE tie handling, and fractional precision were confirmed in the specification clarification checkpoint.

## Out of scope

No user interface, rule-engine integration changes beyond providing the evaluator result, alternate value types, or additional statistical measures are specified.

## Sources

No supporting documents. Pinned Story source: `.sflow-state/source.json` (description and `- unit tests` acceptance criterion); specification generation 1 clarification responses recorded for this Story.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** I inspected the current Java rule-evaluation surfaces. `RuleEvaluator` evaluates comparison operators over a resolved field and has no aggregation hook; `ComparisonOperator` defines the current rule operators. The specification says the statistical result is for rule evaluation but does not state whether the new class is only a callable library helper or must be wired into rule definitions. That choice changes scope and affected interfaces. Which intended boundary should the plan use? _(version 1)_
  - **Answer:** standalone
- **Q-002:** One implementation-facing detail remains after inspecting the Java code: `ValueComparator` normalizes numeric inputs to `BigDecimal`, while a MEAN such as 1/3 is a recurring decimal. The approved specification requires fractional results without rounding to integers but does not choose a Java return type or recurring-decimal precision policy. Which API should the plan target? _(version 1)_
  - **Answer:** bigdecimal-decimal128
<!-- singularity-flow:planning-clarifications:end -->

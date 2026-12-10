# Specification — avereage

## Agent brief

Provide a central-tendency operation for the rule engine. A caller selects MEAN, MEDIAN, or MODE and supplies a list of decimal numbers; the operation returns one decimal result for valid input, and that result is available to the existing rule-evaluation flow. Empty input or an undefined result must fail clearly rather than yield a fabricated number. MODE ties resolve to the smallest tied value. No additional interface or behavior is requested.

## Actors

- **Rule-evaluation caller:** selects the central-tendency type and provides the values.
- **Rule evaluator:** consumes the computed decimal result in the existing rule-evaluation flow.

## User scenarios

### S1 — Evaluate a rule using a central-tendency result

**Priority:** P1
**Actor:** Rule-evaluation caller
**Context:** A non-empty list of decimal numbers is available for rule evaluation.

- **Given** a non-empty list of decimal numbers and a selected type of MEAN
  **When** the caller requests the central-tendency result
  **Then** the result is the arithmetic mean of the values as one decimal number.

- **Given** a non-empty list of decimal numbers and a selected type of MEDIAN
  **When** the caller requests the central-tendency result
  **Then** the result is the middle value after ordering an odd-length list, or the arithmetic mean of the two middle values for an even-length list.

- **Given** a non-empty list of decimal numbers and a selected type of MODE
  **When** the caller requests the central-tendency result
  **Then** the result is a value with the greatest frequency, choosing the smallest value if multiple values tie for greatest frequency.

- **Given** a valid central-tendency result
  **When** the existing rule-evaluation flow evaluates the rule
  **Then** it can use that result.

### S2 — Handle empty input

**Priority:** P1
**Actor:** Rule-evaluation caller

- **Given** an empty list of values
  **When** the caller requests a central-tendency result
  **Then** the operation fails clearly and does not return a fabricated numeric result.

## Failure and empty states

- **Empty:** An empty values list produces a clear failure and no numeric result.
- **Failure:** A selected statistic that has no defined result fails clearly; no error wording or failure representation is prescribed.
- **Partial:** Not applicable: this operation returns one result or fails; partial results are not requested.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `AVEREAGE:REQ-001` | S1 | success |
| `AVEREAGE:REQ-002` | S1 | success |
| `AVEREAGE:REQ-003` | S1 | success |
| `AVEREAGE:REQ-004` | S1 | success |
| `AVEREAGE:REQ-005` | S2 | empty |
| `AVEREAGE:AC-001` | S1 | success |
| `AVEREAGE:AC-001` | S2 | failure |

## Permissions

Not applicable: no access-control or permission behavior is specified for this operation.

## Boundary conditions

- A non-empty list of decimal numbers is the input for a defined result.
- MEAN returns the arithmetic mean.
- MEDIAN uses the middle ordered value for an odd-length list and the mean of the two middle values for an even-length list.
- MODE returns a most-frequent value; when the maximum frequency is tied, return the smallest tied value.
- Empty input, or any input for which the selected statistic is undefined, fails clearly without returning a fabricated number.
- No limits on list size, numeric range, or precision are specified.

## Requirements

- For any non-empty list of decimal numbers, MEAN returns their arithmetic mean as one decimal result. *(S1)* [AVEREAGE:REQ-001]
- For any non-empty list of decimal numbers, MEDIAN returns the middle ordered value for an odd list, or the mean of the two middle ordered values for an even list. *(S1)* [AVEREAGE:REQ-002]
- For any non-empty list of decimal numbers, MODE returns a most-frequent value and selects the smallest value when the greatest frequency is tied. *(S1)* [AVEREAGE:REQ-003]
- A rule condition can select MEAN, MEDIAN, or MODE over a list resolved from a field path in evaluation data, then compare the computed decimal result with the condition's existing numeric `value` or `valueField` using its comparison operator. *(S1)* [AVEREAGE:REQ-004]
- For empty input or an undefined selected statistic, the operation fails clearly and does not return a fabricated numeric result. *(S2)* [AVEREAGE:REQ-005]
- Unit tests verify the MEAN, MEDIAN, and MODE results (including MODE ties), existing rule-evaluation availability, and clear failure for empty or undefined input. *(S1, S2)* [AVEREAGE:AC-001] [scope:SRI-302075ced360]

## Executable rules

`AVEREAGE:REQ-001`, `AVEREAGE:REQ-002`, `AVEREAGE:REQ-003`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `AVEREAGE:REQ-001` | test | - |
| `AVEREAGE:REQ-002` | test | - |
| `AVEREAGE:REQ-003` | test | - |
| `AVEREAGE:REQ-004` | test | - |
| `AVEREAGE:REQ-005` | test | - |
| `AVEREAGE:AC-001` | test | `AVEREAGE:AC-001` |

## Non-functional requirements

None: no non-functional requirement was specified.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- Decimal input and output use the numeric representation supported by the existing rule-evaluation flow; no particular language type or public API shape is prescribed.
- A MODE result is defined for a non-empty list of decimal numbers, including a list where every value occurs once; tied maximum frequencies follow the clarified smallest-value rule.

## Out of scope

- Adding a new user interface, endpoint, command-line interface, or rule-evaluation interface.
- Specifying numeric range, list-size limits, precision/rounding policy, or error wording.
- Changing rule-evaluation behavior beyond making the computed result available to its existing flow.

## Sources

- Pinned Story source: `.sflow-state/source.json` (central-tendency types MEAN, MODE, MEDIAN; list input; return a value for rule evaluation; unit tests).
- Recorded human clarification: specification generation 1 (decimal-number list and result; MODE ties return the smallest tied value; empty or undefined cases fail clearly; use the existing rule-evaluation flow only).



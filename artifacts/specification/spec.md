# Specification — gem-avg

## Agent brief

The rule evaluation library needs a reusable central-tendency operation that accepts a central-tendency type of MEAN, MODE, or MEDIAN and a list of values, then returns one central-tendency value. Library callers are the principal actors. The operation must return the smallest tied value for MODE, reject empty or otherwise invalid input with `IllegalArgumentException`, and be covered by unit tests. Numeric representation is left to implementation convention unless the repository establishes a narrower type. UI, API endpoint, persistence, and deployment changes are outside this Story.

## Actors

- **Rule evaluator:** Calls the central-tendency operation while evaluating a rule and uses the returned scalar value. The evaluator supplies a type and list and has no authority to alter the evaluation inputs.
- **Library maintainer:** Adds and tests the central-tendency operation. The maintainer must keep the public behavior consistent with this specification.

## User scenarios

### S1 — Calculate a supported central tendency

**Priority:** P1
**Actor:** Rule evaluator
**Context:** A rule evaluation needs one representative value from a non-empty list.

- **Given** the MEAN type and numeric values 2, 4, and 9
  **When** the rule evaluator requests central tendency
  **Then** the operation returns 5

- **Given** the MEDIAN type and numeric values 9, 2, 7, and 4
  **When** the rule evaluator requests central tendency
  **Then** the operation returns 5.5

- **Given** the MODE type and numeric values 4, 1, 4, 2, and 1
  **When** the rule evaluator requests central tendency
  **Then** the operation returns 1

### S2 — Reject invalid input

**Priority:** P1
**Actor:** Rule evaluator
**Context:** The rule evaluator supplies a central-tendency request that cannot produce a defined result.

- **Given** a null value list or an empty value list
  **When** the rule evaluator requests central tendency
  **Then** the operation throws `IllegalArgumentException`

- **Given** a list containing a null, non-numeric, or otherwise invalid numeric element
  **When** the rule evaluator requests central tendency
  **Then** the operation throws `IllegalArgumentException`

- **Given** a null central-tendency type
  **When** the rule evaluator requests central tendency
  **Then** the operation throws `IllegalArgumentException`

## Failure and empty states

- **Empty:** An empty list is invalid and is not interpreted as a zero-valued result.
- **Failure:** Invalid type values, null lists, null elements, non-numeric elements, and invalid numeric values cause `IllegalArgumentException`.
- **Partial:** Processing is not partial: the operation either returns one valid scalar or throws `IllegalArgumentException`.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `GEM-AVG:REQ-001` | S1 | success |
| `GEM-AVG:REQ-002` | S1 | success |
| `GEM-AVG:REQ-003` | S1 | success |
| `GEM-AVG:REQ-004` | S1 | success |
| `GEM-AVG:REQ-005` | S1 | success |
| `GEM-AVG:REQ-006` | S2 | failure |
| `GEM-AVG:REQ-007` | S2 | failure |
| `GEM-AVG:AC-001` | S1 | success |
| `GEM-AVG:AC-002` | S1 | success |
| `GEM-AVG:AC-003` | S1 | success |
| `GEM-AVG:AC-004` | S1 | success |
| `GEM-AVG:AC-005` | S1 | success |
| `GEM-AVG:AC-006` | S2 | failure |

## Permissions

Not applicable: this is a library operation with no user-role or authorization model in the pinned request.

## Boundary conditions

- The input list must contain at least one valid numeric value.
- MEAN adds the values and divides the sum by the number of values.
- MEDIAN sorts the values and returns the middle value for an odd count or the average of the two middle values for an even count.
- MODE returns the value with the greatest frequency; if multiple values are tied, the operation returns the smallest tied value.
- Null and non-numeric values are invalid; the operation rejects the whole request rather than skipping invalid elements.
- Numeric representation and precision are implementation decisions constrained only by the repository's existing conventions and must preserve the stated mean, median, and mode outcomes.

## Requirements

- The public operation accepts a central-tendency type and a list of values and returns one scalar value. *(S1)* [GEM-AVG:REQ-001]
  For any: supported type and non-empty list
  Rule: one central-tendency value is returned
- MEAN returns the arithmetic mean of the supplied values. *(S1)* [GEM-AVG:REQ-002]
  For any: non-empty numeric list
  Rule: MEAN result is the sum divided by the list size
- MEDIAN returns the middle value for an odd-sized list and the average of the two middle values for an even-sized list. *(S1)* [GEM-AVG:REQ-003]
  For any: non-empty numeric list
  Rule: MEDIAN result is computed from the ordered values
- MODE returns the numeric value with the greatest frequency. *(S1)* [GEM-AVG:REQ-004]
- When MODE has multiple values with the greatest frequency, the operation returns the smallest tied value. *(S1)* [GEM-AVG:REQ-005]
- A null or empty list is rejected with `IllegalArgumentException`. *(S2)* [GEM-AVG:REQ-006]
- A null type or an invalid numeric element is rejected with `IllegalArgumentException`. *(S2)* [GEM-AVG:REQ-007]

- Unit tests verify the supported central-tendency behaviors and invalid-input handling. [scope:SRI-302075ced360] *(S1, S2)* [GEM-AVG:AC-001]
- MEAN returns 5 for values 2, 4, and 9. *(S1)* [GEM-AVG:AC-002]
- MEDIAN returns 5.5 for values 9, 2, 7, and 4. *(S1)* [GEM-AVG:AC-003]
- MODE returns 1 for values 4, 1, 4, 2, and 1. *(S1)* [GEM-AVG:AC-004]
- MODE returns the smallest value when frequencies are tied. *(S1)* [GEM-AVG:AC-005]
- Null or empty input and null or invalid numeric elements cause `IllegalArgumentException`. *(S2)* [GEM-AVG:AC-006]

## Executable rules

The requirement IDs that carry independent computation rules are `GEM-AVG:REQ-001`, `GEM-AVG:REQ-002`, and `GEM-AVG:REQ-003`.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `GEM-AVG:REQ-001` | test | `GEM-AVG:AC-001` |
| `GEM-AVG:REQ-002` | test | `GEM-AVG:AC-002` |
| `GEM-AVG:REQ-003` | test | `GEM-AVG:AC-003` |
| `GEM-AVG:REQ-004` | test | `GEM-AVG:AC-004` |
| `GEM-AVG:REQ-005` | test | `GEM-AVG:AC-005` |
| `GEM-AVG:REQ-006` | test | `GEM-AVG:AC-006` |
| `GEM-AVG:REQ-007` | test | `GEM-AVG:AC-006` |
| `GEM-AVG:AC-001` | test | `GEM-AVG:AC-001` |
| `GEM-AVG:AC-002` | test | `GEM-AVG:AC-002` |
| `GEM-AVG:AC-003` | test | `GEM-AVG:AC-003` |
| `GEM-AVG:AC-004` | test | `GEM-AVG:AC-004` |
| `GEM-AVG:AC-005` | test | `GEM-AVG:AC-005` |
| `GEM-AVG:AC-006` | test | `GEM-AVG:AC-006` |

## Non-functional requirements

None: the pinned Story establishes behavior and unit-test coverage only; it defines no latency, throughput, availability, security, privacy, retention, or accessibility target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The exact Java numeric input and return types will follow the implementation's existing repository conventions; the pinned Story did not require a specific representation. This assumption should be reviewed if the repository has no established numeric convention.
- The implementation will support only the MEAN, MODE, and MEDIAN type values named by the pinned Story.

## Out of scope

- UI or presentation changes.
- REST, event, message, CLI, or batch interfaces not named in the pinned request.
- Persistence or data migration.
- Deployment and infrastructure changes.
- Central-tendency behavior for unsupported types.

## Sources

- Pinned manual Story `gem-avg`, title `avg`, description and acceptance criterion `unit tests`.
- No supporting documents were provided or read.

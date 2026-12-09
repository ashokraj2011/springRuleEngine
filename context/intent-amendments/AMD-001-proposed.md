# Specification — avg

## Agent brief

Define a reusable central-tendency method for evaluating rules. A caller supplies MEAN, MODE, or MEDIAN and a list of values. Integer and floating-point values, including negative values, are supported; MEAN and MEDIAN return null for an empty list. Unit tests are required. No UI or service interface is specified.

## Actors

The library caller selects the central-tendency type and supplies the values. The method has no separate user or permission model.

## User scenarios

### S1 — A rule evaluation requests a central tendency

**Priority:** P1
**Actor:** Library caller
**Context:** The caller has a list of values and selects a central-tendency type.

- **Given** a list of integer or floating-point values, which may be negative
  **When** the caller requests MEAN, MODE, or MEDIAN
  **Then** the method returns the selected central-tendency result.

- **Given** multiple values are tied for the highest frequency
  **When** the caller requests MODE
  **Then** the method returns the mean of the tied values.

### S2 — A caller supplies an empty list or invalid values

**Priority:** P1
**Actor:** Library caller
**Context:** The caller invokes the method with values that meet a boundary condition.

- **Given** an empty list
  **When** the caller requests MEAN or MEDIAN
  **Then** the method returns null.

- **Given** a non-numeric value
  **When** the caller requests MEAN or MEDIAN
  **Then** the method rejects the input.

## Failure and empty states

- **Empty:** MEAN and MEDIAN return null for an empty list. The empty-list result for MODE is not specified by the pinned request or clarification.
- **Failure:** Non-numeric inputs are rejected for MEAN and MEDIAN. The clarification says to reject non-numeric values “for all” but also “keep for MODE”; MODE's handling of non-numeric values and non-numeric ties remains unresolved.
- **Partial:** Not applicable: this method returns one computed result and has no partial operation.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `AVG:REQ-001` | S1 | success |
| `AVG:REQ-002` | S1 | success |
| `AVG:REQ-003` | S2 | boundary |
| `AVG:REQ-003` | S2 | failure |
| `AVG:AC-001` | S1 | success |

## Permissions

Not applicable: this library method has no user permissions or access-control behavior.

## Boundary conditions

Integer and floating-point values may be negative or non-negative. MEAN and MEDIAN return null for an empty list. The method's behavior for an empty MODE input, non-finite floating-point values, and non-numeric MODE values is not determined by the evidence and remains an upstream discrepancy.

## Requirements

- The rule evaluator supports a central-tendency condition that selects MEAN, MODE, or MEDIAN over a list-valued data field and compares the resulting value to the condition's expected value using an existing comparison operator. The reusable method accepts integer and floating-point values, whether negative or non-negative, and returns the selected result. *(S1)* [AVG:REQ-001]
- MEAN is the arithmetic mean, MEDIAN is the middle value after ordering (or the mean of the two middle values for an even-sized list), and MODE is the most frequent value. When MODE has multiple values tied for highest frequency, it returns the mean of the tied values. *(S1)* [AVG:REQ-002]
- MEAN and MEDIAN return null for an empty list and reject non-numeric inputs. The clarification's exception for MODE is unresolved; see Upstream discrepancies. *(S2)* [AVG:REQ-003]

- Unit tests exercise MEAN, MODE, and MEDIAN, including negative and floating-point values, empty MEAN/MEDIAN inputs, and tied modes; the unit-test obligation is from the pinned source [scope:SRI-302075ced360]. *(S1)* [AVG:AC-001]

## Executable rules

`AVG:REQ-002`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `AVG:REQ-001` | test | - |
| `AVG:REQ-002` | test | - |
| `AVG:REQ-003` | test | - |
| `AVG:AC-001` | test | `AVG:AC-001` |

## Non-functional requirements

None for this change; no non-functional requirement is stated in the pinned evidence.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The caller supplies the type and values to the library method; no other interface is required. Standard arithmetic definitions of mean, median, and mode apply. The unresolved MODE input/empty-list behavior is not treated as an assumption.

## Out of scope

No UI, endpoint, persistence, or rule-evaluation orchestration change is specified.

## Upstream discrepancies

- Clarification Q-003 says to reject non-numeric values “for all” while also saying “but keep for MODE.” This draft reads the latter phrase as a MODE exception, but the exact behavior for non-numeric MODE values and tied non-numeric modes is unresolved. The pinned evidence also does not define the result for an empty MODE input or non-finite floating-point values. These gaps affect input validation and boundary tests; product owner to clarify before implementation.

## Sources

Pinned Story source and its recorded specification clarification responses; no supporting documents.



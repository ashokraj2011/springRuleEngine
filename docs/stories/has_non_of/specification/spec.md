# Specification — has_non_of

## Agent brief

Specify a library/operator function that accepts a candidate list and a comparison list and returns whether none of the candidate values occur in the comparison list. Internal application code is the sole actor and no special permission is required. Normal value equality applies; empty lists follow standard set semantics, invalid or null inputs are rejected using repository-standard validation, and unit tests verify the boolean behavior and edge cases. Ordering and duplicates do not affect the result.

## Actors

**Internal application code:** may invoke the HAS NONE OF operator with two lists and consume its boolean result. No user-facing actor or special authorization is defined for this library operation.

## User scenarios

### S1 — Determine whether no candidate values occur in another list

**Priority:** P1
**Actor:** Internal application code
**Context:** Two lists of values are available and the operator is invoked.

- **Given** a candidate list whose values have no matches in the comparison list
  **When** the operator is invoked
  **Then** it returns `true`.

- **Given** a candidate list with at least one value present in the comparison list
  **When** the operator is invoked
  **Then** it returns `false`.

### S2 — Evaluate empty and invalid inputs

**Priority:** P1
**Actor:** Internal application code
**Context:** The operator receives an empty list or an input outside the accepted list contract.

- **Given** an empty candidate list, or a non-empty candidate list and an empty comparison list
  **When** the operator is invoked
  **Then** it returns `true`.

- **Given** either input is null, missing, or not a list
  **When** the operator is invoked
  **Then** it rejects the input using the repository-standard validation/error behavior.

## Failure and empty states

- **Empty:** An empty candidate list and an empty comparison list are valid; the result is `true`. A non-empty candidate list against an empty comparison list also returns `true`.
- **Failure:** Null, missing, or non-list input is rejected using the repository-standard validation/error behavior.
- **Partial:** Not applicable: the operation returns one boolean and does not produce partial results.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `HAS_NON_OF:REQ-001` | S1 | success |
| `HAS_NON_OF:REQ-002` | S2 | boundary |
| `HAS_NON_OF:AC-001` | S1 | success |

## Permissions

Not applicable: this is an internal library/operator operation with no user-facing permissions or authorization boundary.

## Boundary conditions

Both inputs must be lists; null, missing, and non-list values are rejected. Lists may be empty. The candidate list is `true` when it contains no value occurring in the comparison list, including when the comparison list is empty. Duplicate values and list ordering do not change the boolean result. No size, timeout, or other limit is specified by the Story.

## Requirements

- The operator accepts two lists of values and returns `true` exactly when no candidate value occurs in the comparison list; it returns `false` when at least one candidate value occurs there. *(S1)* [HAS_NON_OF:REQ-001]
- The operator applies normal value equality, ignores ordering and duplicates for the existence check, returns `true` for an empty candidate list or an empty comparison list, and rejects null, missing, or non-list inputs using repository-standard validation/error behavior. *(S1, S2)* [HAS_NON_OF:REQ-002]

- Unit tests cover matching and non-matching values, empty-list behavior, duplicate/order independence, and rejection of null, missing, or non-list inputs; all tests pass for the implemented operator. *(S1, S2)* [HAS_NON_OF:AC-001] [scope:SRI-302075ced360]

## Executable rules

`HAS_NON_OF:REQ-001`, `HAS_NON_OF:REQ-002`

- For any candidate list `C` and comparison list `D`, the result is `true` iff no value in `C` is equal to any value in `D`; otherwise the result is `false`.
- An empty `C` or empty `D` produces `true`; invalid input is rejected.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `HAS_NON_OF:REQ-001` | test | - |
| `HAS_NON_OF:REQ-002` | test | - |
| `HAS_NON_OF:AC-001` | test | `HAS_NON_OF:AC-001` |

## Non-functional requirements

None for this change.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The repository's standard validation/error behavior is the authoritative behavior for null, missing, or non-list inputs. Normal value equality is the platform/operator equality used by the implementation. No performance threshold or input-size limit is required because the Story specifies only deterministic boolean behavior and unit-test acceptance.

## Out of scope

This change does not define a user interface, external API endpoint, persistence, authorization model, ordering of outputs, duplicate preservation, custom equality, performance guarantees, or behavior beyond the two-list boolean operation.

## Sources

The pinned Story source `.sflow-state/source.json` defines the HAS NONE OF operator and requires unit tests. Clarification responses for specification generation 1 define the list interface, equality, empty-list semantics, invalid-input handling, actor, and non-functional scope.

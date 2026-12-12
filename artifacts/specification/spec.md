# Specification — claude-1

## Agent brief

The rule evaluator needs a public library method that computes one central-tendency value from a numeric list using `MEAN`, `MODE`, or `MEDIAN`. The rule evaluator is the caller; the method must return a numeric result, preserve the caller's list, and behave deterministically. Mean and median must support negative and decimal values, with an even-sized median averaging the two middle sorted values. Unit tests are the acceptance evidence. Empty/null inputs and mode cases not settled by existing repository conventions remain outside this specification's fixed behavior.

## Actors

The rule evaluator may call the central-tendency library method and consume its numeric result. A library maintainer implements the method and its unit tests. No end-user or authorization role is introduced by this library change.

## User scenarios

### S1 — Evaluating a rule with a supported central tendency

**Priority:** P1
**Actor:** Rule evaluator
**Context:** A numeric list and one supported tendency type are available.

- **Given** a supported type of `MEAN`, `MODE`, or `MEDIAN` and a numeric list
  **When** the evaluator calls the central-tendency method
  **Then** the method returns the corresponding numeric central-tendency result.

- **Given** negative or decimal numeric values
  **When** the evaluator requests `MEAN` or `MEDIAN`
  **Then** the method computes the result without excluding those values.

### S2 — Computing an even-sized median without changing inputs

**Priority:** P2

- **Given** an even-sized numeric list
  **When** the evaluator requests `MEDIAN`
  **Then** the method sorts conceptually as needed and returns the average of the two middle values.

- **Given** a caller-owned numeric list
  **When** the evaluator requests any supported tendency
  **Then** the caller's list remains unmodified and repeated calls with the same input are deterministic.

## Failure and empty states

- **Empty:** Empty or null input behavior is not fixed by the request; an existing repository convention, if present, governs it, otherwise it requires a later product decision before implementation.
- **Failure:** An unsupported tendency type or other invalid input behavior is not specified by the request and must follow an existing repository convention if one exists.
- **Partial:** Not applicable: this is a synchronous library calculation with no partial external state.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `CLAUDE-1:REQ-001` | S1 | success |
| `CLAUDE-1:REQ-002` | S1 | success |
| `CLAUDE-1:REQ-003` | S2 | boundary |
| `CLAUDE-1:REQ-004` | S2 | boundary |
| `CLAUDE-1:AC-001` | S1 | success |

## Permissions

The rule evaluator and other existing library callers may invoke the method. This Story introduces no access-control boundary; callers without a library reference cannot invoke it, and no alternate response is specified.

## Boundary conditions

The supported tendency types are exactly `MEAN`, `MODE`, and `MEDIAN`. Numeric lists may contain negative and decimal values. An even-sized list uses the two middle values for median; empty/null input, unsupported types, and numeric special values are governed by existing repository conventions if established, otherwise they remain open for a later decision. The method is synchronous and has no Story-defined timeout or size limit.

## Requirements

- A public library method accepts one of `MEAN`, `MODE`, or `MEDIAN` plus a numeric list and returns the corresponding numeric result for the rule evaluator. *(S1)* [CLAUDE-1:REQ-001]
- `MEAN` and `MEDIAN` include negative and decimal values; `MEDIAN` averages the two middle values for an even-sized list. *(S1, S2)* [CLAUDE-1:REQ-002]
- `MODE` returns one deterministic result according to existing repository conventions, including tie or no-repeat cases where those conventions define behavior. *(S1)* [CLAUDE-1:REQ-003]
- The method does not mutate the caller's list and produces a deterministic result for repeated calls with the same input. *(S2)* [CLAUDE-1:REQ-004] [scope:SRI-0740874d4f1e]

- Unit tests cover `MEAN`, `MODE`, and `MEDIAN`, including negative and decimal values, even-sized median input, determinism, and preservation of the caller's list. *(S1, S2)* [CLAUDE-1:AC-001] [scope:SRI-302075ced360] [scope:SRI-0740874d4f1e]

## Executable rules

`CLAUDE-1:REQ-001`, `CLAUDE-1:REQ-002`, `CLAUDE-1:REQ-003`, and `CLAUDE-1:REQ-004` carry the executable calculation and immutability rules.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `CLAUDE-1:REQ-001` | test | - |
| `CLAUDE-1:REQ-002` | test | - |
| `CLAUDE-1:REQ-003` | test | - |
| `CLAUDE-1:REQ-004` | test | - |
| `CLAUDE-1:AC-001` | test | `CLAUDE-1:AC-001` |

## Non-functional requirements

None: this Story specifies library behavior and unit-test evidence, but no latency, throughput, availability, accessibility, privacy, or retention target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

 - The repository's existing numeric type and public library conventions define the concrete class/package signature and numeric return representation.
 - The repository's existing conventions define empty/null input, unsupported type, numeric special-value, and unresolved mode-case behavior when available; otherwise those cases require a later product decision.
 - The evaluator supplies a numeric list and supported tendency type.

## Out of scope

This change does not define a UI, endpoint, persistence model, rule syntax, authorization policy, new numeric type, explicit error wording, size/performance target, or behavior for empty/null input and mode cases not established by repository conventions.

## Sources

The pinned Story source and the recorded clarification responses are the only supporting sources; no external supporting documents were provided.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found no existing central-tendency class, method, enum, or rule-evaluator hook. To make the implementation plan concrete, which new library boundary should be used? This affects the public API and test location. _(version 1)_
  - **Answer:** Use existing numeric conventions after further repository design review
<!-- singularity-flow:planning-clarifications:end -->

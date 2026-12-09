# Specification — after-5

## Agent brief

Add regex matching to the rule engine: a caller supplies a regex pattern and a string, and the rule returns true when the pattern matches a substring or false when it does not. Malformed patterns are reported as errors. Include a sample rule and invoke the engine to demonstrate matching and non-matching results. No UI or access-control changes are specified.

## Actors

The rule-engine caller supplies the regex pattern and input string and invokes the rule. No other actor or authority is specified.

## User scenarios

### S1 — Evaluate a regex rule against a string

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A rule has a valid regex pattern.

- **Given** a valid regex rule and an input string containing a substring that matches its pattern
  **When** the caller evaluates the rule
  **Then** the rule returns true.

- **Given** a valid regex rule and an input string with no substring matching its pattern
  **When** the caller evaluates the rule
  **Then** the rule returns false.

### S2 — Handle a malformed regex pattern

**Priority:** P2
**Actor:** Rule-engine caller
**Context:** The rule receives a malformed regex pattern.

- **Given** a malformed regex pattern
  **When** the caller evaluates the rule
  **Then** the rule engine reports an error instead of returning a boolean result.

## Failure and empty states

- **Empty:** Not applicable: this rule evaluation requires no records or prior state.
- **Failure:** A malformed regex pattern is reported as an error (S2); no error shape is specified.
- **Partial:** Not applicable: evaluation produces a boolean result or reports an error.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `AFTER-5:REQ-001` | S1 | success |
| `AFTER-5:REQ-002` | S2 | failure |
| `AFTER-5:AC-001` | S1 | success |

## Permissions

Not applicable: this library rule behavior specifies no roles, permissions, or access-control changes.

## Boundary conditions

The Story specifies no pattern or input length limits, match-count limits, or timeout behavior; this change adds none.

## Requirements

- Given a regex pattern and an input string, the rule evaluates whether the pattern matches any substring of the string and returns true if it does, or false if it does not. *(S1)* [AFTER-5:REQ-001]
    For any: valid regex pattern and input string
    Rule: result is true iff the pattern matches a substring of the input string; otherwise result is false.
- If the supplied regex pattern is malformed, the rule engine reports an error rather than returning true or false. *(S2)* [AFTER-5:REQ-002]

- Provide a sample regex rule and invoke the rule engine with matching and non-matching strings; observe true for the matching string and false for the non-matching string. *(S1)* [AFTER-5:AC-001] [scope:SRI-d3fc0ffe49aa]

## Executable rules

`AFTER-5:REQ-001`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `AFTER-5:REQ-001` | test | - |
| `AFTER-5:REQ-002` | test | - |
| `AFTER-5:AC-001` | test | `AFTER-5:AC-001` |

## Non-functional requirements

None for this change.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

None.

## Out of scope

This Story does not specify a user interface, changes to rule authoring or storage, a regex dialect, exact error representation, or performance limits.

## Sources

No supporting documents were provided.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The current code already accepts `MATCHES_REGEX` (alias `REGEX`) and applies whole-string matching. The approved specification requires substring matching. To plan the change without silently breaking current behavior, should the existing operator change semantics, or should a new operator provide substring matching while the existing one remains whole-string? _(version 1)_
  - **Answer:** Add a separate substring operator and preserve MATCHES_REGEX/REGEX whole-string behavior.
<!-- singularity-flow:planning-clarifications:end -->

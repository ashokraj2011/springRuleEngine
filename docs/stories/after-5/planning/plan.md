# Implementation plan — after-5

## Agent brief

Add a distinct `CONTAINS_REGEX` comparison operator for substring matching through the existing rule-evaluation API. Preserve `MATCHES_REGEX` and its `REGEX` alias as whole-string matches, per the recorded planning clarification. Extend operator validation and evaluation; prove matching, non-matching, invalid-pattern, and compatibility behavior with JUnit 5 API tests. Main risks are changing existing operator semantics accidentally and inconsistent validation.

## Approach

The repository already has `MATCHES_REGEX`/`REGEX` in `ComparisonOperator`, evaluates it with `Matcher.matches()` in `RuleEvaluator`, and validates its pattern in `RuleValidator`. The human chose to add a separate substring operator rather than change the established operator. Add `CONTAINS_REGEX` (recommended token) and use `Matcher.find()` for it, preserving the existing whole-string implementation. Reuse the current `caseSensitive` flags and regex-string validation pattern. Invalid patterns must fail validation and surface through the existing rule-validation error response, not become false matches. The existing `/api/evaluate` endpoint accepts the rule JSON and data; `/api/operators` derives its listing from the enum.

## Affected surfaces

Changes are limited to the comparison-operator enum, evaluator dispatch and regex validation, plus API tests. The existing `/api/evaluate` contract accepts the JSON rule and data; `/api/operators` exposes enum values. No storage, persistence, UI, or configuration change is planned.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ComparisonOperator.java` | Add a distinct regex substring operator and description; preserve the existing whole-string operator and alias. | [AFTER-5:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate the new operator with substring search while retaining whole-string matching for the existing operator. | [AFTER-5:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleValidator.java` | Validate that the new operator's expected pattern is a string and compiles; malformed patterns remain validation errors. | [AFTER-5:REQ-002] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Exercise matching, non-matching, malformed-pattern, sample-rule, and compatibility behavior through the rule API. | [AFTER-5:AC-001] |

## Sequencing

1. Add the separate operator token and route it through evaluator dispatch; this establishes the public rule-definition surface without changing `MATCHES_REGEX`.
2. Extend regex pattern validation for the new operator so malformed patterns are rejected before evaluation.
3. Add API-level tests for substring true/false outcomes, malformed-pattern errors, and unchanged whole-string behavior for `MATCHES_REGEX`/`REGEX`. The sample rule call covers [AFTER-5:AC-001].

## Test strategy

Use JUnit 5 API tests to POST sample rule definitions to `/api/evaluate`. Assert true for a pattern found within a longer string and false when no substring matches; assert malformed patterns produce the existing validation error response. Include regression cases proving `MATCHES_REGEX` and `REGEX` still require a whole-string match. Exercise the new token's appearance in `/api/operators` if needed to verify operator discovery. For the universal substring rule, use deterministic generated pattern/string cases and compare the engine result with the regex engine's `find()` result; do not add dependencies.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AFTER-5:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | A sample `CONTAINS_REGEX` rule is invoked and returns true for a match and false for a non-match. |
| `AFTER-5:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | `CONTAINS_REGEX` returns true for any matching substring and false when none matches; existing regex operators retain whole-string behavior. |
| `AFTER-5:REQ-002` | `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A malformed `CONTAINS_REGEX` pattern is rejected as a validation error, not returned as a boolean result. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| Regex substring equivalence | `AFTER-5:REQ-001` | property | Deterministically generated valid regex patterns and strings, including matches embedded within surrounding text | `CONTAINS_REGEX` via `RuleEvaluator.evaluate` | Returns true exactly when the pattern's matcher finds a substring; otherwise returns false. |
| Existing operator compatibility | `AFTER-5:REQ-001` | property | Valid regex patterns and strings that match only as a full string or only as a substring | `MATCHES_REGEX` via `RuleEvaluator.evaluate` | Retains whole-string matching; a substring-only match remains false. |
| Existing alias compatibility | `AFTER-5:REQ-001` | property | Valid regex patterns and strings that match only as a full string or only as a substring | `REGEX` via `RuleEvaluator.evaluate` | Retains the existing whole-string alias behavior. |

## Independent check
None: a separate holdout is not configured; the planned JUnit API tests exercise the approved executable rule.

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `AFTER-5:AC-001` | api-evaluation | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

None: no configuration, lockfile, CI, or other supporting-file changes are expected.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The main compatibility risk is accidentally changing `MATCHES_REGEX`/`REGEX` from whole-string to substring matching; regression tests distinguish the two operators. Malformed patterns must be rejected during validation so evaluation cannot turn them into a false result; the invalid-pattern API test detects regressions. Rollback removes `CONTAINS_REGEX` dispatch and validation while leaving existing operators unchanged; no data migration or configuration change is planned.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/after-5/specification/spec.md sha256=907dc0aa6c4a595e5d160550d34c6681261ddc6dcdcc635aec8fb4ca8a178718 status=captured projection=approved-summary representation-sha256=sha256:fb2c78f6f2d5eb3adab9ac064d578334ca084b6598f3d05001d343dfcc32e6a6 brief-sha256=fb2c78f6f2d5eb3adab9ac064d578334ca084b6598f3d05001d343dfcc32e6a6 expansion=sfref:v1:story:after-5:422ebdd234409114320f279bd13b43853f7ea3b03deb4688d36a77cfc39b567b -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-5`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `docs/stories/after-5/specification/spec.md`
- Source SHA-256: `907dc0aa6c4a595e5d160550d34c6681261ddc6dcdcc635aec8fb4ca8a178718`

## Summary from “Agent brief”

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

## Non-functional requirements

None for this change.

## Assumptions

None.

## Out of scope

This Story does not specify a user interface, changes to rule authoring or storage, a regex dialect, exact error representation, or performance limits.

> Exact source expansion: `sfref:v1:story:after-5:422ebdd234409114320f279bd13b43853f7ea3b03deb4688d36a77cfc39b567b`. Use `singularity-flow show sfref:v1:story:after-5:422ebdd234409114320f279bd13b43853f7ea3b03deb4688d36a77cfc39b567b --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The current code already accepts `MATCHES_REGEX` (alias `REGEX`) and applies whole-string matching. The approved specification requires substring matching. To plan the change without silently breaking current behavior, should the existing operator change semantics, or should a new operator provide substring matching while the existing one remains whole-string? _(version 1)_
  - **Answer:** Add a separate substring operator and preserve MATCHES_REGEX/REGEX whole-string behavior.
<!-- singularity-flow:planning-clarifications:end -->

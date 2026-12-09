# Implementation plan — has_non_of

## Agent brief

Add HAS_NON_OF as a comparison operator in the existing Spring rule-evaluation path. Extend the operator enum, validator collection-shape checks, and evaluator dispatch with a helper that compares every candidate against the expected list using `ValueComparator.areEqual`; prove the behavior with focused JUnit tests and the existing Maven test runner. The main risks are preserving current operator validation and avoiding accidental changes to case-sensitive, numeric, temporal, or collection equality.

## Approach

Use the established `ComparisonOperator`/`RuleEvaluator`/`RuleValidator` design rather than introducing a separate service or endpoint. Add `HAS_NON_OF` beside the existing membership operators, require a collection value in `RuleValidator.validateLiteralValue`, and implement evaluation as the negation of “any candidate matches” with the evaluator's existing `ValueComparator`. Empty candidate and expected lists naturally return `true`; invalid or null expected values are rejected by validation. This keeps operator discovery, JSON deserialization, API evaluation, and trace behavior on the existing path.

## Affected surfaces

The change is limited to the comparison-operator enum, evaluator dispatch/helper, validator list-shape rule, and the existing Spring Boot test class. It changes no persistence, controller route, configuration, or external endpoint; `/api/evaluate` is the existing contract used to exercise the internal operator.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ComparisonOperator.java` | Add the HAS_NON_OF enum value, description, and value requirement so JSON rules can select it. | [HAS_NON_OF:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Dispatch HAS_NON_OF and evaluate candidate-list membership with normal comparator equality. | [HAS_NON_OF:REQ-001] [HAS_NON_OF:REQ-002] |
| `src/main/java/com/ruleengine/engine/RuleValidator.java` | Require the operator value to be a collection, consistent with existing list-valued operators. | [HAS_NON_OF:REQ-002] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add focused API-backed unit/integration cases for matches, non-matches, empty lists, duplicates/order, and invalid values. | [HAS_NON_OF:AC-001] |

## Sequencing

1. Extend `ComparisonOperator` and validator handling so the rule contract can deserialize and reject invalid values.
2. Add the evaluator helper and switch branch, preserving existing comparator semantics and trace responses.
3. Add tagged tests in `RuleEngineApiTest`, then run `mvn test`; this unblocks clause-level evidence and final review.

## Test strategy

The existing Spring Boot test context exercises the public evaluation contract while the operator remains internal. Tests will submit JSON rules through `/api/evaluate`, assert the boolean `matched` result, and assert invalid list values return the repository's standard 400 validation response. `mvn test` is the authoritative runner.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `HAS_NON_OF:AC-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Unit tests cover matching/non-matching values, empty lists, duplicate/order independence, and invalid/null/non-list inputs; `mvn test` passes. |
| `HAS_NON_OF:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A candidate list with no occurrence in the expected list matches, and one with any occurrence does not. |
| `HAS_NON_OF:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Equality, empty-list, duplicate/order, and list-contract rejection behavior is observable through evaluation responses. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| No candidate occurrence | `HAS_NON_OF:REQ-001` | property | Two lists of JSON-compatible values | `RuleEvaluator.evaluate` with HAS_NON_OF | Result is `true` iff no candidate is comparator-equal to any expected value. |
| Empty and invalid contracts | `HAS_NON_OF:REQ-002` | property | Empty lists, reordered/duplicated lists, null/non-list expected values | `RuleEvaluator.evaluate` with HAS_NON_OF | Empty candidate or expected list returns `true`; invalid expected values are rejected before evaluation. |
| Acceptance behavior | `HAS_NON_OF:AC-001` | property | Two lists of JSON-compatible values, including empty, duplicate, reordered, and invalid expected values | `RuleEvaluator.evaluate` with HAS_NON_OF | Unit tests establish matching/non-matching, empty-list, duplicate/order, and invalid-input outcomes for every supported input category. |

## Independent check

None: the approved specification defines executable behavior but does not include a standalone `Rule:` clause for the independent holdout runner.

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `HAS_NON_OF:AC-001` | has-non-of-unit-tests | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Potential regressions include treating the expected value as a scalar, bypassing `ValueComparator`, or changing validation of existing operators. Detect these with the focused cases plus the full `mvn test` suite. Roll back by reverting the enum, validator branch, evaluator branch/helper, and the added tests as one change; no data migration or external contract is introduced.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/has_non_of/specification/spec.md sha256=fa0cb6fae2dbab3167961df5784a171c3f57bf54992569252eb62bdd845afd23 status=captured projection=approved-summary representation-sha256=sha256:d552ceeb38e0e1f9d560926877e1516b4be5dbca1641d940711d016ef34b33ad brief-sha256=d552ceeb38e0e1f9d560926877e1516b4be5dbca1641d940711d016ef34b33ad expansion=sfref:v1:story:has_non_of:edce8cd7bc45076c6b129317a8ab5f66d5bc0151ea7ca21c87692a697c32e412 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `has_non_of`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `docs/stories/has_non_of/specification/spec.md`
- Source SHA-256: `fa0cb6fae2dbab3167961df5784a171c3f57bf54992569252eb62bdd845afd23`

## Summary from “Agent brief”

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

## Permissions

Not applicable: this is an internal library/operator operation with no user-facing permissions or authorization boundary.

## Boundary conditions

Both inputs must be lists; null, missing, and non-list values are rejected. Lists may be empty. The candidate list is `true` when it contains no value occurring in the comparison list, including when the comparison list is empty. Duplicate values and list ordering do not change the boolean result. No size, timeout, or other limit is specified by the Story.

## Requirements

- The operator accepts two lists of values and returns `true` exactly when no candidate value occurs in the comparison list; it returns `false` when at least one candidate value occurs there. *(S1)* [HAS_NON_OF:REQ-001]
- The operator applies normal value equality, ignores ordering and duplicates for the existence check, returns `true` for an empty candidate list or an empty comparison list, and rejects null, missing, or non-list inputs using repository-standard validation/error behavior. *(S1, S2)* [HAS_NON_OF:REQ-002]

- Unit tests cover matching and non-matching values, empty-list behavior, duplicate/order independence, and rejection of null, missing, or non-list inputs; all tests pass for the implemented operator. *(S1, S2)* [HAS_NON_OF:AC-001] [scope:SRI-302075ced360]

## Non-functional requirements

None for this change.

## Assumptions

The repository's standard validation/error behavior is the authoritative behavior for null, missing, or non-list inputs. Normal value equality is the platform/operator equality used by the implementation. No performance threshold or input-size limit is required because the Story specifies only deterministic boolean behavior and unit-test acceptance.

## Out of scope

This change does not define a user interface, external API endpoint, persistence, authorization model, ordering of outputs, duplicate preservation, custom equality, performance guarantees, or behavior beyond the two-list boolean operation.

> Exact source expansion: `sfref:v1:story:has_non_of:edce8cd7bc45076c6b129317a8ab5f66d5bc0151ea7ca21c87692a697c32e412`. Use `singularity-flow show sfref:v1:story:has_non_of:edce8cd7bc45076c6b129317a8ab5f66d5bc0151ea7ca21c87692a697c32e412 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

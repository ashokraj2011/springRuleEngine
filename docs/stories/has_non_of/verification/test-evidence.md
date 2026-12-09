<!-- singularity-flow:record-document sha256:cbee3415c6de46927205e7a307bad9fdad71ed46a1e5e9d99c2eb25092ea09aa -->
# has_non_of — Verification Evidence

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Agent brief

3 of 3 requirements verified; 1 of 1 test run passed; 1 requirement with a weak test. Recommendation: release only once a reviewer accepts what did not run: every requirement has a passing run, but 2 checks did not run in full (named under Residual risk).

## Commands and environment

| Command | Step | Run | Result | Tests | Environment |
|---|---|---|---|---|---|
| `.-maven-tests` | implementation, reused by verification on unchanged code | `TA-722a7e9776c6fcdb52ac` | passed | 8 passed, 0 failed, 0 skipped | node 26.12.0, darwin, arm64 |

Verification ran the repository's tests itself, or reused a run on unchanged code, when it was published.

## Acceptance and specification results

| Clause | Test evidence | Source | Result |
|---|---|---|---|
| `HAS_NON_OF:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-722a7e9776c6fcdb52ac`: passed) | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ComparisonOperator.java` | verified |
| `HAS_NON_OF:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-722a7e9776c6fcdb52ac`: passed) | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java` | verified |
| `HAS_NON_OF:AC-001` | com.ruleengine.RuleEngineApiTest#hasNoneOfMatchesOnlyWhenNoCollectionValueOccurs, run `TA-722a7e9776c6fcdb52ac`: passed; com.ruleengine.RuleEngineApiTest#hasNoneOfHandlesEmptyAndInvalidExpectedLists, run `TA-722a7e9776c6fcdb52ac`: passed; com.ruleengine.RuleEngineApiTest#hasNoneOfPreservesTheNoOverlapInvariantAcrossGeneratedValues, run `TA-722a7e9776c6fcdb52ac`: passed | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/RuleValidator.java`, `src/main/java/com/ruleengine/model/ComparisonOperator.java` | verified |

A source tag binds a requirement to its code; only a test result or a person's recorded sign-off above verifies it.

## Negative, regression, security, and non-functional checks

- Scanners: 1 existing finding(s) on lines this Story did not change count for nothing.
- Tests: HAS_NON_OF:AC-001: 3 tests prove it; 1 asserts; 1 property-based; 'src/test/java/com/ruleengine/RuleEngineApiTest.java', 'src/test/java/com/ruleengine/RuleEngineApiTest.java' assert nothing
- Failed runs: none.
- Residual risk: Independent check not run: the approved inputs state no executable rule with a public function to check it on; Edge cases and assertions ran in part: 4 changed edge cases have no matching test (error-path in evaluateBatch at src/main/java/com/ruleengine/engine/RuleEvaluator.java:367; nullability-guard in fromValue at src/main/java/com/ruleengine/model/ComparisonOperator.java:60; nullability-guard in fromValue at src/main/java/com/ruleengine/model/ComparisonOperator.java:61; and 1 more).

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/has_non_of/specification/spec.md sha256=fa0cb6fae2dbab3167961df5784a171c3f57bf54992569252eb62bdd845afd23 status=captured projection=approved-summary representation-sha256=sha256:dd59d7b37e0bf4cc69eda7cceacf7bb99cd4bd7f2f2db610a7ebe06aa5ffa21e brief-sha256=dd59d7b37e0bf4cc69eda7cceacf7bb99cd4bd7f2f2db610a7ebe06aa5ffa21e expansion=sfref:v1:story:has_non_of:edce8cd7bc45076c6b129317a8ab5f66d5bc0151ea7ca21c87692a697c32e412 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `has_non_of`
- Producer: `specification` generation 1
- Consumer: `verification`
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

## Approved phase input: planning

<!-- source=docs/stories/has_non_of/planning/plan.md sha256=4d3a3dc0d0e4cbc0851093b762b9b389260de9a49d62f2b62322b13b06645299 status=captured projection=approved-summary representation-sha256=sha256:58b11236c9d22a82887c3ff02a6dffd7ea73fbeed0ae12a8ee4fbafbfae7c7a3 brief-sha256=58b11236c9d22a82887c3ff02a6dffd7ea73fbeed0ae12a8ee4fbafbfae7c7a3 expansion=sfref:v1:story:has_non_of:b4848bb29d6ddc5306676ebaf8364cb69061e2e15d2579e6ddc72c0129a6aae8 -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `has_non_of`
- Producer: `planning` generation 1
- Consumer: `verification`
- Source: `docs/stories/has_non_of/planning/plan.md`
- Source SHA-256: `4d3a3dc0d0e4cbc0851093b762b9b389260de9a49d62f2b62322b13b06645299`

## Summary from “Agent brief”

Add HAS_NON_OF as a comparison operator in the existing Spring rule-evaluation path. Extend the operator enum, validator collection-shape checks, and evaluator dispatch with a helper that compares every candidate against the expected list using `ValueComparator.areEqual`; prove the behavior with focused JUnit tests and the existing Maven test runner. The main risks are preserving current operator validation and avoiding accidental changes to case-sensitive, numeric, temporal, or collection equality.

## Test strategy

The existing Spring Boot test context exercises the public evaluation contract while the operator remains internal. Tests will submit JSON rules through `/api/evaluate`, assert the boolean `matched` result, and assert invalid list values return the repository's standard 400 validation response. `mvn test` is the authoritative runner.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `HAS_NON_OF:AC-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Unit tests cover matching/non-matching values, empty lists, duplicate/order independence, and invalid/null/non-list inputs; `mvn test` passes. |
| `HAS_NON_OF:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A candidate list with no occurrence in the expected list matches, and one with any occurrence does not. |
| `HAS_NON_OF:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Equality, empty-list, duplicate/order, and list-contract rejection behavior is observable through evaluation responses. |

## Risks and rollback

Potential regressions include treating the expected value as a scalar, bypassing `ValueComparator`, or changing validation of existing operators. Detect these with the focused cases plus the full `mvn test` suite. Roll back by reverting the enum, validator branch, evaluator branch/helper, and the added tests as one change; no data migration or external contract is introduced.

> Exact source expansion: `sfref:v1:story:has_non_of:b4848bb29d6ddc5306676ebaf8364cb69061e2e15d2579e6ddc72c0129a6aae8`. Use `singularity-flow show sfref:v1:story:has_non_of:b4848bb29d6ddc5306676ebaf8364cb69061e2e15d2579e6ddc72c0129a6aae8 --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=docs/stories/has_non_of/implementation/implementation-summary.md sha256=bd8ecf7f51c0ee0a3b0efe500cdc400b23b2827f8d8a55b731ac52c601efe07d status=captured projection=approved-summary representation-sha256=sha256:c079a8eba08a1a135cee993e5304368bcf347f02b501ed5f79c4883eb084bd77 brief-sha256=c079a8eba08a1a135cee993e5304368bcf347f02b501ed5f79c4883eb084bd77 expansion=sfref:v1:story:has_non_of:d48ee041857239662e0fc4555f35e73226593671db7678c56013b704bc2a1805 -->

# Approved agent brief — Implementation

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `has_non_of`
- Producer: `implementation` generation 2
- Consumer: `verification`
- Source: `docs/stories/has_non_of/implementation/implementation-summary.md`
- Source SHA-256: `bd8ecf7f51c0ee0a3b0efe500cdc400b23b2827f8d8a55b731ac52c601efe07d`

## Summary from “Agent brief”

Implemented HAS_NON_OF through the existing comparison-operator evaluation path. The operator validates a list-valued expected operand, compares collection elements with the existing value comparator, returns true for no overlap including empty lists, and is covered by API-backed JUnit tests.

## Changed components and decisions

`src/main/java/com/ruleengine/model/ComparisonOperator.java` adds HAS_NON_OF as a value-taking operator. `src/main/java/com/ruleengine/engine/RuleValidator.java` requires a collection value, while `src/main/java/com/ruleengine/engine/RuleEvaluator.java` implements none-of matching with normal comparator equality and trace-compatible outcomes; these changes carry `@clause:HAS_NON_OF:REQ-001`, `@clause:HAS_NON_OF:REQ-002`, and `@clause:HAS_NON_OF:AC-001`. The implementation uses the existing field-collection model rather than introducing a new endpoint or service.

## Tests and operational notes

`src/test/java/com/ruleengine/RuleEngineApiTest.java` adds tagged tests for matching and overlap, duplicate/order independence, empty candidate and expected lists, and invalid scalar expected values. Run `mvn test`; no configuration, migration, rollout, or runtime flag is required.

> Exact source expansion: `sfref:v1:story:has_non_of:d48ee041857239662e0fc4555f35e73226593671db7678c56013b704bc2a1805`. Use `singularity-flow show sfref:v1:story:has_non_of:d48ee041857239662e0fc4555f35e73226593671db7678c56013b704bc2a1805 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

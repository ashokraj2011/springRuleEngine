<!-- singularity-flow:change-story {"summary":"3 files and 2 functions changed, 4 tests; SFlow's run: 8 passed.","steps":["implementation@2"]} -->
# What this change does: has_non_of, "has non of"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Implementation v2, published 2026-12-09 16:00 UTC.

## 1. What we had to do

HAS NONE OF operator takes a list of values and checkes aginst another list and send true if none the values exist in other list

Requirements:

- `HAS_NON_OF:REQ-001` The operator accepts two lists of values and returns `true` exactly when no candidate value occurs in the comparison list; it returns `false` when at least one candidate value occurs there. *(S1)*
- `HAS_NON_OF:REQ-002` The operator applies normal value equality, ignores ordering and duplicates for the existence check, returns `true` for an empty candidate list or an empty comparison list, and rejects null, missing, or non-list inputs using repository-standard validation/error behavior. *(S1, S2)*

Acceptance criteria:

- `HAS_NON_OF:AC-001` Unit tests cover matching and non-matching values, empty-list behavior, duplicate/order independence, and rejection of null, missing, or non-list inputs; all tests pass for the implemented operator. *(S1, S2)* [scope:SRI-302075ced360]

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `HAS_NON_OF:AC-001`, `HAS_NON_OF:REQ-001`, `HAS_NON_OF:REQ-002`)

- **New** `RuleEvaluator.evaluateHasNoneOf`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleValidator.java`

- **Edited** `RuleValidator.validateLiteralValue`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/ComparisonOperator.java`

- No function was added, changed or removed; other lines changed.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `HAS_NON_OF:AC-001`)

- New test "hasNoneOfMatchesOnlyWhenNoCollectionValueOccurs", covers `HAS_NON_OF:AC-001`
- New test "hasNoneOfHandlesEmptyAndInvalidExpectedLists", covers `HAS_NON_OF:AC-001`
- New test "hasNoneOfPreservesTheNoOverlapInvariantAcrossGeneratedValues", covers `HAS_NON_OF:AC-001`
- Edited test "invalidRuleReturns400"

SFlow ran them on the delivered code (Verification version 1): 8 passed.

### Property-based tests

Implementation version 2: 1/3 planned properties verified. Review No candidate occurrence (uncovered), Empty and invalid contracts (uncovered).

- Property test "src/test/java/com/ruleengine/RuleEngineApiTest.java" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:153`) · deterministic-loop · covers `HAS_NON_OF:AC-001`
- Property test "hasNoneOfPreservesTheNoOverlapInvariantAcrossGeneratedValues" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:154`) · deterministic-loop · covers `HAS_NON_OF:AC-001`, `HAS_NON_OF:REQ-002`
- Planned property `No candidate occurrence` (`HAS_NON_OF:REQ-001`): untested — Result is `true` iff no candidate is comparator-equal to any expected value.
- Planned property `Empty and invalid contracts` (`HAS_NON_OF:REQ-002`): untested — Empty candidate or expected list returns `true`; invalid expected values are rejected before evaluation.
- Planned property `Acceptance behavior` (`HAS_NON_OF:AC-001`): verified via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:153`) — Unit tests establish matching/non-matching, empty-list, duplicate/order, and invalid-input outcomes for every supported input category.

### Bugs caught during mutation testing

Implementation version 2: 4/4 valid synthetic bugs caught.

- Caught `M-002` at `src/main/java/com/ruleengine/engine/RuleValidator.java:156` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.hasNoneOfHandlesEmptyAndInvalidExpectedLists`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:366` — Flip logical operator '||' to '&&' (caught by `RuleEngineApiTest.hasNoneOfHandlesEmptyAndInvalidExpectedLists`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/RuleValidator.java:157` — Flip logical operator '&&' to '||' (caught by `RuleEngineApiTest.hasNoneOfMatchesOnlyWhenNoCollectionValueOccurs`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/RuleValidator.java:158` — Remove Java statement 'errors.add(path + ": operator HAS_NON_OF does not accept nul' (caught by `RuleEngineApiTest.hasNoneOfHandlesEmptyAndInvalidExpectedLists`)

## Flags to review

- Implementation version 2: HAS_NON_OF:AC-001: 3 tests prove it; 1 asserts; 1 property-based; 'src/test/java/com/ruleengine/RuleEngineApiTest.java', 'src/test/java/com/ruleengine/RuleEngineApiTest.java' assert nothing. Make it assert the behaviour HAS_NON_OF:AC-001 states.
- Implementation version 2: Property No candidate occurrence for HAS_NON_OF:REQ-001 is uncovered: Result is `true` iff no candidate is comparator-equal to any expected value..
- Implementation version 2: Property Empty and invalid contracts for HAS_NON_OF:REQ-002 is uncovered: Empty candidate or expected list returns `true`; invalid expected values are rejected before evaluation..
- Implementation version 2: Planned property No candidate occurrence (HAS_NON_OF:REQ-001) is uncovered: Result is `true` iff no candidate is comparator-equal to any expected value.
- Implementation version 2: Planned property Empty and invalid contracts (HAS_NON_OF:REQ-002) is uncovered: Empty candidate or expected list returns `true`; invalid expected values are rejected before evaluation.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
- Verification version 1: No independent source-grounded review report exists.

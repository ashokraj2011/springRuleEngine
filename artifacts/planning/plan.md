# Implementation plan — dec-14-1

## Agent brief

Add a deterministic row-wise group evaluation boundary to the existing Java rule engine. It will reuse `RuleDefinition` and `RuleEvaluator` condition evaluation for each account row, then combine the per-row results with Boolean OR semantics. Maven/JUnit tests in the existing Spring test class will prove matching, non-matching, and empty groups. The principal risk is accidentally losing row association or changing existing single-row evaluation behavior.

## Approach

Extend `RuleEvaluator` with a public group method that validates and evaluates the existing rule once per supplied account row, rather than evaluating collection projections as one field value. The existing rule grammar remains unchanged: each row supplies a string-keyed map of account fields such as `balance` and `status`. The group result is `false` for an empty row list or no match and `true` if any row matches. This preserves existing single-row behavior and adds the smallest deterministic boundary needed for the approved semantics.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Add public row-wise group evaluation and preserve existing single-row evaluation; combine row outcomes with Boolean OR. | [DEC-14-1:REQ-001], [DEC-14-1:REQ-002], [DEC-14-1:BEH-001] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Expose the existing rule and group rows through the library service boundary when required by callers. | [DEC-14-1:REQ-001], [DEC-14-1:REQ-002] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add matching-row, no-match, empty-group, and rowwise grammar functional tests. | [DEC-14-1:AC-001], [DEC-14-1:AC-002], [DEC-14-1:REQ-003] |

## Sequencing

1. Add the `RuleEvaluator.evaluateGroup` public boundary and row-list handling without changing existing `evaluate` behavior.
2. Add a `RuleService` convenience method only if it is needed to expose the same existing rule through the application service layer.
3. Add JUnit5 functional/property coverage for matching, non-matching, empty, and mixed row groups.
4. Run the Maven test suite and retain the observed result as the implementation-phase evidence.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-14-1:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | At least one matching row yields true; no match and an empty group yield false. |
| `DEC-14-1:AC-002` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven executes functional cases for matching, non-matching, and empty groups. |
| `DEC-14-1:BEH-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A row matches only when balance is greater than 100 and status is active. |
| `DEC-14-1:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every supplied row is evaluated independently with the existing rule grammar. |
| `DEC-14-1:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The group result is the Boolean OR of per-row matches. |
| `DEC-14-1:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven test results verify the row-wise grammar behavior. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `DEC-14-1:AC-001` | property | All finite account row lists and all Boolean row-match combinations | `RuleEvaluator.evaluateGroup` | The result is true iff at least one row matches. |
| P2 | `DEC-14-1:AC-002` | example: matching, non-matching, and empty cases are sufficient to cover the three pinned outcomes | Three named Maven JUnit cases | `RuleEvaluator.evaluateGroup` | The suite observes true, false, and false for matching, no-match, and empty groups. |
| P3 | `DEC-14-1:REQ-001` | property | All finite lists of maps with independent `balance` and `status` values | `RuleEvaluator.evaluateGroup` | Each row is evaluated once with the existing rule grammar and no row result is leaked across rows. |
| P4 | `DEC-14-1:REQ-002` | property | All finite account row lists | `RuleEvaluator.evaluateGroup` | `groupResult(rows) == any(rowMatch(rows))`. |
| P5 | `DEC-14-1:BEH-001` | property | Integer balance values and active/inactive status values | `RuleEvaluator.evaluateGroup` | A row matches iff balance > 100 and status equals active. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateGroup"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-14-1:AC-001` | unit | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-14-1:AC-002` | maven | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Pairwise row association lost:** A row may be evaluated against values from different accounts if projection lists are combined. Detection: mixed-account property tests will fail. Rollback: restore the existing `RuleEvaluator.evaluate` path and remove only the group method.
- **Existing single-row behavior regressed:** Detection: existing `RuleEngineApiTest` cases fail. Rollback: revert the evaluator changes because the group boundary must not alter `evaluate`.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=c06718f509a15e3c0835081550cce3ef70a120dfbefaa02382d7bea825394599 status=captured projection=approved-summary representation-sha256=sha256:6f33c9b3b7c3de3aad183448cae54f73552075cecb3689bf4edcbfa01e70d9f7 brief-sha256=6f33c9b3b7c3de3aad183448cae54f73552075cecb3689bf4edcbfa01e70d9f7 expansion=sfref:v1:story:dec-14-1:aff59d6a2c47c304d35c67c1a15eee4190938d0af4a5a8cb4cba77509ed6690d -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-14-1`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `c06718f509a15e3c0835081550cce3ef70a120dfbefaa02382d7bea825394599`

## Summary from “Agent brief”

Add evaluation-group behavior to the rule engine so an application can evaluate a rule across multiple account rows for one customer. The engine must apply the existing rule grammar row by row to ordered tuples of customer account attributes, and return a Boolean group result that is true when at least one row satisfies the rule. The principal actors are a rule author and an application caller. Maven tests and functional tests based on the existing rule grammar must verify the behavior. This specification does not define a new grammar, public API shape, UI, or per-row result format.

## Actors

- **Rule author:** defines rules using the existing rule grammar.
- **Application caller:** supplies a group of account attribute tuples and requests one Boolean evaluation result.
- **Test runner:** runs Maven tests and functional tests that exercise the rule grammar.

## User scenarios

### S1 — Evaluate multiple account rows

**Priority:** P1
**Actor:** Application caller
**Context:** A customer has multiple account rows, and a rule requires an account balance greater than 100 and an active status.

- **Given** at least one account row has balance greater than 100 and status active
  **When** the existing rule grammar evaluates the customer account group
  **Then** the Boolean group result is true

- **Given** no account row has balance greater than 100 and status active
  **When** the existing rule grammar evaluates the customer account group
  **Then** the Boolean group result is false

### S2 — Use the existing grammar for independent functional tests

**Priority:** P1
**Actor:** Test runner
**Context:** A rule and ordered account attribute tuples are available.

- **Given** Maven tests execute and the existing rule grammar is used
  **When** functional test cases cover matching, non-matching, and empty groups
  **Then** the test suite reports Maven test outcomes and verifies the observable Boolean group result

## Failure and empty states

- **Empty:** An empty account row group produces false.
- **Failure:** A malformed or unsupported rule remains subject to the existing rule-engine behavior; this specification does not add new error text or error types.
- **Partial:** Evaluation stops on a successful row? No: the specification requires only a Boolean result and does not expose per-row details. The group is true when at least one row satisfies the rule.

## Permissions

Not applicable: the pinned Story defines library-style rule evaluation behavior and provides no role or authorization distinction.

## Boundary conditions

- A group is a collection of ordered account attribute tuples.
- An account row matches only when all rule predicates applicable to that row match.
- The account balance threshold example has no implementation-specific boundary requirement beyond balance greater than 100 and status equal to active.
- An empty group evaluates false.
- If at least one row matches, the group result is true; if every row fails, the result is false.
- The specification does not define tuple cardinality, ordering, duplicate handling, or maximum group size because the pinned evidence does not provide those limits.

## Requirements

- Evaluate an ordered collection of account attribute tuples with the existing rule grammar, applying the rule to each row independently. *(S1)* [DEC-14-1:REQ-001]
  - For any: account attribute tuple row
    Rule: the existing rule grammar determines whether that row matches
- Return one Boolean group result: true if at least one row matches and false if no row matches or the group is empty. *(S1)* [DEC-14-1:REQ-002] [scope:SRI-e89f8ccc66ab]
  - For any: account row group G containing rowMatch values
    Rule: groupResult(G) == any(rowMatch)
- Provide Maven test and functional test coverage for row-wise evaluation using the existing rule grammar. *(S2)* [DEC-14-1:REQ-003] [scope:SRI-e2761826092c]
- The example account rule is satisfied by a row only when that row has balance greater than 100 and status active. *(S1)* [DEC-14-1:BEH-001]

- The group evaluation has a Boolean true outcome for at least one matching account row and a false outcome when no row matches. *(S1)* [DEC-14-1:AC-001]
- Maven test and functional test results cover a matching row, a non-matching row, and an empty group. *(S2)* [DEC-14-1:AC-002]

## Non-functional requirements

None: the pinned request provides no measurable latency, throughput, availability, privacy, retention, accessibility, or security requirement.

## Assumptions

- The existing rule grammar is retained for this Story; no new grammar syntax is specified.
- The data interface supplies account attribute tuples to the rule engine in row-wise form.
- A successful group result is a Boolean only; per-row result details are not required.
- For a rule example based on balance and status, at least one matching row makes the group true.

## Out of scope

- Designing or changing the existing rule grammar.
- Adding UI controls or endpoints.
- Defining a new public API or tuple data format.
- Returning per-row evaluation details.
- Defining tuple cardinality, ordering, duplicate handling, or maximum group size.
- Adding error wording or new malformed-rule behavior.

> Exact source expansion: `sfref:v1:story:dec-14-1:aff59d6a2c47c304d35c67c1a15eee4190938d0af4a5a8cb4cba77509ed6690d`. Use `singularity-flow show sfref:v1:story:dec-14-1:aff59d6a2c47c304d35c67c1a15eee4190938d0af4a5a8cb4cba77509ed6690d --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

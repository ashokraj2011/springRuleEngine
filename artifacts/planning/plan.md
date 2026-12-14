# Implementation plan — ashok-101

## Agent brief

Add a separate `POST /api/evaluate/groups` endpoint while leaving existing evaluation routes and JSON `RuleDefinition` contracts unchanged. Accept a SQL-like predicate and namespace-keyed relation rows, parse the supported predicate into the existing `ConditionNode` model, and evaluate each row with the existing engine. Return one match boolean per row in input order. Prove the account boundary cases and grammar with Maven API and parser tests. The main risks are parser correctness and preserving current missing-value/comparison semantics.

## Approach

Implement a small parser for the approved subset (`namespace.attribute > number`, `namespace.attribute = 'string'`, joined with `AND`); do not execute SQL or add a database. The predicate namespace selects the corresponding row list, and the parser validates that qualified fields use that namespace before translating the remaining attribute paths into `ConditionNode` objects. A grouped evaluator wraps each row under its namespace and calls the existing `RuleEvaluator` with tracing disabled, preserving its comparison, missing-field, and incompatible-type behavior. A dedicated request/response contract and endpoint avoid changing existing single-rule and multi-rule APIs.

## Affected surfaces

Add an ad-hoc grouped evaluation API with a SQL-like expression and a namespace-to-row-list input. The response identifies the selected namespace and contains one match boolean per row, retaining row order. Existing endpoints remain unchanged. The parser is limited to the approved grammar subset and translates to the existing rule-condition model; no persistence or configuration change is planned.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/api/RuleController.java` | Add `POST /api/evaluate/groups`; preserve current route contracts. | [ASHOK-101:REQ-001] [ASHOK-101:REQ-002] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Orchestrate parsing and grouped evaluation for the new route. | [ASHOK-101:REQ-001] [ASHOK-101:REQ-002] |
| `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java` | Define the predicate and namespace-to-row-list request. | [ASHOK-101:REQ-001] [ASHOK-101:REQ-003] |
| `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` | Return the selected namespace and per-row match results in input order. | [ASHOK-101:REQ-002] |
| `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | Parse the approved SQL-like subset into the existing condition tree. | [ASHOK-101:REQ-003] |
| `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java` | Evaluate the parsed predicate independently against each row in the selected namespace. | [ASHOK-101:REQ-001] [ASHOK-101:REQ-002] |

## Sequencing

1. Add the parser and focused grammar tests for namespace-qualified numeric `>` and quoted-string `=` comparisons joined by `AND`; reject unsupported syntax through existing validation handling.
2. Add grouped request/response models and the evaluator adapter that selects the predicate namespace, passes each row through `RuleEvaluator`, and returns ordered match booleans.
3. Wire the new controller and service route without changing existing endpoints, then add API functional cases for the account predicate, boundary and inactive rows, and namespace-specific fields.
4. Run the full Maven test suite (`mvn test`) to verify both the new endpoint and existing API behavior.

## Test strategy

Each authoritative clause is proved as follows. Add exactly one row per clause, using its fully qualified ID (for example, `ASHOK-101:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `ashok-101`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ASHOK-101:AC-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | For the account predicate, balance 101 with active status matches; balance 100 and an inactive row do not. |
| `ASHOK-101:AC-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java` | new | Maven functional tests exercise the grammar and grouped row-wise evaluation for the account example and namespace-specific attributes. |
| `ASHOK-101:REQ-001` | `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The predicate namespace selects its corresponding relation rows. |
| `ASHOK-101:REQ-002` | `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | There is exactly one match result per selected input row, in input order, and each result reflects that row's predicate evaluation. |
| `ASHOK-101:REQ-003` | `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The accepted grammar parses the namespace-qualified account comparisons and conjunction; it does not claim full SQL compatibility. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `ASHOK-101:REQ-002` | property | Finite lists of JSON-like row maps under a valid namespace and a supported predicate | `GroupedRuleEvaluator.evaluate` | The result contains one match boolean per input row in input order; each boolean depends only on its corresponding row. |
| P2 | `ASHOK-101:REQ-003` | property | Well-formed predicates in the supported namespace-qualified `>`/`=`/`AND` grammar | `SqlLikePredicateParser.parse` | Parsing retains the namespace and produces the equivalent `ConditionNode` tree for each supported comparison and conjunction. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java","function":"GroupedRuleEvaluator.evaluate"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `ASHOK-101:AC-001` | account-boundary | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `ASHOK-101:AC-002` | grammar-and-rows | test | `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java` | primary | module-observed |

## Supporting files

None: no supporting configuration or documentation changes are required.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The SQL-like parser could accept malformed or unsupported syntax, so parser tests cover accepted grammar and rejection paths before API integration. The parser must construct the existing rule-condition tree only; it must never execute user text as SQL. Reusing `RuleEvaluator` keeps missing/null fields and incompatible comparisons aligned with current behavior, while namespace mismatch is rejected through the existing rule-validation response path. A separate endpoint preserves compatibility; rollback removes that route, its service path, models, parser, and evaluator adapter without modifying existing evaluation endpoints or stored rules.

## Prior lessons addressed

- `K-1a198fdd56d5`: The `ASHOK-101:AC-001` API test row covers the exact balance-100 boundary, the 101/active match, and the inactive non-match.
- `K-cea5c78fd393`: Does not apply because this feature returns predicate match booleans and does not calculate numeric outputs; the predicate boundary and outcomes are covered by `ASHOK-101:AC-001`.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=1e7f44e151e0207c20a492ee494908b242cf26bf2fbe3bccd947fc2d270279b6 status=captured projection=approved-summary representation-sha256=sha256:b02b6ff57cea11c8d8326de0757c910e0a67a9cb64b5e747a333fca435d32b1f brief-sha256=b02b6ff57cea11c8d8326de0757c910e0a67a9cb64b5e747a333fca435d32b1f expansion=sfref:v1:story:ashok-101:5584a23ac709ea835b6398022f02be4aa52ab2d6e04065075ccfc83dddc251c9 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-101`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `1e7f44e151e0207c20a492ee494908b242cf26bf2fbe3bccd947fc2d270279b6`

## Summary from “Agent brief”

Add rule evaluation over relation-like rows grouped by a rule's namespace. A rule author supplies a namespace-specific SQL-like predicate; the engine evaluates it independently for each row and reports whether that row matches. The account example is a predicate for `balance > 100 AND status = 'active'`; other namespaces may have different attributes. The Story also requires a rule grammar and functional tests run through Maven. The precise result representation and behavior for invalid or missing data remain open.

## Actors

- **Rule author/caller:** supplies the rule and its namespace; the Story does not define a distinct authorization model.
- **Rule engine:** evaluates the supplied predicate against rows in the named namespace.

## User scenarios

### S1 — Evaluate each account row against a rule

**Priority:** P1
**Actor:** Rule author/caller
**Context:** An account namespace contains relation-like rows with `balance` and `status` attributes.

- **Given** account rows with balances 101, 100, and 150, where the 101 row is active, the 100 row is active, and the 150 row is inactive
  **When** the engine evaluates `account.balance > 100 AND account.status = 'active'`
  **Then** it reports a match for the 101 active row and no match for the other two rows, evaluating each row independently.

### S2 — Evaluate namespace-specific attributes

**Priority:** P2
**Actor:** Rule author/caller

- **Given** a namespace whose attributes differ from the account example
  **When** a rule names that namespace and refers to its attributes
  **Then** the namespace selects the rows to evaluate and its rule may use its own attribute names; the engine does not require every namespace to use account fields.

## Failure and empty states

- **Empty:** A namespace with no rows produces no row-level evaluations.
- **Failure:** The Story does not specify behavior for an unknown namespace, malformed rule, missing attribute, or incompatible value; these remain open contract questions.
- **Partial:** The Story does not specify partial evaluation or dependency-failure behavior.

## Permissions

Not specified: the Story defines rule evaluation, not user roles or access control.

## Boundary conditions

- The example's strict `balance > 100` condition does not match a balance of exactly 100.
- No general row-count, size, or timeout limits are specified.
- Behavior for missing attributes, incompatible values, unknown namespaces, and malformed rules remains unspecified.

## Requirements

- A rule's namespace identifies the relation group whose rows are evaluated. *(S1, S2)* [ASHOK-101:REQ-001]
- The engine evaluates the rule independently against each row in the named namespace and makes a row-level match/no-match result observable. *(S1)* [ASHOK-101:REQ-002]
- The proposed minimum SQL-like grammar supports a namespace-qualified predicate, numeric `>` comparisons, string `=` comparisons, and `AND`, sufficient to express the pinned account example; attribute names may vary by namespace. The Maven test suite includes functional tests of this grammar and row-wise namespace evaluation [scope:SRI-e2761826092c]. *(S1, S2)* [ASHOK-101:REQ-003]
    For any: account row with numeric `balance` and string `status`, evaluated against the pinned account example
    Rule: match(row) = (row.balance > 100 AND row.status = 'active')

- For the example predicate, a row matches only when its balance is greater than 100 and its status equals `active`; the test cases include balance 100 and an inactive row. *(S1)* [ASHOK-101:AC-001]
- Maven tests include functional tests of the rule grammar and row-wise namespace evaluation, including the account example and namespace-specific attributes. *(S1, S2)* [ASHOK-101:AC-002]

## Non-functional requirements

None: the pinned Story specifies no non-functional requirement.

## Assumptions

The rule condition's namespace is the key used to select its relation group, and each namespace may have different attributes (recorded clarification, specification generation 1). The minimum grammar above is a proposed starting scope accepted for specification; it does not claim compatibility with a particular SQL dialect.

Open questions for later resolution: the exact result representation; behavior for unknown namespaces, missing attributes, malformed rules, and incompatible values; and the broader grammar or SQL dialect, if more than the proposed minimum is required.

## Out of scope

This specification does not claim full SQL compatibility, aggregation, projection, joins, or cross-namespace evaluation; none is requested by the pinned Story.

> Exact source expansion: `sfref:v1:story:ashok-101:5584a23ac709ea835b6398022f02be4aa52ab2d6e04065075ccfc83dddc251c9`. Use `singularity-flow show sfref:v1:story:ashok-101:5584a23ac709ea835b6398022f02be4aa52ab2d6e04065075ccfc83dddc251c9 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The repository inspection found a material interface mismatch to resolve before I can write an implementable plan. The current `/api/evaluate` accepts one JSON `RuleDefinition` and one data object; `/api/evaluate/batch` accepts multiple rules against one data object. Neither accepts a namespace’s relation rows, and the engine currently evaluates a `ConditionNode` tree rather than parsing a SQL-like expression. Please choose or describe the interface you want; the suggestions below preserve the existing endpoint contracts by default. _(version 1)_
  - **Answer:** new_endpoint
- **Q-002:** The approved specification asks for a SQL-like rule grammar; the current engine accepts a JSON condition tree. Which should callers provide? _(version 1)_
  - **Answer:** sql_text
- **Q-003:** Suggested shape: input rows grouped under their namespace (for example `account: [...]`) and output gives one match/no-match result corresponding to each input row. Confirm or describe your preferred JSON input and output shape. _(version 1)_
  - **Answer:** Use the suggested namespace-to-rows input and per-row match/no-match output
<!-- singularity-flow:planning-clarifications:end -->

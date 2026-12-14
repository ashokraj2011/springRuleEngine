<!-- singularity-flow:record-document sha256:8a4285b4298f8db65c8a3252aac290d01325407e8d41233865c6248a95945e65 -->
# Release conformance — ashok-101

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `ASHOK-101:REQ-001` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-eeb8178e97a0778325b6`: passed); source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `ASHOK-101:REQ-002` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-eeb8178e97a0778325b6`: passed); source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `ASHOK-101:REQ-003` | planned tests `src/test/java/com/ruleengine/RuleEngineApiTest.java` (run `TA-eeb8178e97a0778325b6`: passed), `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java` (run `TA-eeb8178e97a0778325b6`: passed); source `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | matched |
| `ASHOK-101:AC-001` | com.ruleengine.RuleEngineApiTest#evaluatesEachAccountRowAndReportsTheStrictBoundary, run `TA-eeb8178e97a0778325b6`: passed; source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `ASHOK-101:AC-002` | com.ruleengine.engine.SqlLikePredicateParserTest#parsesTheSupportedAccountGrammar, run `TA-eeb8178e97a0778325b6`: passed; com.ruleengine.engine.SqlLikePredicateParserTest#rejectsUnsupportedAndCrossNamespaceExpressions, run `TA-eeb8178e97a0778325b6`: passed; source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |

## Constitution conformance

No constitution article requires evidence in this Story.

## Exceptions

None recorded.

## Deviations

None accepted at convergence.

## Self-approval disclosures

None: no step was approved by the identity that produced it.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=19a5b091d1346cfb5d6622dcf6a14a2984b5e33c4c7a3203cab487ae2b257048 status=captured projection=approved-summary representation-sha256=sha256:816735134438923dd589d518c53a03c22a53d9b97e59ced910bacbbc03bca378 brief-sha256=5fadbe55b97f260e053f73aa82224dd173d344239293773117221137f6fe16d3 expansion=sfref:v1:story:ashok-101:5584a23ac709ea835b6398022f02be4aa52ab2d6e04065075ccfc83dddc251c9 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-101`
- Producer: `specification` generation 1
- Consumer: `release`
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

> Exact source expansion: `sfref:v1:story:ashok-101:5584a23ac709ea835b6398022f02be4aa52ab2d6e04065075ccfc83dddc251c9`. Use `singularity-flow show sfref:v1:story:ashok-101:5584a23ac709ea835b6398022f02be4aa52ab2d6e04065075ccfc83dddc251c9 --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=95a549a57da1db436f5959ecea111bd77eadcd1cf3773efaff9a86a06bfa5f8e status=captured projection=approved-summary representation-sha256=sha256:55b01f90d2c37c32f09fd5381cb4dc61dda6c0d9c6192c4b1f71c842b6efed02 brief-sha256=c1e144f6616766f374466d94af9962127f6b0a601edf1bd5b67f275c8d04b562 expansion=sfref:v1:story:ashok-101:a5a7086d5d2bd450a886f8bfeb858f12d066bd21b9920bb815fe181959448e08 -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-101`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `95a549a57da1db436f5959ecea111bd77eadcd1cf3773efaff9a86a06bfa5f8e`

## Summary from “Agent brief”

Add a separate `POST /api/evaluate/groups` endpoint while leaving existing evaluation routes and JSON `RuleDefinition` contracts unchanged. Accept a SQL-like predicate and namespace-keyed relation rows, parse the supported predicate into the existing `ConditionNode` model, and evaluate each row with the existing engine. Return one match boolean per row in input order. Prove the account boundary cases and grammar with Maven API and parser tests. The main risks are parser correctness and preserving current missing-value/comparison semantics.

## Test strategy

Each authoritative clause is proved as follows. Add exactly one row per clause, using its fully qualified ID (for example, `ASHOK-101:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `ashok-101`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ASHOK-101:AC-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | For the account predicate, balance 101 with active status matches; balance 100 and an inactive row do not. |
| `ASHOK-101:AC-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java` | new | Maven functional tests exercise the grammar and grouped row-wise evaluation for the account example and namespace-specific attributes. |
| `ASHOK-101:REQ-001` | `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The predicate namespace selects its corresponding relation rows. |
| `ASHOK-101:REQ-002` | `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java`, `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | There is exactly one match result per selected input row, in input order, and each result reflects that row's predicate evaluation. |
| `ASHOK-101:REQ-003` | `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` | `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The accepted grammar parses the namespace-qualified account comparisons and conjunction; it does not claim full SQL compatibility. |

## Risks and rollback

The SQL-like parser could accept malformed or unsupported syntax, so parser tests cover accepted grammar and rejection paths before API integration. The parser must construct the existing rule-condition tree only; it must never execute user text as SQL. Reusing `RuleEvaluator` keeps missing/null fields and incompatible comparisons aligned with current behavior, while namespace mismatch is rejected through the existing rule-validation response path. A separate endpoint preserves compatibility; rollback removes that route, its service path, models, parser, and evaluator adapter without modifying existing evaluation endpoints or stored rules.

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

> Exact source expansion: `sfref:v1:story:ashok-101:a5a7086d5d2bd450a886f8bfeb858f12d066bd21b9920bb815fe181959448e08`. Use `singularity-flow show sfref:v1:story:ashok-101:a5a7086d5d2bd450a886f8bfeb858f12d066bd21b9920bb815fe181959448e08 --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=9cc02a7ff7dd4e73fdc95ce2caea0e73559c71036223a01be18aaa9369609f73 status=captured projection=full representation-sha256=sha256:2989fb8bc192add18f070283685c698be926970d7cc2a1b03fe483cb80b9dd80 expansion=sfref:v1:story:ashok-101:6a52f47eb3bcc7199a331c7b6f961f1b63c847611d5663e8ef20baca61a85da7 -->

# ashok-101 — Implementation Summary

## Agent brief

Added `POST /api/evaluate/groups` without changing the existing evaluation routes. The endpoint parses the supported SQL-like predicate into the existing condition model, evaluates it row by row within the named namespace, and returns ordered match booleans. The parser supports only qualified `>`/`=` comparisons joined by `AND`; it does not execute SQL.

## Changed components and decisions

- `src/main/java/com/ruleengine/api/RuleController.java` — exposes the dedicated grouped-evaluation route while preserving existing routes. Tags: `ASHOK-101:REQ-001`, `ASHOK-101:REQ-002`, `ASHOK-101:AC-001`, `ASHOK-101:AC-002`.
- `src/main/java/com/ruleengine/service/RuleService.java` — delegates the new request to grouped evaluation. Tags: `ASHOK-101:REQ-001`, `ASHOK-101:REQ-002`.
- `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` — parses the allowed namespace-qualified comparisons and `AND` conjunction into `ConditionNode`; rejects unsupported or mixed-namespace expressions through existing validation handling. Tag: `ASHOK-101:REQ-003`.
- `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java` — selects the predicate namespace, evaluates each row through `RuleEvaluator`, and returns ordered per-row results. Tags: `ASHOK-101:REQ-001`, `ASHOK-101:REQ-002`, `ASHOK-101:AC-001`, `ASHOK-101:AC-002`.
- `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java` — defines the predicate and namespace-to-row-list input. Tag: `ASHOK-101:REQ-001`.
- `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` — returns the selected namespace and immutable match results. Tag: `ASHOK-101:REQ-002`.

The user selected a separate endpoint, SQL-like text input, and one result per input row. Missing/null fields and incompatible comparisons retain the existing evaluator's non-match behavior; an absent namespace and invalid syntax use the existing 400 validation response. No SQL execution, persistence change, or new dependency was introduced.

## Tests and operational notes

- `src/test/java/com/ruleengine/RuleEngineApiTest.java` — tagged API tests for the balance boundary, inactive rows, namespace-specific attributes, namespace selection, empty groups, and 200 seeded row-list cases for `ASHOK-101:AC-001`, `ASHOK-101:AC-002`, `ASHOK-101:REQ-001`, and `ASHOK-101:REQ-002`.
- `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java` — tagged grammar, rejection, and 200 seeded parser cases for `ASHOK-101:AC-002` and `ASHOK-101:REQ-003`.
- `mvn test -Dtest=RuleEngineApiTest,SqlLikePredicateParserTest` — passed after fixing a numeric-token parsing defect found by the initial run (13 tests, 0 failures, 0 errors).
- `mvn test` — passed (13 tests, 0 failures, 0 errors).
- `singularity-flow proof compile-rules --spec .sflow-state/artifacts/specification/spec.md --target junit5` — compiled one deterministic rule; `ASHOK-101:REQ-002` remained ambiguous in the generated IR, so its generated snippet was not used as runnable evidence. The seeded row-independence test covers that property directly.

## Learnings to carry forward

None.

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

> Exact source expansion: `sfref:v1:story:ashok-101:6a52f47eb3bcc7199a331c7b6f961f1b63c847611d5663e8ef20baca61a85da7`. Use `singularity-flow show sfref:v1:story:ashok-101:6a52f47eb3bcc7199a331c7b6f961f1b63c847611d5663e8ef20baca61a85da7 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

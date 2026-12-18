# Implementation plan — group-us


## Agent brief


Extend the existing `POST /api/evaluate` contract to accept the confirmed `op`/`terms` rule grammar alongside the existing `logic`/`conditions` grammar. Normalize both into the evaluator's current condition model, then evaluate namespace-scoped groups row-wise: every predicate in a group uses the same row, and a group passes when at least one row satisfies all its predicates. Keep namespace arrays and identifying fields intact; `namespace` selects the data array and `datasource` remains descriptive metadata. Verify the behavior through the existing Spring Boot API test harness and Maven.

## Approach

Keep the public endpoint, request envelope, response type, and existing rule format. Add a condition deserializer/normalizer that accepts `op`/`terms` and field descriptors (`name`, `namespace`, `datasource`, `evaluation_group`) and maps them to the evaluator's current logical and leaf nodes without losing evaluation-group identity. Preserve the existing `logic`/`conditions` and string-path grammar for current callers.

Extend evaluation to process the rule's existing logical tree while binding conditions with the same namespace and evaluation-group value to one row of that namespace array. Evaluate all predicates in a group against each candidate row and pass the group if any one row satisfies them all. Evaluate separate groups independently and let the existing nested `AND`/`OR` structure combine their results. Namespace selects the array; `datasource` does not select or partition data. Do not define a new per-row response format or mutate caller data.

The approved specification says identifying keys remain metadata with their rows. Keep each row as the evaluation context, so keys such as `mid`, `account_number`, and `transaction_id` remain associated with the row; do not add a response contract that the Story left unspecified. Existing `POST /api/evaluate` returns `EvaluationResponse`, and the repository already tests it with MockMvc.

## Affected surfaces

The change is limited to parsing/evaluation of rule conditions and API-level verification; the existing endpoint and response contract remain unchanged.


| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ConditionNode.java` | Preserve group metadata while retaining the existing evaluator node model. | [GROUP-US:REQ-001], [GROUP-US:REQ-002] |
| `src/main/java/com/ruleengine/model/ConditionNodeDeserializer.java` | Normalize both accepted rule grammars and field descriptors into condition nodes. | [GROUP-US:REQ-001] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate same-group predicates against one namespace row and aggregate a group as any matching row. | [GROUP-US:REQ-002], [GROUP-US:REQ-003] |
| `src/main/java/com/ruleengine/engine/FieldResolver.java` | Resolve fields from namespace-row data while preserving the row context and keys. | [GROUP-US:REQ-002], [GROUP-US:REQ-003] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Exercise both grammars and the namespace-array evaluation through the existing endpoint. | [GROUP-US:REQ-001], [GROUP-US:REQ-002], [GROUP-US:REQ-003], [GROUP-US:AC-001] |

## Sequencing

1. Extend `ConditionNode` with the evaluation-group metadata and add `ConditionNodeDeserializer` to normalize `op`/`terms`, field descriptors, and operator aliases while preserving the legacy JSON form. This establishes one validated internal rule model for both grammars.
2. Update field resolution/evaluation so a namespace selects its array, each group's predicates are checked against the same candidate row, and any row satisfying the whole group makes it pass. Keep distinct groups independent and compose them using their declared logical operators.
3. Add MockMvc functional coverage to `RuleEngineApiTest`, then run `mvn test` to verify the API contract, row binding, key retention, and legacy behavior.

## Test strategy

Use the existing MockMvc/Spring Boot API test harness and run `mvn test`. The functional test will post a rule and a JSON object with `customer`, `accounts`, `moneyMovement`, and `session` arrays to `POST /api/evaluate`. Assert that grouped account predicates cannot combine values from different rows, that a single matching row satisfies a group, that namespace resolution and row keys work, and that the legacy rule grammar still evaluates.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `GROUP-US:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven runs a functional test using the supplied rule grammar and namespace-array data, including grouped account rows. |
| `GROUP-US:REQ-001` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/ConditionNodeDeserializer.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The endpoint accepts the confirmed `op`/`terms` field-object grammar and continues to accept the existing rule grammar. |
| `GROUP-US:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Every group's predicates use one row; a group passes when one row satisfies all its predicates, with separate groups combined by the rule's logical operators. No predicates are assembled from different rows. |
| `GROUP-US:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Key fields stay attached to their namespace rows and are available to predicates; evaluation does not mutate the supplied data. |


## Correctness properties



| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `GROUP-US:REQ-002` | property | Finite JSON namespace arrays of records and valid grouped `AND`/`OR` rules | `RuleEvaluator.evaluate` | For each group, all its predicates are evaluated using values from one candidate row; the group passes iff at least one row satisfies all of them. No passing group may be assembled from predicates satisfied only by different rows. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluate"}
```


## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `GROUP-US:AC-001` | api-functional | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |


## Supporting files


## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Risks: the deserializer may accidentally change legacy rule interpretation; namespace/group binding may cross rows; and groups with no matching row may be mishandled. The functional API tests cover both accepted grammars, same-row and cross-row cases, and the specified any-row behavior. Keep the existing request and response envelope unchanged. If compatibility or evaluation tests fail, revert the grammar/evaluator changes while preserving the current endpoint behavior.

## Prior lessons addressed

- K-1a198fdd56d5: Test `balance > 100` at 100 and 101, and verify an inactive account fails the active-status predicate.
- K-001fd56e5fca: Does not apply because this plan does not change `SqlLikePredicateParser.parseString`.

## Open questions

None: the API contract, datasource semantics, and any-row group matching were confirmed during planning.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=3827cfe3a9bc2bf059b124a5962d09696897f83706c12105586fd07a6c6f9dd0 status=captured projection=approved-summary representation-sha256=sha256:799b9e127925cf66c8eba79ab413d317654cb3bb13b7995476d535237a586e28 brief-sha256=799b9e127925cf66c8eba79ab413d317654cb3bb13b7995476d535237a586e28 expansion=sfref:v1:story:group-us:7ca8281b7e9df7de47c7a5d60e0f12791f0b9b20b384fb39e17b850960beefd6 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `group-us`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `3827cfe3a9bc2bf059b124a5962d09696897f83706c12105586fd07a6c6f9dd0`

## Summary from “Agent brief”

Extend rule evaluation to handle entity namespaces represented by JSON arrays. Evaluate conditions within an evaluation group against the same entity row, preserving row-wise behavior and metadata keys. Support the nested logical rule grammar shown in the confirmed examples. No result serialization format or integration beyond rule evaluation is specified.

## Actors

- Rule-evaluation caller: supplies the rule and namespace data to be evaluated.
- Rule engine: evaluates rule conditions against the supplied data.

## User scenarios

### S1 — Evaluate grouped conditions over multiple entity rows

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** A rule has conditions for a customer and for multiple accounts in an `accounts` namespace. The namespace data is supplied as JSON and is an array of entity rows.

- **Given** a nested rule using `AND`/`OR`, field descriptors (`name`, `namespace`, and `datasource`), operators such as `gte`, `equal_to`, and `gt`, and account conditions marked with evaluation groups `"1"` and `"2"`  
  **When** the rule engine evaluates it against namespace data containing multiple rows  
  **Then** conditions in one evaluation group are evaluated against the same row of that namespace, without combining values from different rows to satisfy that group.

- **Given** namespace data whose entity rows carry their identifying keys as metadata  
  **When** the rule engine evaluates the rows  
  **Then** the evaluation remains row-wise and the identifying keys remain available as metadata associated with their rows.

### S2 — Verify rule grammar with functional tests

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** The project is tested with Maven.

- **Given** the confirmed nested rule and corresponding JSON namespace data  
  **When** the Maven test suite runs the rule-grammar functional test  
  **Then** the test verifies grouped, row-wise evaluation against the supplied data.

## Failure and empty states

- **Empty:** Behavior for an empty namespace array is not specified by the Story.
- **Failure:** Behavior for malformed rules, missing fields, or unavailable data is not specified by the Story.
- **Partial:** No partial-evaluation behavior is specified by the Story.

## Permissions

Not applicable: the Story describes rule evaluation and does not specify authorization.

## Boundary conditions

The Story sets no size, count, timing, or other numeric limits. Empty arrays and malformed or incomplete inputs are unspecified.

## Requirements

- The rule-evaluation input supports nested `AND`/`OR` terms whose conditions identify a field by name, namespace, and datasource, and provide an operator and comparison value. *(S1)* [GROUP-US:REQ-001]
- Namespace data supplied as JSON arrays is evaluated row-wise; each condition sharing an evaluation-group value within a namespace is matched against the same entity row, not values combined across rows. *(S1)* [GROUP-US:REQ-002]
- Entity identifying keys are retained as metadata associated with their namespace rows during evaluation. *(S1)* [GROUP-US:REQ-003]
- Maven tests include a functional test using a rule and data in the confirmed grammar and shape, verifying grouped row-wise evaluation. *(S2)* [GROUP-US:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

None: the Story specifies no non-functional target.

## Assumptions

- Rule and namespace data are provided to the rule engine; the Story does not define a transport or public integration.
- Evaluation-group identifiers associate conditions that must use the same namespace row. This reflects the supplied `"1"` and `"2"` examples; other grouping conventions are not specified.
- The result format is intentionally unspecified, as requested in clarification.

## Out of scope

- Defining an evaluation-result serialization format.
- Specifying behavior for invalid/missing fields, empty arrays, partial evaluation, or unavailable data.
- Adding a user interface, transport endpoint, or integration not present in the pinned request.

> Exact source expansion: `sfref:v1:story:group-us:7ca8281b7e9df7de47c7a5d60e0f12791f0b9b20b384fb39e17b850960beefd6`. Use `singularity-flow show sfref:v1:story:group-us:7ca8281b7e9df7de47c7a5d60e0f12791f0b9b20b384fb39e17b850960beefd6 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Should implementation extend the existing POST /api/evaluate request to accept your new op/terms + field-object grammar while retaining the existing logic/conditions + string-path grammar? _(version 1)_
  - **Answer:** Extend the existing POST /api/evaluate request to accept the new op/terms grammar.
- **Q-002:** In the example, field descriptors name datasource values but the JSON data is grouped by namespace. Should namespace alone select the array (datasource is descriptive metadata), or should data also be partitioned/selected by datasource? _(version 1)_
  - **Answer:** Yes; namespace selects the array and datasource is descriptive metadata, as in the recommended default.
- **Q-003:** Given the request is to check whether an account meets the conditions, what should make an evaluation group pass? _(version 1)_
  - **Answer:** At least one matching row in that namespace satisfies all predicates assigned to the evaluation group; distinct groups evaluate independently.
<!-- singularity-flow:planning-clarifications:end -->

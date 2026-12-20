# Implementation plan — dec-20-2

## Agent brief

The implementation will extend the existing Spring rule model and evaluator so nested rule terms can carry namespace and evaluation-group metadata. It will evaluate each namespace array element as an independent row, group terms by evaluation group, apply AND semantics, skip incomplete rows, and return per-row primary-key and boolean results. Unit and functional Maven tests will prove matching, non-matching, missing-field, key, and numeric-boundary behavior. The principal risks are preserving existing flat rule grammar behavior and defining stable result properties for primary keys and booleans.

## Approach

1. Add nested field metadata to the rule model while retaining compatibility with existing flat `field` strings.
2. Add evaluation-group and namespace-aware row processing in `RuleEvaluator`; use namespace declarations and row-local `keys` metadata to isolate rows.
3. Build an evaluation result containing the row's primary-key values and a boolean for each evaluated row, then expose it through the existing JSON API response model.
4. Add unit and MockMvc functional tests for nested grammar, AND evaluation groups, mixed rows, missing fields, namespace keys, and numeric boundaries.
5. Run `mvn test` and retain the Maven result as implementation evidence.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/ConditionNode.java` | Add nested rule-field metadata representation while preserving current leaf fields and JSON compatibility. | [DEC-20-2:REQ-002], [DEC-20-2:REQ-006] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Add namespace-array row iteration, evaluation-group grouping, AND aggregation, missing-field skipping, and per-row result assembly. | [DEC-20-2:REQ-001], [DEC-20-2:REQ-002], [DEC-20-2:REQ-003], [DEC-20-2:REQ-004] |
| `src/main/java/com/ruleengine/engine/FieldResolver.java` | Resolve namespace-aware row paths and nested values against each selected row. | [DEC-20-2:REQ-001], [DEC-20-2:REQ-005] |
| `src/main/java/com/ruleengine/model/EvaluationResponse.java` | Extend or add result fields needed for row primary-key values and the per-row boolean without removing existing fields. | [DEC-20-2:REQ-003], [DEC-20-2:AC-002] |
| `src/test/java/com/ruleengine/EvaluationGroupTest.java` | Add focused unit tests for nested grammar, grouping, missing fields, keys, mixed rows, and numeric boundaries. | [DEC-20-2:AC-001], [DEC-20-2:AC-002], [DEC-20-2:AC-003], [DEC-20-2:AC-004] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add functional MockMvc tests for evaluation-group JSON requests and per-row response behavior. | [DEC-20-2:AC-005], [DEC-20-2:REQ-006] |

## Sequencing

1. Extend the rule JSON model and validation so nested field metadata is accepted alongside existing flat fields.
2. Implement namespace and evaluation-group row evaluation in `RuleEvaluator`.
3. Update result data and JSON contracts to expose primary keys and booleans.
4. Add focused unit tests before extending the API functional test.
5. Run the complete Maven test suite and use failures to repair only this Story's implementation.

## Planning clarifications

- Nested rule terms remain in the pinned `{field:{name,namespace,datasource,evaluation_group},operator,value}` shape.
- Namespace primary keys are supplied in the data as a `keys` array in the namespace array context.
- Existing flat rule grammar remains supported to preserve existing behavior.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-20-2:AC-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | A row that matches every term in one evaluation group returns true; a row missing or failing any term returns false. |
| `DEC-20-2:AC-002` | `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | A mixed accounts array produces one entry per evaluated row with separate primary-key and boolean values. |
| `DEC-20-2:AC-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | A row missing a required field produces no true result entry. |
| `DEC-20-2:AC-004` | `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Account key values remain tied to each account namespace row and accounts are not merged with customers. |
| `DEC-20-2:AC-005` | - | `src/test/java/com/ruleengine/EvaluationGroupTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven unit and functional tests execute the nested rule grammar across matching, non-matching, missing-field, and key scenarios. |
| `DEC-20-2:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/engine/FieldResolver.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Namespace arrays are iterated by row rather than evaluated as a single flattened object. |
| `DEC-20-2:REQ-002` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Terms sharing an evaluation group use AND semantics. |
| `DEC-20-2:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Every evaluated row emits its primary-key values and boolean in the result collection. |
| `DEC-20-2:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Missing required fields cause row skip behavior. |
| `DEC-20-2:REQ-005` | `src/main/java/com/ruleengine/engine/FieldResolver.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | modified | Namespace-local keys are used without implicit cross-namespace merging. |
| `DEC-20-2:REQ-006` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing flat rule and API behavior remains covered while nested evaluation groups are added. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `DEC-20-2:AC-001`, `DEC-20-2:REQ-002` | property | Rule terms sharing one evaluation group and rows containing all or part of the referenced fields | `RuleEvaluator.evaluateEvaluationGroup` | The result is true only when every term in the group matches and false when any term fails or is missing. |
| P2 | `DEC-20-2:AC-002`, `DEC-20-2:REQ-003` | property | Namespace arrays with zero or more rows and declared keys | `RuleEvaluator.evaluateEvaluationGroups` | The result contains a boolean entry for each evaluated row and includes its declared primary-key values. |
| P3 | `DEC-20-2:AC-003`, `DEC-20-2:REQ-004` | example: missing-field behavior is bounded and explicitly covered | Rows with a required field absent | `RuleEvaluator.evaluateEvaluationGroups` | An incomplete row is skipped and does not add a true or false result. |
| P4 | `DEC-20-2:AC-004`, `DEC-20-2:REQ-005` | property | Two or more namespaces with independent declared key arrays | `RuleEvaluator.evaluateEvaluationGroups` | Rows remain namespace-local and are not merged by implicit keys. |
| P5 | `DEC-20-2:REQ-001` | example: array cardinality is finite and small in the API contract | Empty, single-row, and mixed namespace arrays | `RuleEvaluator.evaluateEvaluationGroups` | Empty arrays produce no entries; each array element is evaluated independently. |
| P6 | `DEC-20-2:REQ-006` | not-applicable: compatibility is proved by existing API examples and named regression tests, not a universal algebraic property | - | - | Existing flat rule behavior remains unchanged. |
| P7 | `DEC-20-2:AC-005` | example: Maven test coverage is demonstrated by named matching, non-matching, missing-field, namespace-key, and grammar scenarios | Unit and functional test suites | `mvn test` | The Maven suite exercises all required evaluation-group behaviors and exits successfully. |

## Independent check

```text
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateEvaluationGroup"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-20-2:AC-001` | unit-match | test | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | primary | module-observed |
| `DEC-20-2:AC-002` | unit-result | test | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | primary | module-observed |
| `DEC-20-2:AC-003` | unit-missing | test | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | primary | module-observed |
| `DEC-20-2:AC-004` | unit-keys | test | `src/test/java/com/ruleengine/EvaluationGroupTest.java` | primary | module-observed |
| `DEC-20-2:AC-005` | functional-grammar | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | exact-local-observed |

## Prior lessons addressed

- K-54ac100b4307: `src/test/java/com/ruleengine/EvaluationGroupTest.java` will assert exact numeric outputs for a strict numeric predicate, including balance 100 false and balance 101 true.
- K-1a198fdd56d5: `src/test/java/com/ruleengine/EvaluationGroupTest.java` will assert the strict greater-than boundary and the inactive-status negative outcome.

## Supporting files

None: no manifest, lockfile, CI configuration, or repository metadata change is planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Nested grammar incompatibility:** JSON deserialization or validation may reject existing rule shapes. Detection is a failed Maven test or a 400 response for an existing valid rule. Roll back by retaining the flat `field` branch and making nested metadata additive.
- **Key metadata mismatch:** Missing or misspelled keys can leave rows without primary-key values. Detection is unit assertions for key arrays and missing-key rows. Roll back by not emitting key values while preserving the row boolean until key handling is corrected.
- **Numeric boundary error:** Strict greater-than predicates may include or exclude the boundary incorrectly. Detection is unit tests for balance 100 and 101. Roll back to the existing numeric comparator while retaining the row grouping implementation.
- **Existing behavior regression:** Evaluator changes may alter flat-rule traces or output. Detection is `src/test/java/com/ruleengine/RuleEngineApiTest.java`. Roll back only the row-evaluation branch and keep existing evaluate behavior as the fallback.

## Assumptions

- The primary-key spelling is supplied consistently with the namespace row fields; planning does not infer or normalize misspelled key names.
- The implementation may choose existing Jackson/Java data structures for the result collection, but no existing API field contract is removed.
- No datasource or external service call is added in this phase.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=f427e0c2a88a83e100d7079369b69bf8d574dbe5406bc121299336f9c1a31002 status=captured projection=approved-summary representation-sha256=sha256:4d2b19e686a97250f221b5075f771959cc649a6705179be562370f2f91c89a41 brief-sha256=4d2b19e686a97250f221b5075f771959cc649a6705179be562370f2f91c89a41 expansion=sfref:v1:story:dec-20-2:32afaeaf8f82786340c8fb671db8e92067eb1cefc625c5d6d1606c77fb62a5e0 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-20-2`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `f427e0c2a88a83e100d7079369b69bf8d574dbe5406bc121299336f9c1a31002`

## Summary from “Agent brief”

Add evaluation-group-based rule evaluation for JSON array data in namespace entities. For a rule containing AND terms with the same `evaluation_group`, the rule engine shall evaluate those terms against each data row identified by that namespace's declared key metadata. Accounts and customers are separate namespaces; account rows carry customer ID and account number as keys. For any row with an absent required field or unmatched key/rule value, the engine shall skip that row. The result shall be a collection containing the evaluated primary-key result and a boolean for each row. Unit and functional Maven tests shall verify row-wise AND evaluation and key handling.

## Actors

- **Rule author:** supplies a rule JSON document and assigns fields to namespaces and evaluation groups.
- **Rule engine consumer:** submits JSON namespace data and requests evaluation.
- **Automated test suite:** verifies rule grammar and evaluation behavior.

## User scenarios

### S1 — Evaluate matching accounts row by row

**Priority:** P1
**Actor:** Rule engine consumer
**Context:** The `accounts` namespace contains an array of account rows, and the namespace metadata defines customer ID and account number as the primary key.

- **Given** the accounts namespace contains one matching row and one non-matching row with declared primary keys.
  **When** the engine evaluates an AND rule with `evaluation_group: "1"` against the accounts array.
  **Then** the result collection contains separate entries for both rows, with true for the matching row and false for the non-matching row.

### S2 — Skip a row with missing required data

**Priority:** P1
**Actor:** Rule engine consumer
**Context:** Namespace data contains account rows and one or more required fields may be absent.

- **Given** the accounts namespace contains a row missing a field referenced by a rule term.
  **When** the engine evaluates the rule against that row.
  **Then** the engine skips the row without producing a true result for it.

### S3 — Preserve namespace and key separation

**Priority:** P2
**Actor:** Rule author
**Context:** The input has separate `accounts` and `customers` namespace arrays with namespace-specific primary-key metadata.

- **Given** rule terms reference fields in an accounts row and a separate customers row.
  **When** the engine forms and evaluates rows.
  **Then** it uses each namespace's own key definition and does not merge account rows across customers or account numbers.

### S4 — Unit and functional rule-grammar verification

**Priority:** P1
**Actor:** Automated test suite
**Context:** Maven test infrastructure is available for the rule grammar.

- **Given** Maven unit tests and functional tests use representative evaluation-group rules and JSON data.
  **When** unit tests and functional tests execute.
  **Then** matching, non-matching, missing-field, and namespace-key behaviors are exercised by named rule grammar tests. [scope:SRI-e2761826092c]

## Failure and empty states

- **Empty:** An empty namespace array produces an empty result collection.
- **Failure:** Invalid rule structure is outside this specification; existing rule grammar behavior shall remain unchanged.
- **Partial:** If one row is incomplete or has no required field, skip that row and evaluate the remaining rows.

## Permissions

Not applicable: this is a library-level rule evaluation capability with no role or authorization model described in the pinned source.

## Boundary conditions

- An evaluation row is an element of the selected namespace array.
- A namespace array is evaluated independently; `accounts` and `customers` do not imply a shared implicit primary key.
- The primary-key fields are supplied as metadata with each namespace's data.
- An empty namespace array produces no evaluated rows.
- A row with one or more missing required fields is skipped.
- A row with all required fields present is evaluated once against each term in the same evaluation group.
- No numeric precision, array size limit, timeout, or result ordering guarantee is specified by the pinned source.

## Requirements

- The engine shall read namespace data as arrays and evaluate one namespace element as one row. *(S1)* [DEC-20-2:REQ-001]
- The engine shall group rule terms by the term field's `evaluation_group` and evaluate terms in the same group together with AND semantics. *(S1)* [DEC-20-2:REQ-002]
- The engine shall emit one result entry for each evaluated row containing the row's declared primary-key values and a boolean result. *(S1)* [DEC-20-2:REQ-003]
- The engine shall skip an evaluated row when a required field is absent. *(S2)* [DEC-20-2:REQ-004]
- The engine shall apply each namespace's own declared primary-key metadata and shall not infer an implicit key across namespaces. *(S3)* [DEC-20-2:REQ-005]
- The engine shall leave existing rule-grammar behavior unchanged while adding evaluation-group support. *(S4)* [DEC-20-2:REQ-006]

- A matching row shall produce `true` when every term in its evaluation group matches. *(S1)* [DEC-20-2:AC-001]
- A collection containing mixed matching and non-matching rows shall preserve a separate boolean entry for each evaluated row. *(S1)* [DEC-20-2:AC-002]
- A row with an absent required field shall not produce a result entry or true result. *(S2)* [DEC-20-2:AC-003]
- Account rows shall use customer ID and account number as their declared account primary-key fields; separate namespaces shall remain separate. *(S3)* [DEC-20-2:AC-004]
- Maven unit tests shall cover matching, non-matching, missing-field, and namespace-key behavior, and functional tests shall execute a rule-grammar example for this feature. [scope:SRI-e2761826092c] *(S4)* [DEC-20-2:AC-005]

## Non-functional requirements

None: the pinned source specifies no measurable latency, throughput, availability, privacy, retention, or accessibility requirement.

## Assumptions

- **Assumption:** The namespace data includes its key metadata; the key is not inferred from a rule unless namespace metadata explicitly supplies it. *(S3)*
- **Assumption:** A JSON boolean value in a result collection is the boolean per evaluated row. The exact JSON property names for primary-key values and the boolean are implementation-defined unless existing project conventions specify them. *(S1)*

## Out of scope

- UI presentation or API endpoint design.
- Datasource connection implementation for `CASGraphQL`.
- Numeric precision limits, ordering guarantees, and performance targets not stated by the pinned source.
- Authorization and role models.
- Changes to rule grammar outside evaluation-group and namespace-row behavior.

> Exact source expansion: `sfref:v1:story:dec-20-2:32afaeaf8f82786340c8fb671db8e92067eb1cefc625c5d6d1606c77fb62a5e0`. Use `singularity-flow show sfref:v1:story:dec-20-2:32afaeaf8f82786340c8fb671db8e92067eb1cefc625c5d6d1606c77fb62a5e0 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Should rule terms remain nested as `{field:{name,namespace,datasource,evaluation_group},operator,value}` or should the implementation flatten it to existing fields such as `field`, `operator`, and evaluation group separately? _(version 1)_
  - **Answer:** Yes, keep the nested rule term field shape.
- **Q-002:** Where and how should namespace primary keys be supplied? _(version 1)_
  - **Answer:** In the data; the account array should include `keys`: `["account_mumber", "customer_id"]`.
<!-- singularity-flow:planning-clarifications:end -->

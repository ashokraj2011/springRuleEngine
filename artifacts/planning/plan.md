# Implementation plan — dec-16

## Agent brief

Extend the existing `POST /api/evaluate` contract so `data` can carry an ordered account collection while preserving the current scalar response fields for legacy requests. Add an optional ordered row-results field to `EvaluationResponse`; reuse `RuleDefinition`, `ConditionNode`, `RuleValidator`, `FieldResolver`, and `ValueComparator` for each row rather than creating a second grammar. Update `RuleEvaluator`/`RuleService` to evaluate rows in input order and reject invalid row data, then add MockMvc functional coverage in `RuleEngineApiTest` and run `mvn test`. Main risks are response-record compatibility, numeric boundary handling, and accidental reordering.

## Approach

1. Extend the request data contract with a named ordered account collection while retaining the existing map-based scalar shape.
2. Extend `EvaluationResponse` with an optional row-results collection and preserve the existing fields for scalar requests; define collection responses as ordered per-row results without introducing an aggregate-only contract.
3. Add a row-evaluation path in `RuleEvaluator` that validates the rule once, evaluates the existing logical/leaf grammar against each row, and preserves collection order. Treat missing, null, and non-numeric required values as validation failures rather than false matches.
4. Keep `RuleService` and `RuleController` as the existing delegation boundary; update only DTO mapping and service/evaluator delegation needed by the evolved `/api/evaluate` contract.
5. Add functional API cases for matching/non-matching rows, the exact balance boundary, invalid row/rule input, and empty rows. Run the existing Maven test command as the release check.

## Affected surfaces

The observed entry point is `RuleController.evaluate`, which delegates through `RuleService.evaluateAdHoc` to `RuleEvaluator.evaluate`; the current request uses `EvaluationRequest.data` and the response is `EvaluationResponse`. The selected interface decision is to evolve only `POST /api/evaluate`; `/api/evaluate/batch`, stored-rule endpoints, persistence, authorization, and UI remain unchanged.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/EvaluationRequest.java` | Accept the ordered named account collection within the existing `data` contract while retaining scalar data compatibility. | [DEC-16:REQ-001], [DEC-16:REQ-002], [DEC-16:REQ-004] |
| `src/main/java/com/ruleengine/model/EvaluationResponse.java` | Add an optional ordered row-results representation without removing existing scalar response fields. | [DEC-16:REQ-002] |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate the existing rule grammar once per input row, enforce invalid-input rejection, preserve order, and keep scalar evaluation behavior. | [DEC-16:REQ-001], [DEC-16:REQ-002], [DEC-16:REQ-003], [DEC-16:REQ-004] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Continue delegating `/api/evaluate` to the evaluator with the evolved request/response models. | [DEC-16:REQ-001], [DEC-16:REQ-002] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add grammar-based row-wise functional tests and preserve existing endpoint coverage. | [DEC-16:AC-001] |

## Sequencing

1. Add request/response model support and compatibility mapping; this unblocks the row-oriented endpoint shape.
2. Implement the evaluator row loop using existing validation, field resolution, comparison, and logical-AND behavior; this unblocks behavior tests.
3. Wire service/controller delegation and add API tests for success, boundary, invalid, and empty cases.
4. Run `mvn test`; reconcile any changed response constructor call sites and retain scalar endpoint behavior before handoff.

## Test strategy

Each authoritative clause is proved by the exact functional test file listed in the table below. `Expected paths` contains product source only and `Planned tests` contains test files only; all paths are repository-relative and backticked. The inherited verification method is `test` for every approved clause.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-16:AC-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Maven functional tests exercise the supported grammar and ordered row-wise results. |
| `DEC-16:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each row applies balance greater than 100 AND status active through the existing rule grammar. |
| `DEC-16:REQ-002` | `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response contains one ordered row result per input tuple, including non-matches. |
| `DEC-16:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Malformed rules and missing, null, or non-numeric row values are rejected and never become matches. |
| `DEC-16:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A valid empty account collection returns no row results. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `DEC-16:REQ-001` | property | finite ordered rows with customer/account identity, numeric balance, and status | `RuleEvaluator.evaluate` | Every row matches exactly when balance > 100 and status == active. |
| P2 | `DEC-16:REQ-002` | property | any finite ordered row collection | `RuleEvaluator.evaluate` | Result row count equals input row count and each result retains its input position. |
| P3 | `DEC-16:REQ-003` | property | rows with missing, null, or non-numeric required values and malformed rules | `RuleEvaluator.evaluate` | Invalid rule or row input is rejected rather than represented as a successful match. |
| P4 | `DEC-16:REQ-004` | property | empty ordered row collection with a valid rule | `RuleEvaluator.evaluate` | The returned row-results collection is empty. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluate"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-16:AC-001` | maven-functional-tests | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

None: no manifest, lockfile, CI, runtime configuration, or documentation change is planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The response record is a Java record, so adding a component can break constructor call sites; compile and full Maven tests detect this, and update all affected constructors in one change. Numeric comparison can mishandle the exact threshold or non-numeric values; API tests cover 100, 101 active, inactive, null, and non-numeric cases. A collection loop could reorder rows or accidentally alter scalar behavior; tests assert input order and retain the existing scalar tests. Rollback is a source-only revert of the model/evaluator/test changes, leaving stored rules, batch evaluation, and existing scalar endpoint behavior untouched.

## Prior lessons addressed

- `K-1a198fdd56d5`: The planned API tests cover balance exactly 100 as non-matching, balance 101 with active status as matching, and inactive status as non-matching.
- `K-001fd56e5fca`: Does not apply because this Story does not change `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` or its `parseString` path; the relevant numeric boundary is covered in `RuleEvaluator` functional tests.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=549ebfd8cbe57aca8a04b557688452ac8f833fc9d5276701d296e3b61993f81e status=captured projection=approved-summary representation-sha256=sha256:7126e68dc4ebb5a75422ea51302df64512df5b49691a407221e41c35bff2b267 brief-sha256=7126e68dc4ebb5a75422ea51302df64512df5b49691a407221e41c35bff2b267 expansion=sfref:v1:story:dec-16:168a16c66453cbe8a0068f7e0970c9c49b0e2b9ecc3c501f3fae24d2cc1bd2af -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-16`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `549ebfd8cbe57aca8a04b557688452ac8f833fc9d5276701d296e3b61993f81e`

## Summary from “Agent brief”

Add row-wise rule evaluation for a customer's ordered account tuples. A rule author defines named-field comparisons for balance greater than 100 and status equal to active, joined with AND; the engine evaluates every tuple independently and returns per-row results while preserving input order. The principal actor is the caller of the rule engine; the existing engine/API remains the integration boundary. The scope includes named customer/account identity, balance and status attributes, grammar-based functional tests, and Maven test execution. Malformed rules and missing, null, or non-numeric values are rejected explicitly. OR, parentheses, additional operators, new UI, and new performance targets are excluded.

## Actors

The rule-engine caller supplies ordered tuples and a rule and may inspect the resulting per-row evaluations. The rule evaluator parses and applies the supplied rule; it does not own customer data or authorization. No additional human roles or permissions are introduced.

## User scenarios

### S1 — Evaluate each account tuple against the active-balance rule

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** Multiple customer account tuples are available in a defined input order, and the rule grammar accepts named fields.

- **Given** ordered tuples containing a customer/account identity, numeric balance, and status
  **When** the caller evaluates `balance > 100 AND status = active`
  **Then** the engine evaluates every tuple independently and returns one result per input row in the same order, identifying matching rows where both predicates are true.

### S2 — Handle a row that does not satisfy the rule

**Priority:** P2
**Actor:** Rule-engine caller
**Context:** At least one ordered tuple has a balance at or below 100 or a status other than active.

- **Given** a valid tuple set containing matching and non-matching rows
  **When** the caller evaluates the active-balance rule
  **Then** each non-matching row is reported as non-matching without changing the order or result count.

### S3 — Reject invalid rule or tuple input

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A rule is malformed, or a tuple is missing a required field or contains null or non-numeric balance data.

- **Given** malformed rule syntax or invalid tuple data
  **When** the caller requests evaluation
  **Then** the engine rejects the invalid input explicitly and does not report it as a successful match.

### S4 — Evaluate an empty tuple collection

**Priority:** P2
**Actor:** Rule-engine caller
**Context:** No account tuples are supplied.

- **Given** an empty ordered tuple collection and a valid rule
  **When** the caller requests evaluation
  **Then** the engine returns an empty per-row result without inventing a matching row.

## Failure and empty states

- **Empty:** No tuples produce an empty result collection; no match is fabricated.
- **Failure:** Invalid rule syntax or invalid tuple values are rejected explicitly; no per-row success result is emitted for rejected input.
- **Partial:** A valid tuple collection is evaluated row by row, so matching and non-matching rows are both represented in order.

## Permissions

Not applicable: this is a library/rule-engine behavior change and introduces no new authorization role or protected operation.

## Boundary conditions

The Story defines no tuple-count, field-length, timeout, or numeric-range limit. The evaluator preserves the supplied tuple order for any supported collection size. The threshold boundary is explicit: balance exactly 100 does not satisfy `balance > 100`; a balance greater than 100 may satisfy the balance predicate only when status is active. Null and non-numeric balances are invalid rather than matches. No additional floating-point special-value behavior is specified; existing platform/parser behavior remains an assumption.

## Requirements

- The evaluator accepts the scoped named-field grammar for `balance > 100 AND status = active` and applies both comparisons to each ordered tuple independently. *(S1)* [DEC-16:REQ-001]
    For any: customerId, numeric balance, and status values from one input row
    Rule: rowMatches(customerId, balance, status) == (balance > 100 AND status == active)
- The evaluator returns one result for every input tuple in original order, distinguishing matching and non-matching rows. *(S2)* [DEC-16:REQ-002]
- The evaluator explicitly rejects malformed rules and tuples with missing, null, or non-numeric required values; such input is not a match. *(S3)* [DEC-16:REQ-003]
- An empty valid tuple collection produces an empty result collection. *(S4)* [DEC-16:REQ-004]

- Maven tests pass and functional tests exercise the supported rule grammar and row-wise evaluation for the example rule. *(S1)* [DEC-16:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

None: this Story specifies functional rule evaluation and test evidence, but no new latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

 - The existing rule-engine integration boundary and public APIs remain the place where callers provide tuples and receive evaluation results; preserving them outside this feature is required by the clarification.
 - Named attributes are authoritative for tuple evaluation, input order is meaningful, and the tuple's customer/account identity is retained alongside balance and status.
 - OR, parentheses, and additional comparison operators are deferred; the supported grammar is limited to the stated AND example.
 - Existing platform/parser behavior governs unspecified numeric special values because no additional behavior was supplied.

## Out of scope

- It does not add OR, parentheses, or operators beyond the named comparisons needed for the example.
- It does not add a UI, customer-data persistence, authorization model, aggregate result, or new public API unless required by the existing integration boundary.
- It does not define a new performance target or silently coerce invalid input.

> Exact source expansion: `sfref:v1:story:dec-16:168a16c66453cbe8a0068f7e0970c9c49b0e2b9ecc3c501f3fae24d2cc1bd2af`. Use `singularity-flow show sfref:v1:story:dec-16:168a16c66453cbe8a0068f7e0970c9c49b0e2b9ecc3c501f3fae24d2cc1bd2af --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found a material interface gap: the existing API evaluates one `data` map per rule at `POST /api/evaluate`, while `POST /api/evaluate/batch` evaluates multiple rules against the same map and returns one result per rule. The approved specification requires one result per account tuple, preserving tuple order. Which integration shape should the implementation plan target? _(version 1)_
  - **Answer:** Extend POST /api/evaluate data to contain an ordered account collection and return per-row results; evolve the response contract as needed.
- **Q-002:** The selected `POST /api/evaluate` extension still leaves the response compatibility shape material: existing callers receive one `EvaluationResponse`, while row-wise evaluation needs ordered per-row results. Which response policy should the plan implement? _(version 1)_
  - **Answer:** Keep the existing EvaluationResponse shape and add an optional ordered row-results field when data contains accounts; preserve existing scalar fields for legacy requests.
<!-- singularity-flow:planning-clarifications:end -->

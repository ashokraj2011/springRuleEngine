# Implementation plan — dec-16-2

## Agent brief

Extend the existing `/api/evaluate/batch` contract to accept ordered evaluation rows while
preserving its existing rule-list behavior for current callers. Add row/key metadata to the
batch request and response models, route each row through the existing `RuleEvaluator`
grammar and validation path, and retain row order. Prove the change with focused API
functional cases plus the full Maven test suite. Main risks are backward compatibility of
the JSON contract and preserving rule validation semantics while adding row validation.

## Approach

1. Extend `BatchEvaluationRequest` with an ordered row representation and caller-configured
   key-field names while retaining the existing fields and defaults.
2. Update `RuleController` and `RuleService` only as needed to pass the row-wise request
   through the existing service boundary.
3. Add row-wise evaluation in `RuleEvaluator`, reusing `ruleValidator`, field resolution,
   comparison, logical evaluation, output resolution, and repository-standard validation
   errors. Attach configured key values to each row result and preserve input order.
4. Extend `BatchEvaluationResponse`/`EvaluationResponse` consistently so existing batch
   responses remain valid and new row metadata is observable.
5. Add functional API tests for the example, strict balance boundary, configurable keys,
   order, and invalid input; run `mvn test`.

Extending the batch contract is the selected approach because the person chose it during
Planning clarification. Compatibility is handled by keeping existing rule-list requests
valid and making the new row representation explicit rather than silently changing the
meaning of the current single `data` map.

## Affected surfaces

The HTTP batch API, request/response models, service delegation, evaluator, and existing
API test class are the planned product/test surfaces. No persistence, UI, or new endpoint
is planned.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | Add ordered rows and configurable key-field contract while preserving existing batch fields. | `DEC-16-2:REQ-001`, `DEC-16-2:REQ-002` |
| `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | Represent ordered row outcomes and aggregate counts without dropping existing response fields. | `DEC-16-2:REQ-001`, `DEC-16-2:REQ-002` |
| `src/main/java/com/ruleengine/model/EvaluationResponse.java` | Carry optional per-row key metadata. | `DEC-16-2:REQ-002` |
| `src/main/java/com/ruleengine/api/RuleController.java` | Keep `POST /api/evaluate/batch` as the entry point and preserve validation handling. | `DEC-16-2:AC-001` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Delegate the extended batch request without changing storage behavior. | `DEC-16-2:REQ-001` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate each ordered row through the existing grammar and attach key metadata. | `DEC-16-2:REQ-001`, `DEC-16-2:REQ-002`, `DEC-16-2:REQ-003` |

## Sequencing

1. Define compatible request/response model changes and bean-validation rules.
2. Implement service/controller delegation and row-wise evaluator behavior.
3. Add functional coverage for matching, non-matching, ordering, metadata, strict
   boundaries, and invalid input.
4. Run `mvn test`; use failures to repair contract or evaluator behavior before handoff.

## Test strategy

Each approved clause is proved through the existing Spring MockMvc API test and the full
Maven Surefire run. Product paths and test paths are kept separate below; no visual or
inspection proof is required.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-16-2:AC-001` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Maven and functional tests pass for the row-wise composite-key example using the existing rule grammar. |
| `DEC-16-2:AC-002` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Functional assertions demonstrate grammar evaluation, row-wise outcomes, configurable key metadata, and preserved input order. |
| `DEC-16-2:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each valid ordered row is evaluated independently with the existing grammar, including the balance/status expression. |
| `DEC-16-2:REQ-002` | `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Result sequence order matches input order and each result exposes configured key values. |
| `DEC-16-2:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Missing keys/attributes, malformed rows, and invalid expressions produce a validation failure rather than a successful result. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `DEC-16-2:REQ-001` | property | ordered rows with numeric balance and active/inactive status values | `RuleEvaluator.evaluateBatch` | For every valid row i, the result outcome equals the existing grammar evaluation of `balance[i] > 100 AND status[i] = active`, independently of other rows. |
| P2 | `DEC-16-2:REQ-002` | property | ordered rows with any configured non-empty key-field names | `RuleEvaluator.evaluateBatch` | Result i corresponds to input i and contains each configured key value copied from input i. |
| P3 | `DEC-16-2:REQ-003` | property | rows with a missing key/attribute, malformed shape, or invalid expression | `RuleEvaluator.evaluateBatch` | Any invalid row or expression causes validation rejection and no successful row result. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateBatch"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-16-2:AC-001` | maven-functional | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-16-2:AC-002` | row-order-metadata | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

None: no manifest, lockfile, CI, or repository configuration change is planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The main risk is breaking existing `/api/evaluate/batch` payloads while adding ordered rows;
compatibility tests retain the current rule-list/data shape and the new shape is validated
separately. A second risk is changing evaluation semantics when rows are iterated; API
assertions cover the strict balance boundary, active/inactive outcomes, metadata, and order.
If validation or compatibility fails, revert the model/controller/evaluator changes together;
no persistence migration or irreversible deployment step is planned.

## Prior lessons addressed

- **K-1a198fdd56d5:** Covered by the planned API cases for balance `100` (false), balance
  `101` with active status (true), and inactive status (false).
- **K-001fd56e5fca:** Does not apply because this Story does not change
  `SqlLikePredicateParser.parseString`; the planned strict comparison cases still exercise
  the existing comparator boundary through `RuleEvaluator.evaluateBatch`.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=951755e120aa69933b9040ef3b08e9f019a933d911b723a328971767c3785dc0 status=captured projection=approved-summary representation-sha256=sha256:f150ba016f0507febbbb0a75ec52b2cf6e30bb75ea683e4a64ba5fe5093778cd brief-sha256=f150ba016f0507febbbb0a75ec52b2cf6e30bb75ea683e4a64ba5fe5093778cd expansion=sfref:v1:story:dec-16-2:2a4d71f349e56b22d9df5573876c8264f4ad9dd1cdd3b1ea5852a5909c7f7007 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-16-2`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `951755e120aa69933b9040ef3b08e9f019a933d911b723a328971767c3785dc0`

## Summary from “Agent brief”

The rule engine must support evaluation of ordered input tuples row by row for customers
with multiple accounts. Callers configure the fields that identify each row, and every
evaluated result retains those key values as metadata. The principal actor is an
application integrator invoking the existing rule grammar/parser. The primary example
evaluates `balance > 100 AND status = active` for each account, preserving input order.
Invalid rows or expressions are rejected using repository-standard validation errors.
This Story covers row-wise evaluation and functional/Maven verification; grouping,
aggregation, updates, deletes, persistence changes, and new performance targets are
excluded unless already supported.

## Actors

- **Application integrator:** supplies ordered tuples, configured key-field names, and a
  rule expression; may consume row-wise evaluation results and their metadata.
- **Rule engine:** evaluates each row with the existing grammar/parser, preserves key
  metadata and ordering, and reports validation failures.
- **Test maintainer:** runs Maven and functional tests; has no authority to broaden the
  feature scope.

## User scenarios

### S1 — Evaluate each account row while retaining its configured composite key

**Priority:** P1  
**Actor:** Application integrator  
**Context:** A customer has multiple account rows represented as ordered tuples containing
configured key fields and rule attributes.

- **Given** ordered rows containing `customerId`, `accountNumber`, `balance`, and `status`,
  with `customerId` and `accountNumber` configured as the composite key
  **When** the integrator evaluates the existing rule grammar expression
  `balance > 100 AND status = active`
  **Then** the engine evaluates each row independently, returns the outcomes in input
  order, and retains both configured key values as metadata on each result.

- **Given** the same row-wise operation with a different configured set of key-field names
  **When** the integrator evaluates the rule
  **Then** the result metadata contains the values of those configured fields without
  requiring the key names to be fixed to the example.

### S2 — Reject malformed rows or invalid rule input

**Priority:** P1  
**Actor:** Application integrator  
**Context:** Input is missing a configured key or rule attribute, contains a malformed row,
  or contains an invalid rule expression.

- **Given** one or more rows or an expression that fails the input requirements
  **When** the integrator requests evaluation
  **Then** the engine rejects the request with a clear repository-standard validation
  error and does not return a successful evaluation result.

### S3 — Verify the feature through the project test workflow

**Priority:** P1  
**Actor:** Test maintainer  
**Context:** The implementation and functional tests are available in the Maven project.

- **Given** the row-wise composite-key example and its rule-grammar functional cases
  **When** the maintainer runs the Maven test workflow
  **Then** the Maven tests and functional tests execute and pass for the specified behavior.

## Failure and empty states

- **Empty:** An empty input sequence produces no row outcomes and does not invent key
  metadata; behavior for an empty sequence follows the existing engine contract.
- **Failure:** Missing configured key fields, missing rule attributes, malformed rows, or an
  invalid expression is rejected with a repository-standard validation error.
- **Partial:** A request does not return a successful partial result when any input is
  invalid; the operation reports validation failure instead.

## Permissions

Any application integrator able to invoke the existing rule engine API/library may supply
the rows, configured key fields, and expression. This Story introduces no new role,
authorization boundary, or privileged operation. A caller without access to the existing
engine invocation receives the existing access failure rather than a new feature-specific
response.

## Boundary conditions

- Key-field names are caller-configured; the implementation must not assume that
  `customerId` and `accountNumber` are universal names.
- Every evaluated result retains the configured key values and the original row order.
- Missing configured keys, missing rule attributes, malformed rows, and invalid expressions
  are validation failures, not successful false evaluations.
- The request specifies no maximum row count, timeout, throughput, or new performance
  target. Existing platform limits and behavior apply.
- Grouping, aggregation, updates, deletes, and persistence changes are excluded unless
  already provided by the existing engine.

## Requirements

- The engine evaluates an ordered tuple sequence row by row using the existing rule
  grammar/parser, including the example `balance > 100 AND status = active`, and returns
  one outcome per valid input row. *(S1)* [DEC-16-2:REQ-001] [scope:SRI-6012010b7ce8]
    For any: ordered input sequence whose rows contain the configured rule attributes
    Rule: outcome[i] = (balance[i] > 100 AND status[i] = active) for every valid row index i.
- The engine preserves input order in its row outcomes and retains every caller-configured
  key field and value as result metadata; the example composite key is `customerId` plus
  `accountNumber`. *(S1)* [DEC-16-2:REQ-002]
    For any: valid ordered input sequence and configured key-field names
    Rule: result[i].metadata[key] = input[i][key] for every configured key and result[i] corresponds to input[i].
- The engine rejects missing configured keys, missing rule attributes, malformed rows, and
  invalid rule expressions with a clear repository-standard validation error and no
  successful evaluation result. *(S2)* [DEC-16-2:REQ-003]
- Maven tests and functional tests based on the rule grammar cover the row-wise
  composite-key example and pass. *(S3)* [DEC-16-2:AC-001] [scope:SRI-e2761826092c]
- Functional verification demonstrates the grammar expression, row-wise evaluation,
  composite-key metadata, and preserved input order. *(S1, S3)* [DEC-16-2:AC-002] [scope:SRI-60b2220be12d]

## Non-functional requirements

None: this Story adds no latency, throughput, availability, accessibility, privacy, or
retention target, and the clarification explicitly establishes no new performance target.

## Assumptions

- The existing rule grammar/parser remains the source of truth for expression syntax and
  operator semantics.
- Existing engine behavior defines the representation of an empty input sequence and the
  repository-standard validation error format.
- Persistence and grouping capabilities, if already present, are not changed by this Story.

## Out of scope

- Grouping or aggregation across rows.
- Updates, deletes, or persistence/schema changes.
- Replacing or extending the existing rule grammar beyond the example needed for functional
  coverage.
- New UI, endpoint, authorization model, row-count limit, or performance target.

> Exact source expansion: `sfref:v1:story:dec-16-2:2a4d71f349e56b22d9df5573876c8264f4ad9dd1cdd3b1ea5852a5909c7f7007`. Use `singularity-flow show sfref:v1:story:dec-16-2:2a4d71f349e56b22d9df5573876c8264f4ad9dd1cdd3b1ea5852a5909c7f7007 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which public interface should the implementation use for row-wise evaluation? The current `/api/evaluate/batch` endpoint accepts one data map and a list of rules, so extending it to accept ordered rows would change its contract; adding a dedicated endpoint/model would preserve existing callers but introduce a new surface. _(version 1)_
  - **Answer:** extend_batch
<!-- singularity-flow:planning-clarifications:end -->
| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-16-2:AC-001` | maven-functional | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
| `DEC-16-2:AC-002` | row-order-metadata | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

None: no manifest, lockfile, CI, or repository configuration change is planned.

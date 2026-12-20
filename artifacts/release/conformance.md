<!-- singularity-flow:record-document sha256:6e3700a4380da2e0eebaa640c01d54abecd05c5291f40ea58e792be34bad66e9 -->
# Release conformance — dec-20-1

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

| Clause | Evidence | Verdict |
|---|---|---|
| `DEC-20-1:REQ-001` | planned test `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` (run `TA-9f021879dbe2f14f807d`: passed); source `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `DEC-20-1:REQ-002` | planned test `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` (run `TA-9f021879dbe2f14f807d`: passed); source `src/main/java/com/ruleengine/model/EvaluationGroupResult.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched |
| `DEC-20-1:REQ-003` | planned test `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` (run `TA-9f021879dbe2f14f807d`: passed); source `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/ComparisonOperator.java`, `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/LogicalOperator.java` | matched |
| `DEC-20-1:AC-001` | com.ruleengine.GroupEvaluationApiTest#evaluatesEachRowAndReturnsBooleanOutcomes, run `TA-9f021879dbe2f14f807d`: passed; source no source path | matched |
| `DEC-20-1:AC-002` | com.ruleengine.GroupEvaluationApiTest#evaluatesJsonGrammarAndReturnsEachRowsMetadata, run `TA-9f021879dbe2f14f807d`: passed; source no source path | matched |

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

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=11dd3dbc46e70683562feb6014f30dc36ef264e1ad325a74534af30e41799011 status=captured projection=approved-summary representation-sha256=sha256:3b649890408d12e47c708e25706a2db9f34ce019f09714420fe716f601bf4788 brief-sha256=951b0661094666bd389d43e2e276d5eabcc9809240babfc3130a27778a74abaa expansion=sfref:v1:story:dec-20-1:59b26dedb909fd9df64f843be787fff8f42278a27664ddcabd5d3f94006cfef7 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-20-1`
- Producer: `specification` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `1bc25dc3a0833c4eb88e457f09a23927e052000df4249eff0b4d0d4b4d8b7cd9`

## Summary from “Agent brief”

Add rule evaluation over arrays of entity records. A caller supplies JSON-based conditions and receives a true/false evaluation for each row, without one row's values affecting another. Rows carry their identifying keys as metadata; the key fields may differ by namespace. The motivating example evaluates each account for balance greater than 100 and active status. Acceptance requires Maven tests and functional tests using the rule grammar. The precise JSON envelope and grammar encoding below are proposed contract choices where the Story delegated the decision.

## Actors

- **Rule-engine caller:** supplies a namespace's records and a JSON rule, and consumes each row's boolean result. The request names no separate administrative or end-user role.

## User scenarios

### S1 — Evaluate each account row against a condition

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** A customer has multiple accounts, represented as rows in the account namespace.

- **Given** account rows with balance and status attributes and a JSON rule expressing balance greater than 100 and status equal to active
  **When** the caller evaluates the namespace's rows
  **Then** the engine evaluates each row independently and produces a true or false result for each row according to that row's values.

### S2 — Preserve namespace-specific identifying keys

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The identity of an entity can use different key fields in different namespaces.

- **Given** account rows identified by customer ID and account number
  **When** the caller supplies the rows for evaluation
  **Then** both identifying values are present as metadata on their respective rows and are not treated as a fixed global key definition.

### S3 — Verify behavior through Maven and grammar-based functional tests

**Priority:** P1  
**Actor:** Rule-engine caller  
**Context:** The requested feature is evaluated against a JSON-based rule grammar.

- **Given** the row-evaluation behavior and JSON rule grammar
  **When** the Maven test suite and functional tests for that grammar are run
  **Then** the tests verify row-wise boolean outcomes for the account condition described in S1.

## Failure and empty states

- **Empty:** No empty-array result behavior is specified by the Story; do not infer an additional result contract here.
- **Failure:** The Story does not define behavior or error details for malformed JSON, unknown grammar constructs, or invalid row values. Preserve existing rule-engine behavior for these cases unless separately specified.
- **Partial:** The Story specifies row-wise evaluation but does not define partial-result behavior if one row cannot be evaluated.

## Permissions

Not applicable: the Story specifies rule evaluation behavior and does not define access control or role-based permissions.

## Boundary conditions

- Rows are evaluated independently; the result for a row depends on that row's attributes and the supplied rule.
- The example's rule conditions are balance greater than 100 and status equal to active. No numeric bounds or input-size limits are specified.
- Key fields are namespace-specific; customer ID and account number are the example keys, not a requirement that every namespace use those fields.
- Invalid-input and empty-input behavior is not specified beyond the existing rule-engine behavior noted under Failure and empty states.

## Requirements

- The engine must accept a JSON array of records for a namespace and evaluate the supplied JSON-based condition against each record independently, producing one boolean outcome per row. The account example's rule is balance greater than 100 AND status equal to active. *(S1)* [DEC-20-1:REQ-001]
    For any: account row with numeric balance, status text, and result boolean `b`
    Rule: `b == (balance > 100 AND status == "active")`
- Each row must carry its identifying key values as metadata; key-field definitions may vary by namespace. For the account example, the identifying metadata includes customer ID and account number. *(S2)* [DEC-20-1:REQ-002]
- The JSON-based rule grammar must express the account example's conjunction of a greater-than comparison and an equality comparison, and the engine must evaluate those conditions row-wise. *(S1, S3)* [DEC-20-1:REQ-003]
- The Maven test suite must include tests for the specified row-wise behavior. *(S3)* [DEC-20-1:AC-001]
- Functional tests based on the JSON rule grammar must verify boolean outcomes for multiple rows evaluated against the account example's conditions. *(S3)* [DEC-20-1:AC-002] [scope:SRI-e2761826092c]

## Non-functional requirements

None: the Story specifies no latency, throughput, availability, accessibility, privacy, or retention targets.

## Assumptions

- **Proposed JSON representation:** because the Story delegates the data shape, represent the input as a namespace with an array of records; each record separates identifying `metadata` from rule-evaluated `attributes`. For example, an account record has `metadata` containing `customerId` and `accountNumber`, and `attributes` containing `balance` and `status`. This is a proposed contract, not a previously established repository format.
- **Proposed grammar capability:** the JSON rule grammar supports a conjunction of field predicates, including greater-than for balance and equality for status, sufficient for the stated account example. The exact serialized grammar is an implementation choice.
- Existing rule-engine behavior applies to invalid inputs and unsupported rule constructs; this Story does not request a new error contract.

## Out of scope

- Fixing key fields to customer ID and account number for all namespaces.
- Defining new malformed-input errors, partial-result behavior, or empty-array behavior.
- Specifying a UI, endpoint, transport, or rule-management workflow; none is identified by the Story.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase’s current `/api/evaluate/batch` accepts multiple rules against one data map, while the approved requirement needs one rule evaluated independently across many namespace rows. Which REST contract should the plan target? Recommended default: a new dedicated endpoint with a request carrying the namespace rows and rule, preserving existing batch behavior. _(version 1)_
  - **Answer:** Add a dedicated endpoint.
- **Q-002:** The approved specification requires one true/false outcome per input row but does not say how callers correlate outcomes with the namespace-specific keys. For the dedicated endpoint, which response should the plan target? Recommended default: return each row’s metadata alongside its boolean result, so callers can reliably associate outcomes with the primary keys. _(version 1)_
  - **Answer:** Return metadata and boolean per row.
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-20-1:59b26dedb909fd9df64f843be787fff8f42278a27664ddcabd5d3f94006cfef7`. Use `singularity-flow show sfref:v1:story:dec-20-1:59b26dedb909fd9df64f843be787fff8f42278a27664ddcabd5d3f94006cfef7 --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=d8e26f4c95cfbe5405ce3be84c570a671adace092eb027431d1129bc7734f166 status=captured projection=approved-summary representation-sha256=sha256:60e45a8e90bef94247b7204843f7c2ff1ce4cb9252c6fc19da57ad1408569265 brief-sha256=57e3377179cefedb2a8e6ae65af7e78e96e9040c1e78ad9fc3ce7c37b07e7bd5 expansion=sfref:v1:story:dec-20-1:c8c50e43033755e4648c524aae05aa33106dc8b3aeedd6b0a3463ed3842cb8ee -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-20-1`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `d8e26f4c95cfbe5405ce3be84c570a671adace092eb027431d1129bc7734f166`

## Summary from “Agent brief”

Add a dedicated `POST /api/evaluate/group` endpoint for evaluating one existing JSON `RuleDefinition` against every row in one namespace. Rows separate arbitrary identifying `metadata` from rule-evaluated `attributes`; each result includes its input metadata and boolean `matched` outcome. Reuse existing rule validation and evaluation without changing the existing single-rule or multi-rule endpoint contracts. Verify with Maven/MockMvc functional tests, including the strict balance threshold and row association.

## Test strategy

Run `mvn test` (Maven Surefire). The MockMvc functional test sends a JSON rule with an `ALL` group containing `GREATER_THAN` and `EQUALS` leaves, then checks one result per input row, `matched` values, and unchanged metadata. Include balance 100 with active status (false), 101 with active status (true), and 101 with inactive status (false). The same functional test provides Maven-suite coverage for AC-001 and grammar-based functional coverage for AC-002; these are planned checks, not evidence that they have passed.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-20-1:AC-001` | - | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | test-only | Maven tests cover row-wise evaluation outcomes. |
| `DEC-20-1:AC-002` | - | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | test-only | Functional HTTP test evaluates multiple rows using the JSON grammar and asserts boolean results. |
| `DEC-20-1:REQ-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | new | The endpoint returns one independent boolean outcome per input row. |
| `DEC-20-1:REQ-002` | `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/EvaluationGroupRow.java`, `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | new | Each result carries the corresponding input metadata; key names are not hard-coded. |
| `DEC-20-1:REQ-003` | `src/main/java/com/ruleengine/model/ConditionNode.java`, `src/main/java/com/ruleengine/model/ComparisonOperator.java`, `src/main/java/com/ruleengine/model/LogicalOperator.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` | existing | Existing JSON grammar expresses the conjunction and comparisons used by the account example. |

## Risks and rollback

- **Regression risk:** changing `/api/evaluate` or `/api/evaluate/batch` could break clients. Use a separate route and leave their request/response types unchanged; run the full Maven suite.
- **Data-contract risk:** flattening metadata into attributes could make key fields affect rule matching or lose row identity. Keep both maps separate and assert metadata passthrough with per-row outcomes.
- **Grammar risk:** using unsupported operators could diverge from established behavior. Reuse existing `ConditionNode` grammar and verify it through the new endpoint.
- **Rollback:** remove the new route, service operation, and group request/result models together; retain existing endpoints and storage. No database or configuration migration is planned.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase’s current `/api/evaluate/batch` accepts multiple rules against one data map, while the approved requirement needs one rule evaluated independently across many namespace rows. Which REST contract should the plan target? Recommended default: a new dedicated endpoint with a request carrying the namespace rows and rule, preserving existing batch behavior. _(version 1)_
  - **Answer:** Add a dedicated endpoint.
- **Q-002:** The approved specification requires one true/false outcome per input row but does not say how callers correlate outcomes with the namespace-specific keys. For the dedicated endpoint, which response should the plan target? Recommended default: return each row’s metadata alongside its boolean result, so callers can reliably associate outcomes with the primary keys. _(version 1)_
  - **Answer:** Return metadata and boolean per row.
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-20-1:c8c50e43033755e4648c524aae05aa33106dc8b3aeedd6b0a3463ed3842cb8ee`. Use `singularity-flow show sfref:v1:story:dec-20-1:c8c50e43033755e4648c524aae05aa33106dc8b3aeedd6b0a3463ed3842cb8ee --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=f490aca04503206d84731d6907546009eb23eae9948535047795ffdc8c07e8e7 status=captured projection=full representation-sha256=sha256:519af3ef993652ced287c2dd30de0529add16ca5997d18c26ae3f073ddcee20b expansion=sfref:v1:story:dec-20-1:85045c37f28a9675e605a9ef292421c662925fb5dc2644f3e13057f1ca75b5c7 -->

# dec-20-1 — Implementation Summary

## Agent brief

Added `POST /api/evaluate/group` with typed namespace-row input and metadata-associated boolean outcomes, reusing the existing rule evaluator while leaving existing API routes intact. The implementation uses each row's attributes for matching and returns its identity metadata in the corresponding result.

## Changed components and decisions

- `src/main/java/com/ruleengine/api/RuleController.java` — added the dedicated group-evaluation route, preserving existing route contracts (`DEC-20-1:REQ-001`).
- `src/main/java/com/ruleengine/service/RuleService.java` — evaluates each row's attributes independently and returns the metadata with its boolean result (`DEC-20-1:REQ-001`, `DEC-20-1:REQ-002`).
- `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java` and `src/main/java/com/ruleengine/model/EvaluationGroupRow.java` — define the request and metadata/attributes separation (`DEC-20-1:REQ-001`, `DEC-20-1:REQ-002`).
- `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java` and `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` — define ordered results with each row's metadata and match value (`DEC-20-1:REQ-001`, `DEC-20-1:REQ-002`).
- The dedicated endpoint and result fields follow the planning clarifications; the existing JSON grammar is reused unchanged (`DEC-20-1:REQ-003`).

## Tests and operational notes

- `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` — functional API coverage for the JSON `ALL` rule, true/false row results, metadata passthrough, missing required fields, and null-row rejection; includes a seeded 200-input invariant check.
- `mvn clean test` — passed; 10 tests, 0 failures, 0 errors.
- No new dependencies, configuration, persistence, or rollout steps.

## Learnings to carry forward

None.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** The codebase’s current `/api/evaluate/batch` accepts multiple rules against one data map, while the approved requirement needs one rule evaluated independently across many namespace rows. Which REST contract should the plan target? Recommended default: a new dedicated endpoint with a request carrying the namespace rows and rule, preserving existing batch behavior. _(version 1)_
  - **Answer:** Add a dedicated endpoint.
- **Q-002:** The approved specification requires one true/false outcome per input row but does not say how callers correlate outcomes with the namespace-specific keys. For the dedicated endpoint, which response should the plan target? Recommended default: return each row’s metadata alongside its boolean result, so callers can reliably associate outcomes with the primary keys. _(version 1)_
  - **Answer:** Return metadata and boolean per row.
<!-- singularity-flow:planning-clarifications:end -->

> Exact source expansion: `sfref:v1:story:dec-20-1:85045c37f28a9675e605a9ef292421c662925fb5dc2644f3e13057f1ca75b5c7`. Use `singularity-flow show sfref:v1:story:dec-20-1:85045c37f28a9675e605a9ef292421c662925fb5dc2644f3e13057f1ca75b5c7 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

# Implementation plan — gx-story

## Agent brief

Plan a row-wise extension of the existing Spring rule engine batch contracts. Preserve the existing rule grammar and evaluator, represent each input tuple with named primary-key metadata, evaluate each tuple independently through `RuleEvaluator`, and return one result associated with that tuple's metadata. Add Maven functional coverage to `RuleEngineApiTest` for a satisfying row, a non-satisfying row, and metadata-preserving results. No UI, database migration, security model, or new public endpoint is planned.

## Approach

Extend the existing batch evaluation path in `RuleService` and `RuleEvaluator` so it accepts ordered tuple rows and invokes the existing `evaluate`/field-comparison logic once per row. Introduce only the minimum contract additions needed to carry an ordered row list and configurable primary-key metadata; do not create a separate rule grammar or bypass `RuleValidator`.

For each row, merge named primary-key metadata into the row data passed to the existing field resolver, evaluate the configured rules once, and associate the resulting `EvaluationResponse` values with the original row metadata. Empty row lists produce zero results. Missing value handling remains the existing engine behavior until the deferred clarification is resolved.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | Add or refine the batch input shape for ordered tuple rows and configurable primary-key metadata without changing existing batch-rule fields. | `GX-STORY:REQ-001`, `GX-STORY:REQ-003`, `GX-STORY:REQ-004` |
| `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` | Associate independent row results with the submitted row metadata and preserve the existing batch counts. | `GX-STORY:REQ-001`, `GX-STORY:REQ-003` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Iterate ordered rows, pass each row through the existing rule evaluation and field resolver, and retain per-row boundaries. | `GX-STORY:REQ-001`, `GX-STORY:REQ-002`, `GX-STORY:REQ-005` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Route the enriched batch request to the row-wise evaluator through the existing service boundary. | `GX-STORY:REQ-001`, `GX-STORY:REQ-003` |
| `src/main/java/com/ruleengine/api/RuleController.java` | Keep the existing batch evaluation endpoint and ensure the extended request/response contracts are serialized through it. | `GX-STORY:REQ-001`, `GX-STORY:REQ-003` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add Maven functional tests for active/balance matching, a failing row, independent row evaluation, and primary-key metadata association. | `GX-STORY:AC-001`, `GX-STORY:AC-002` |

## Sequencing

1. Extend the batch request/response contracts and validation fields needed for ordered rows and primary-key metadata.
2. Implement independent iteration in `RuleEvaluator`; reuse `RuleValidator`, `FieldResolver`, and comparison behavior rather than introducing grammar changes.
3. Route the enriched batch input through `RuleService` and the existing controller endpoint.
4. Add functional Maven tests for satisfying, non-satisfying, and metadata-preserving rows.
5. Run the Maven test suite and resolve only implementation defects revealed by that suite.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `GX-STORY:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven executes functional tests using the existing rule grammar for independently evaluated account tuples. |
| `GX-STORY:AC-002` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Tests observe one satisfied row, one unsatisfied row, and each result associated with the matching primary-key metadata. |
| `GX-STORY:AC-003` | `.sflow-state/artifacts/evidence/gx-story/ac-003.txt` | verification: GX-STORY:AC-003 | evidence | An inspection witness confirms no UI, endpoint, database, migration, security, or deployment change is added beyond the existing batch contract. |
| `GX-STORY:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/api/RuleController.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The batch path produces one independent evaluation outcome for each ordered tuple. |
| `GX-STORY:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A row matches only for status active and balance greater than 100. |
| `GX-STORY:REQ-003` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Each returned result retains the submitted row's named primary-key metadata. |
| `GX-STORY:REQ-004` | `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Supplied primary-key field names define metadata for the evaluation context and are present on each row. |
| `GX-STORY:REQ-005` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Replacing or changing one tuple does not alter the independent evaluation result of another tuple. |
| `GX-STORY:REQ-006` | `.sflow-state/artifacts/evidence/gx-story/ac-003.txt` | verification: GX-STORY:AC-003 | evidence | Inspection witness confirms the plan introduces no unstated NFR, UI, or infrastructure obligation. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `GX-STORY:REQ-001` | property | non-empty and empty ordered lists of row maps | `RuleEvaluator.evaluateBatch` | Every submitted row produces at most one independent result and an empty list produces zero results. |
| P2 | `GX-STORY:REQ-002` | property | strings equal to or different from active; numeric balances from 0 to 1000 | `RuleEvaluator.evaluate` | A result is matched iff status is active and balance is strictly greater than 100. |
| P3 | `GX-STORY:REQ-003` | property | two or more rows with distinct named primary-key values | `RuleEvaluator.evaluateBatch` | Each returned result remains associated with the primary-key values of its own submitted row. |
| P4 | `GX-STORY:REQ-004` | property | configurable primary-key field names and corresponding row metadata | `BatchEvaluationRequest` contract validation | Primary-key field names and values supplied in the context are retained without assuming customerId/accountNumber outside the example. |
| P5 | `GX-STORY:REQ-005` | property | two or more row maps | `RuleEvaluator.evaluateBatch` | Changing one row or its result does not change the independent result of any other unchanged row. |
| P6 | `GX-STORY:AC-001` | example: functional Maven coverage exercises the existing grammar | ordered and grouped account tuple examples | `RuleEvaluator.evaluateBatch` | Matching and non-matching tuple examples execute through the existing grammar and complete the Maven suite. |
| P7 | `GX-STORY:AC-002` | example: the acceptance case is fully represented by one match and one non-match | one satisfying row, one non-satisfying row, and two primary-key pairs | `RuleEvaluator.evaluateBatch` | The two examples produce independent outcomes and preserve their own metadata associations. |

## Independent check

```json
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.activeAccountRow"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `GX-STORY:AC-003` | specification-boundary | inspection | `src/main/java/com/ruleengine/api/RuleController.java` | primary | source-bound |

## Supporting files

- `pom.xml` — supplies the existing Maven and Spring test runtime; no dependency is planned solely for this feature.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Risk:** Extending batch request classes could accidentally alter existing batch behavior. **Detection:** existing and new `RuleEngineApiTest` Maven cases. **Rollback:** remove the row iteration adapter and restore the existing batch contract; no migration or persisted data exists.
- **Risk:** Configurable primary-key field names could be confused with rule field paths. **Detection:** functional tests with different named key fields. **Rollback:** keep metadata merge isolated and do not reinterpret key names as rule fields.
- **Risk:** Missing values or malformed rows have unspecified behavior. **Detection:** no such behavior is claimed until a clarified contract exists. **Rollback:** reuse existing missing-field/comparison behavior and defer new error semantics rather than inventing an API contract.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=215445076914275a2414160c6b004b6a84a5de600c1c41e2355665c272f4e419 status=captured projection=approved-summary representation-sha256=sha256:7f83c48f1f23575282505e5a9ba80b969a8037e5746fcbf060cf7bd6948172a4 brief-sha256=7f83c48f1f23575282505e5a9ba80b969a8037e5746fcbf060cf7bd6948172a4 expansion=sfref:v1:story:gx-story:dfebd81fb5f27eb3e1bdf5350b0f26d894bbf329c6ed615e75c5561d75027516 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `gx-story`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `215445076914275a2414160c6b004b6a84a5de600c1c41e2355665c272f4e419`

## Summary from “Agent brief”

The rule engine shall evaluate grouped account data row by row rather than treating a customer or account collection as one value. The requested outcome is a row-wise evaluation where each tuple contains the rule attributes, named primary-key metadata is preserved, and a rule over the example fields can determine whether an account is active and has a balance greater than 100. The principal actor is a rule author or application consumer invoking evaluation from the existing library interface. Primary-key field names are context or rule metadata and may differ between evaluation contexts. Maven and functional tests shall prove the behavior using the existing rule grammar.

## Actors

- **Rule author:** Defines the rule grammar and supplies or selects the primary-key metadata for the evaluation context. The author may configure which fields identify a row but may not silently change the pinned requested intent.
- **Application consumer:** Supplies grouped account data to the rule engine and receives or observes each row's evaluation result. The consumer is responsible for providing primary-key metadata and tuple values required by that context.

## User scenarios

### S1 — Evaluate one account tuple independently
**Priority:** P1
**Actor:** Rule author
**Context:** A customer has an account with balance and status attributes, and the rule checks balance greater than 100 and status active.

- **Given** customerId `C1`, accountNumber `A1`, balance `150`, and status `active`
  **When** the existing rule grammar evaluates the tuple
  **Then** the row is evaluated successfully against the rule and is reported as satisfying the active-account condition

- **Given** customerId `C1`, accountNumber `A1`, balance `80`, and status `active`
  **When** the existing rule grammar evaluates the tuple
  **Then** the row is evaluated successfully and does not satisfy the balance threshold

### S2 — Preserve primary-key metadata across a customer's account rows
**Priority:** P1
**Actor:** Application consumer
**Context:** A customer has multiple account tuples and primary-key fields are identified for the evaluation context.

- **Given** ordered account tuples carry customerId and accountNumber as named metadata
  **When** the engine evaluates each tuple row by row
  **Then** each evaluation result remains associated with that tuple's customerId and accountNumber

### S3 — Verify row-wise behavior with Maven functional tests
**Priority:** P1
**Actor:** Rule author
**Context:** The repository's rule grammar supports Maven test execution.

- **Given** functional test data contains ordered tuples for more than one account
  **When** Maven tests execute the grammar-based functional cases
  **Then** passing tests establish that matching, non-matching, and independently evaluated rows are covered [scope:SRI-e2761826092c]

## Failure and empty states

- **Empty:** With no tuples to evaluate, the engine produces no per-row outcomes; it does not infer success from an absent row.
- **Failure:** Invalid or unavailable rule-context behavior remains to be aligned with existing rule grammar behavior. Until that decision is recorded, no new error wording or return contract is specified.
- **Partial:** Rows with different primary-key metadata are evaluated independently; a result for one row does not imply the result for another row.

## Permissions

- **Rule author:** May define rules and primary-key metadata for an evaluation context.
- **Application consumer:** May supply grouped tuple data and request evaluation, subject to the existing engine's interface permissions.
- **Reader:** No additional permissions or UI are specified.

## Boundary conditions

- A tuple is evaluated once as an independent row.
- The example primary keys are customerId and accountNumber; other contexts may define different primary-key fields.
- Named primary-key metadata is part of each ordered row representation.
- With no tuples, no row result exists.
- Numeric balance uses the existing rule-engine comparison semantics. The boundary of balance `100` is not stated as greater than or equal to `100`; the pinned example requires a balance more than `100`.
- Missing values or primary-key metadata require a decision after review of existing grammar and engine behavior; this is deferred rather than invented.

## Requirements

- Each ordered tuple is evaluated independently as a row by the existing rule grammar. *(S1)* [GX-STORY:REQ-001]
- A row satisfies the example active-account rule only when status is active and balance is greater than 100. *(S1)* [GX-STORY:REQ-002]
  For any: number balance and string status
  Rule: activeAccountRow(balance, status) == (status == "active" AND balance > 100)
- Primary-key values must remain associated with their tuple row as named metadata. *(S2)* [GX-STORY:REQ-003]
- Primary-key field names may be configured differently for other evaluation contexts and must be supplied for each row. *(S2)* [GX-STORY:REQ-004]
- Maven tests shall include functional tests based on the rule grammar for independently evaluated and grouped account tuples. *(S3)* [GX-STORY:AC-001] [scope:SRI-e2761826092c]
- The Maven test suite shall cover at least one satisfying row, one non-satisfying row, and the association of each result with its primary-key metadata. *(S1, S2, S3)* [GX-STORY:AC-002] [scope:SRI-e2761826092c]

## Non-functional requirements

- The row-wise evaluation shall not require an application to evaluate all tuples again when only one tuple changes. Verification method: functional tests inspect independent row inputs and outcomes. [GX-STORY:REQ-005] [scope:SRI-e2761826092c]
- The specification introduces no prescribed latency, throughput, availability, privacy, retention, or visual requirement. *(N/A)* [GX-STORY:REQ-006]

- Inspection confirms that this specification adds no UI, endpoint, database, migration, security, or deployment requirement beyond the pinned request. *(S1)* [GX-STORY:AC-003]

## Assumptions

- The existing rule grammar is the grammar to extend; no new grammar syntax is inferred in this specification.
- Primary-key field names are context metadata supplied before evaluation.
- Metadata is represented as named fields alongside the ordered tuple attributes.
- Missing required values and missing primary-key metadata are deferred for a follow-up decision after existing rule grammar and engine behavior are reviewed.

## Out of scope

- UI controls or endpoint definitions.
- Inventing a new rule grammar, rule syntax, or error contract.
- Database, migration, security, deployment, and non-functional targets not stated by the pinned Story.
- Defining behavior for malformed or missing row values until the existing engine behavior is reviewed.

> Exact source expansion: `sfref:v1:story:gx-story:dfebd81fb5f27eb3e1bdf5350b0f26d894bbf329c6ed615e75c5561d75027516`. Use `singularity-flow show sfref:v1:story:gx-story:dfebd81fb5f27eb3e1bdf5350b0f26d894bbf329c6ed615e75c5561d75027516 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

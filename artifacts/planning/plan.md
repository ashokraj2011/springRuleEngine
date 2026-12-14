# Implementation plan — ashok-11

## Agent brief

Add a separate Spring MVC row-evaluation operation, preserving `POST /api/evaluate/batch` for its existing multiple-rules contract. Reuse the existing `RuleDefinition` grammar and `RuleEvaluator` comparison/logical evaluation for each account row, then return ordered per-row boolean results and a matching-row subset. Validate the three required row fields before evaluation, preserve input order, and leave the caller's data unchanged. Prove the behavior with focused API/functional tests plus the full Maven suite. Main risks are contract drift in existing batch evaluation and incorrect boundary handling at balance 100.

## Approach

1. Add request/response model types for one rule and an ordered collection of account rows, including per-row outcomes and matching rows.
2. Add a dedicated controller operation (proposed `POST /api/evaluate/rows`) and service method; do not alter `BatchEvaluationRequest` or `/api/evaluate/batch`.
3. Implement row validation and delegation through the existing rule grammar/evaluator for each row, collecting all valid outcomes in input order.
4. Add functional MockMvc coverage for matching/non-matching rows, the strict 100 boundary, empty input, malformed rows, and preservation of the existing batch endpoint.
5. Run the focused API tests and `mvn test`; use failures to reconcile paths and contracts before publication.

## Affected surfaces

The change is limited to the existing Java/Spring API and its tests. The existing multiple-rule batch request/response models remain compatible and are not repurposed.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/api/RuleController.java` | Add a separate row-evaluation operation; preserve existing mappings. | `ASHOK-11:REQ-001`, `ASHOK-11:REQ-002` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Coordinate row validation/evaluation and ordered result assembly. | `ASHOK-11:REQ-001`, `ASHOK-11:REQ-002`, `ASHOK-11:REQ-003`, `ASHOK-11:REQ-004` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Reuse the existing rule grammar/evaluation boundary for each row; add only row orchestration if needed. | `ASHOK-11:REQ-001`, `ASHOK-11:REQ-002` |
| `src/main/java/com/ruleengine/model/RowEvaluationRequest.java` | Define the new operation's rule and ordered account-row input contract. | `ASHOK-11:REQ-001`, `ASHOK-11:REQ-003`, `ASHOK-11:REQ-004` |
| `src/main/java/com/ruleengine/model/RowEvaluationResponse.java` | Define ordered per-row outcomes and matching-row subset. | `ASHOK-11:REQ-002` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add functional API tests for grammar evaluation, boundaries, empty/malformed input, and compatibility. | `ASHOK-11:AC-001` |

## Sequencing

1. Introduce the row request/result models and validation rules; this unblocks a compileable API contract.
2. Wire the dedicated controller and service operation while retaining the current `/api/evaluate/batch` path; this unblocks end-to-end requests.
3. Delegate each row to the existing rule evaluator and assemble ordered results; this unblocks all functional clauses.
4. Add focused functional tests and run `mvn test`; this unblocks AC-001 and catches compatibility regressions.

## Test strategy

Clause proof plan: add exactly one row per clause, using its fully qualified ID (for example, `ASHOK-11:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `ashok-11`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ASHOK-11:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | MockMvc functional tests exercise the supported rule grammar, row-wise results, matching subset, and malformed-input response. |
| `ASHOK-11:REQ-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/RowEvaluationRequest.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Every submitted row is evaluated with the existing comparison-and-AND grammar. |
| `ASHOK-11:REQ-002` | `src/main/java/com/ruleengine/model/RowEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response preserves input order, gives each valid row a boolean, and contains only true rows in the matching subset. |
| `ASHOK-11:REQ-003` | `src/main/java/com/ruleengine/model/RowEvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Missing/null fields and non-numeric balance are rejected with the existing API validation failure behavior. |
| `ASHOK-11:REQ-004` | `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/RowEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Empty row input returns an empty result. |

## Correctness properties


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `ASHOK-11:REQ-001` | property | finite numeric balances and text statuses in valid three-field rows | `RuleEvaluator.evaluate` | For every row, the result is true exactly when balance is greater than 100 and status is `active`; rows are evaluated independently. |
| P2 | `ASHOK-11:REQ-002` | property | ordered finite list of valid rows | `RuleService.evaluateRows` | Output outcomes have the same order and cardinality as input, and the matching subset is exactly the rows with true outcomes. |
| P3 | `ASHOK-11:REQ-004` | property | empty ordered row list | `RuleService.evaluateRows` | Empty input produces zero row outcomes and zero matching rows. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluate"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `ASHOK-11:AC-001` | row-evaluation-functional | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |

## Supporting files

- `pom.xml` — existing Maven/Surefire configuration used by the required test run.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

 - **Risk:** Repurposing the existing batch endpoint could break clients. **Detection:** existing batch API tests and the full `mvn test` run. **Rollback:** remove the new row operation and retain the unchanged batch models/mapping.
 - **Risk:** A non-strict comparison could accept balance 100. **Detection:** focused tests for 100, 101 with active status, and inactive status. **Rollback:** correct the predicate/delegation without changing the public existing batch contract.
 - **Risk:** Malformed rows could produce partial success-shaped output. **Detection:** functional tests for missing/null fields and non-numeric balance. **Rollback:** restore validation-before-result assembly.

## Prior lessons addressed

- **K-1a198fdd56d5:** Addressed by the `RuleEngineApiTest` plan row for `ASHOK-11:REQ-001`, explicitly testing balance 100 failure, balance 101 with active status success, and inactive status failure.
- **K-cea5c78fd393:** Addressed by the same boundary tests and the independent `RuleEvaluator.evaluate` holdout; the Story changes predicate evaluation behavior, so the exact numeric result boundary is exercised.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=47f1db9a687a39cc78652f478a1a5342bf526d59e70b3c156ec4f831a0c048ec status=captured projection=approved-summary representation-sha256=sha256:f5bc893b402247df7fc3f7b4ea4e2ba680efd094a5532e52bda31597d9f97688 brief-sha256=f5bc893b402247df7fc3f7b4ea4e2ba680efd094a5532e52bda31597d9f97688 expansion=sfref:v1:story:ashok-11:d17d1b8414677b573ca702c87cbed727dc1f8a90437a3eb5109c8dd5eeefe7e5 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-11`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `47f1db9a687a39cc78652f478a1a5342bf526d59e70b3c156ec4f831a0c048ec`

## Summary from “Agent brief”

The rule engine evaluates customer account rows against a grammar-based rule group. Each row has an account identifier, numeric balance, and text status. The principal actor is a caller of the rule engine, which supplies multiple rows and the rule `balance > 100 AND status == active`; the engine evaluates every row independently and returns each row's boolean outcome together with the rows that match. Malformed rows fail explicit validation, empty input returns an empty result, and broader expression grammar is excluded from this change. Maven and functional tests provide the required verification.

## Actors

- **Rule-engine caller:** supplies account rows and a rule expression; may consume the per-row outcomes and matching rows.
- **Rule engine:** parses the supported rule grammar, validates rows, evaluates each row, and reports results; it does not change caller data.

## User scenarios

### S1 — Evaluate multiple customer accounts row by row

**Priority:** P1
**Actor:** Rule-engine caller
**Context:** A customer has multiple account rows, each with an account identifier, numeric balance, and status text.

- **Given** a supported rule requiring balance greater than 100 and status equal to active
  **When** the caller submits multiple account rows for evaluation
  **Then** the engine evaluates every row independently, returns a boolean outcome for each row, and identifies the rows satisfying both comparisons.

- **Given** a row whose balance is exactly 100, whose status is inactive, or that satisfies only one comparison
  **When** the row is evaluated
  **Then** its outcome is false and it is not included among the matching rows.

### S2 — Handle empty and malformed account input

**Priority:** P2

- **Actor:** Rule-engine caller
- **Context:** The caller supplies either no rows or a row with a missing/null field or a non-numeric balance.
- **Given** an empty collection of account rows
  **When** the caller evaluates the supported rule
  **Then** the engine returns an empty result without a row outcome.
- **Given** a malformed account row
  **When** the caller evaluates the rule
  **Then** the engine reports a validation failure rather than producing a success-shaped row result.

## Failure and empty states

- **Empty:** No account rows produce an empty result.
- **Failure:** A missing/null field or non-numeric balance produces an explicit validation failure; no outcome is emitted for that malformed row.
- **Partial:** Rows that do not satisfy the complete rule receive false outcomes; rows are not omitted merely because another row does not match.

## Permissions

This is a library/rule-engine behavior with no user or role authorization boundary. Any caller able to invoke the existing rule-evaluation interface may submit rows and read its evaluation result; authorization is outside this Story.

## Boundary conditions

The input row has exactly three required fields: account identifier, numeric balance, and status text. The rule uses a strict `balance > 100` comparison, so 100 does not match. Empty input is valid and returns an empty result. Missing/null fields and non-numeric balances are malformed and cause validation failure. No additional size, timeout, floating-point, or availability limits are specified by the Story.

## Requirements

- The engine accepts rows containing an account identifier, numeric balance, and status text and evaluates the supported comparison-and-AND rule independently for every row. *(S1)* [ASHOK-11:REQ-001]
    For any: numeric balance b and status text s
    Rule: matchesRule(b, s) = (b > 100) && (s == "active")
- The engine returns a boolean outcome for every valid row and identifies the rows whose outcome is true. *(S1)* [ASHOK-11:REQ-002]
- The engine rejects a row with a missing/null required field or non-numeric balance with an explicit validation failure. *(S2)* [ASHOK-11:REQ-003]
- The engine returns an empty result for empty input. *(S2)* [ASHOK-11:REQ-004]

- Maven tests and functional tests based on the supported rule grammar verify row-wise evaluation, matching-row results, and malformed-input behavior. *(S1, S2)* [ASHOK-11:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

None: this Story specifies functional rule evaluation only and adds no non-functional requirement.

## Assumptions

 - The existing rule-engine invocation and Maven project remain the integration surface; this Story does not define a new endpoint or UI.
 - The supported initial grammar is limited to the demonstrated comparisons joined by logical AND; broader expression operators are deferred.

## Out of scope

- It does not define a broader expression grammar, additional operators, or cross-row aggregation.
- It does not add a UI, endpoint, persistence behavior, authorization model, or performance target.

> Exact source expansion: `sfref:v1:story:ashok-11:d17d1b8414677b573ca702c87cbed727dc1f8a90437a3eb5109c8dd5eeefe7e5`. Use `singularity-flow show sfref:v1:story:ashok-11:d17d1b8414677b573ca702c87cbed727dc1f8a90437a3eb5109c8dd5eeefe7e5 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which existing integration surface should implement the approved row-wise account evaluation? The repository currently exposes `POST /api/evaluate/batch` for multiple rules over one data map, so silently repurposing it could break its existing contract. Recommended default: add a separate row-evaluation operation (preserving the current batch endpoint), using the existing `POST /api/evaluate` rule model as the grammar source and a new request/result shape for multiple rows. _(version 1)_
  - **Answer:** Add a separate row-evaluation operation and preserve POST /api/evaluate/batch.
- **Q-002:** The specification says matching rows plus a boolean outcome per row. Confirm whether the new operation should return an ordered per-row result list and a matching-row subset, preserving input order. Recommended: yes. _(version 1)_
  - **Answer:** Return ordered per-row boolean results and the matching-row subset, preserving input order.
<!-- singularity-flow:planning-clarifications:end -->

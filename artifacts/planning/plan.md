# Implementation plan — dec-18-2

## Agent brief

Extend `POST /api/evaluate` to accept either its existing single-object request or a row-array variant with caller-declared key fields. For row-array input, return a response envelope whose `results` entries each contain the original row, extracted key metadata, and that row's evaluation result; malformed rows receive per-row errors while valid rows continue. An empty row array returns an empty `results` array. Preserve existing request and response behavior for non-grouped calls. Implement the contract in the existing Spring controller/service/evaluator path and verify it through Maven API functional tests using the current JSON rule grammar. Principal risks are request validation compatibility and keeping grouped outcomes associated with their original rows.

## Approach

Keep `/api/evaluate` as the public entry point and discriminate between the existing `data` object and the clarified row-array input without changing the existing payload's behavior. Adapt request validation so the legacy `data` shape remains valid and the row-array shape requires its row list and caller-declared key field names. For each valid object row, invoke the existing rule evaluation behavior independently; do not evaluate the rule batch API's list of rules against a shared row set. Build a separate grouped response envelope, retaining the original row and declared key values alongside the existing evaluation response. Represent row-level malformed-input failures in that row's result and continue with other rows. Preserve existing HTTP validation for invalid rule definitions and invalid top-level requests.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/api/RuleController.java` | Route both accepted request variants through `POST /api/evaluate` and return the legacy or grouped response shape. | `DEC-18-2:REQ-001`, `DEC-18-2:REQ-002`, `DEC-18-2:REQ-003` |
| `src/main/java/com/ruleengine/model/EvaluationRequest.java` | Add row-array and declared-key input fields; retain the legacy `data` contract and validate the selected shape. | `DEC-18-2:REQ-001`, `DEC-18-2:REQ-002`, `DEC-18-2:REQ-003` |
| `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java` | Add the grouped response envelope with a `results` collection. | `DEC-18-2:REQ-001`, `DEC-18-2:REQ-002` |
| `src/main/java/com/ruleengine/model/RowEvaluationResult.java` | Represent original row, extracted keys, evaluation response or row-level error. | `DEC-18-2:REQ-001`, `DEC-18-2:REQ-002` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Dispatch grouped requests and coordinate per-row evaluation while retaining the existing ad-hoc path. | `DEC-18-2:REQ-001`, `DEC-18-2:REQ-002`, `DEC-18-2:REQ-003` |
| `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | Evaluate each valid row independently using the existing rule semantics. | `DEC-18-2:REQ-001`, `DEC-18-2:REQ-003` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add grammar-driven API functional cases for row evaluation, keys, empty input, per-row errors, and legacy compatibility. | `DEC-18-2:AC-001`, `DEC-18-2:REQ-001`, `DEC-18-2:REQ-002`, `DEC-18-2:REQ-003` |

## Sequencing

1. Define the grouped request and response types and update request validation so the legacy object-shaped request and new row-array shape are both accepted.
2. Add row-wise dispatch through the existing service and evaluator. Preserve input order and original rows, extract caller-declared key fields, return an empty results envelope for no rows, and isolate malformed rows as per-row errors.
3. Add grammar-driven API functional tests for independent row results, keys, empty rows, mixed valid/malformed rows, and legacy compatibility; run `mvn test`.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-18-2:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven tests include grammar-driven functional coverage for grouped account rows and key metadata. |
| `DEC-18-2:REQ-001` | `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java`, `src/main/java/com/ruleengine/model/RowEvaluationResult.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each row is evaluated against its own data and retained with its own result; empty input has no results and a malformed row does not prevent other rows from being evaluated. |
| `DEC-18-2:REQ-002` | `src/main/java/com/ruleengine/model/RowEvaluationResult.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The response includes each row's original data and caller-declared key values, including the customerId/accountNumber example, without hard-coded domain key names. |
| `DEC-18-2:REQ-003` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing object-shaped `/api/evaluate` requests retain their established status and evaluation response behavior. |

The functional rule uses `ALL` conditions for `balance > 100` and active status. Assert that balance 100 does not match, balance 101 with active status matches, and inactive status does not match; also verify distinct rows retain their own result and keys. Include a mixed input with a malformed row to verify per-row error behavior and a zero-row request to verify the empty envelope. Run `mvn test`.

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `DEC-18-2:REQ-001` | property | Any finite list of JSON row values and a valid rule definition | `RuleEvaluator.evaluateRows` | Every valid row's result is computed from that row alone and stays paired with the same original row; output order follows input order and each malformed row is isolated from other rows. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/RuleEvaluator.java","function":"RuleEvaluator.evaluateRows"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `DEC-18-2:AC-001` | grammar-functional | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | primary | module-observed |
## Supporting files

None: this plan adds no manifest, lockfile, CI, runtime configuration, or documentation changes.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

- **Compatibility risk:** request-shape validation could reject legacy requests or alter their response. Detect with the existing object-shaped API tests and grouped-path tests; if compatibility fails, revert grouped dispatch and request-model changes while retaining the legacy evaluation path.
- **Row association risk:** key metadata could be paired with the wrong evaluation. Assert exact row order, row payload, configured key values, and distinct balance/status outcomes in functional tests.
- **Partial-error risk:** malformed rows could abort the group or hide valid results. Include a mixed valid/malformed request and assert both the per-row error and successful outcomes for valid rows.

## Prior lessons addressed

- `K-1a198fdd56d5`: covered by `DEC-18-2:REQ-001` tests at the exact threshold and both predicate outcomes (100 fails, 101 with active status passes, inactive status fails).
- `K-001fd56e5fca`: Does not apply because this plan does not change `SqlLikePredicateParser.parseString`.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=6b0ae125c3f29f99e2004c843c27055e8ecd2f896457b875e219a7947e31471a status=captured projection=approved-summary representation-sha256=sha256:35c754538d43ef0cdda801bf39c147eca4fc003f2d374bcc55a34cd9cf94b841 brief-sha256=35c754538d43ef0cdda801bf39c147eca4fc003f2d374bcc55a34cd9cf94b841 expansion=sfref:v1:story:dec-18-2:0bee6776a6e355811169744e640b6d1970f6714ac81f3281ecd89300857b9ef9 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-18-2`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `6b0ae125c3f29f99e2004c843c27055e8ecd2f896457b875e219a7947e31471a`

## Summary from “Agent brief”

Add evaluation of a rule against each row in a collection of records, such as a customer's accounts, while preserving existing non-grouped evaluation. Each row's evaluation result must remain associated with that row. Callers can supply the key fields for a use case as metadata (customerId and accountNumber in the example); the engine must not assume those names are universal. The user of the existing rule-engine API configures evaluation, but the exact input representation in its rule grammar/API is unresolved and must be decided before implementation. This Story requires Maven tests and functional tests based on the rule grammar.

## Actors

- **Rule-engine API caller:** supplies rule-evaluation data and per-use-case key metadata, and consumes each row together with its result.

## User scenarios

### S1 — Evaluate account rows independently

**Priority:** P1
**Actor:** Rule-engine API caller
**Context:** A customer has multiple account rows with balance and status values.

- **Given** a rule that checks whether an account's balance is greater than 100 and its status is active, and multiple account rows
  **When** the caller requests evaluation
  **Then** the rule is evaluated independently against each row and each row is preserved with its own evaluation result. `DEC-18-2:REQ-001`

- **Given** a use case whose row identity uses customerId and accountNumber
  **When** the caller supplies its key fields as metadata
  **Then** each row's evaluation result remains associated with the corresponding key metadata, without assuming these key names for other use cases. `DEC-18-2:REQ-002`

### S2 — Retain existing evaluation behavior

**Priority:** P1
**Actor:** Existing rule-engine API caller
**Context:** The engine already supports evaluation of rules against a data object.

- **Given** an existing non-grouped evaluation request
  **When** the engine evaluates it after evaluation-group support is added
  **Then** its existing behavior remains available and unchanged. `DEC-18-2:REQ-003`

## Failure and empty states

- **Empty:** The Story does not define the result for an empty row collection; resolve this together with the input representation before implementation.
- **Failure:** The Story does not define row-level failure or invalid-row behavior; do not infer new error semantics from this specification.
- **Partial:** The Story does not specify whether one row's failure affects other rows; this remains open with the row input contract.

## Permissions

Not applicable: the Story concerns rule evaluation behavior and specifies no authorization changes.

## Boundary conditions

- Evaluate the rule independently for each supplied row; no row-count limit or ordering behavior is specified by the Story.
- Key fields are configurable per use case; the example names customerId and accountNumber but does not establish a universal key schema.
- The representation and grammar for rows and evaluation groups remain unresolved; see Open questions.

## Requirements

- For each row in an evaluation group, evaluate the rule against that row independently and preserve the row together with its evaluation result. *(S1)* [DEC-18-2:REQ-001]
- Allow the caller to identify row keys through configurable metadata, and retain those key values with the corresponding row result. Do not prescribe universal key names. *(S1)* [DEC-18-2:REQ-002]
- Add evaluation-group behavior without removing or changing existing non-grouped evaluation. *(S2)* [DEC-18-2:REQ-003]
- Provide Maven tests and functional tests based on the rule grammar. *(S1)* [DEC-18-2:AC-001] [scope:SRI-e2761826092c]

## Non-functional requirements

None: the pinned Story specifies no performance, capacity, availability, privacy, or accessibility target.

## Assumptions

- The existing rule grammar and evaluation API remain the foundation for this additive capability; the exact extension point is not determined here.
- A caller-provided key declaration identifies the key metadata to carry with each row result; the Story does not specify key validation or uniqueness enforcement.

## Out of scope

- Inferring a universal set of key fields for all domains.
- Changing existing non-grouped rule evaluation.
- Defining behavior for empty groups, invalid rows, or partial evaluation failures before the input contract is decided.

> Exact source expansion: `sfref:v1:story:dec-18-2:0bee6776a6e355811169744e640b6d1970f6714ac81f3281ecd89300857b9ef9`. Use `singularity-flow show sfref:v1:story:dec-18-2:0bee6776a6e355811169744e640b6d1970f6714ac81f3281ecd89300857b9ef9 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Which representation should this Story use? _(version 1)_
  - **Answer:** Row array plus declared key field names; each output row carries the original row, declared key values and its own evaluation result.
- **Q-002:** Since the chosen row-array contract is a different input shape, should planning use a new dedicated endpoint (recommended: `POST /api/evaluate/group`) to preserve existing request validation, or extend `/api/evaluate` with an alternate request shape? _(version 1)_
  - **Answer:** Extend `POST /api/evaluate` with an alternate row-array request shape.
- **Q-003:** The `/api/evaluate` row-array variant needs a response shape distinct from the existing single `EvaluationResponse`. Which output should this plan target? A response envelope is recommended because it clearly names per-row data, key metadata and that row's evaluation result. _(version 1)_
  - **Answer:** Envelope with results array; each entry has row, keys and evaluation.
- **Q-004:** How should the endpoint handle an empty rows array and a malformed row? Suggested defaults are an empty results array for no rows, and rejecting the whole request for a malformed row rather than returning a partial result. _(version 1)_
  - **Answer:** Return the normal response envelope with an empty results array for an empty row list; return an error result for a malformed row and continue evaluating other rows.
<!-- singularity-flow:planning-clarifications:end -->

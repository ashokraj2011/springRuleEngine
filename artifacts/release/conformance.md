<!-- singularity-flow:record-document sha256:ca8d53680b12b1c37a4ad378092b7be2c3ae9a9fb48c7b7aaf250ee88ce88120 -->
# Release conformance — ashok-2701

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

## Requirement trace

Verdict: whether the delivered code and its evidence answer the clause. Proof: whether every check it needs ran and held.

| Clause | Evidence | Verdict | Proof |
|---|---|---|---|
| `ASHOK-2701:REQ-001` | planned test `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` (run `TA-fd50ee93f9905414de25`: passed); source `src/main/java/com/ruleengine/engine/PreFilterProcessor.java`, `src/main/java/com/ruleengine/model/PreFilter.java` | matched | Not proven: All 2 linked tests passed on this version; its property holds; its tests caught the planted bugs in its code. Still open: The approved holdout did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured … |
| `ASHOK-2701:REQ-002` | planned tests `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` (run `TA-fd50ee93f9905414de25`: passed); source `src/main/java/com/ruleengine/engine/PreFilterProcessor.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched | Not proven: All 3 linked tests passed on this version; its property holds. Still open: The approved holdout did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a servic… |
| `ASHOK-2701:REQ-003` | planned test `src/test/java/com/ruleengine/RuleEngineApiTest.java`; source `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/SavedRuleEvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | matched | Not proven: Its linked test passed on this version; its tests caught the planted bugs in its code. Still open: The approved holdout did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved H… |
| `ASHOK-2701:REQ-004` | planned tests `src/test/java/com/ruleengine/RuleEngineApiTest.java`, `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` (run `TA-fd50ee93f9905414de25`: passed); source `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java`, `src/main/java/com/ruleengine/engine/PreFilterException.java`, `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | matched | Not proven: All 2 linked tests passed on this version. Still open: The approved holdout did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service. The stress test h… |
| `ASHOK-2701:REQ-005` | planned test `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` (run `TA-fd50ee93f9905414de25`: passed); source `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | matched | Not proven: Property P3 is not proven: The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).. |
| `ASHOK-2701:AC-001` | com.ruleengine.engine.PreFilterProcessorTest#acceptanceBehaviorPreservesCopyAndNoFilterSemantics, run `TA-fd50ee93f9905414de25`: passed; source no source path | matched | Not proven: All 2 linked tests passed on this version. Still open: The approved holdout did not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service. |

## Constitution conformance

No constitution article requires evidence in this Story.

## Exceptions

- Build & review: Bug stress test ran in part: it did not finish every planted bug.
- Build & review: Property checks ran in part: the property checks verified 2 of 3 planned properties; SFlow did not run the check that the test can fail for 1: P3 (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs it on the code approval, or run the checks again once what stopped it is fixed.
- Build & review: Independent check not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Build & review: Edge cases and assertions ran in part: SFlow can't tell whether a test covers 15 changed edge cases: no changed test calls validateConfiguration; compareValues by name.

## Deviations

None accepted at convergence.

## Self-approval disclosures

None: no step was approved by the identity that produced it.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=91d77a0a2c8f576a130c4e1bf7d05cf71e3380d093f6c42eb47f1849ce912707 status=captured projection=approved-summary representation-sha256=sha256:4b7be002004771a645765b696560a80ea1834846f1ad2e4cb73e242842fee683 brief-sha256=4b7be002004771a645765b696560a80ea1834846f1ad2e4cb73e242842fee683 expansion=sfref:v1:story:ashok-2701:d5dd267e8e1d7fea07523d9f39f888cd83f541da2f7234148f7c493e1155d23d -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-2701`
- Producer: `specification` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `91d77a0a2c8f576a130c4e1bf7d05cf71e3380d093f6c42eb47f1849ce912707`

## Summary from “Agent brief”

Callers configure an optional pre-filter on the existing rule-evaluation input. When present, it deterministically orders items by a selected attribute, preserving original input order for ties, selects the first or last N from that order, and supplies only those items to rule evaluation. Supported attribute types are those already supported by the evaluator. An omitted filter leaves evaluation unchanged. N = 0 selects no items; N greater than the available item count selects all available items. Invalid filter configuration is rejected before evaluation. Unit tests cover these behaviors.

## Actors

The caller of the existing rule-evaluation input supplies the optional filter configuration. No separate user role or authorization behavior is specified.

## User scenarios

### S1 — Evaluate rules using an ordered, limited set of items

**Priority:** P1
**Actor:** Caller of rule evaluation
**Context:** The caller has items and uses the existing rule-evaluation input.

- **Given** a valid pre-filter configuration with a selected attribute and first-or-last choice
  **When** the caller evaluates rules
  **Then** items are ordered deterministically by that attribute, ties retain original input order, and only the selected first or last N items are supplied to rule evaluation.

- **Given** an attribute value type supported by the existing evaluator
  **When** the caller orders items by that attribute
  **Then** the ordering uses the evaluator's existing support for that type.

### S2 — Preserve default behavior and handle row-count boundaries

**Priority:** P1
**Actor:** Caller of rule evaluation
**Context:** The caller may omit the optional pre-filter or configure N at a row-count boundary.

- **Given** no pre-filter configuration
  **When** the caller evaluates rules
  **Then** rule evaluation proceeds unchanged without pre-filtering.

- **Given** a valid pre-filter with N = 0, or N greater than the available item count
  **When** the caller evaluates rules
  **Then** respectively no items, or all available items, are supplied to rule evaluation.

### S3 — Reject invalid pre-filter configuration

**Priority:** P1
**Actor:** Caller of rule evaluation
**Context:** The caller supplies a pre-filter configuration that is invalid.

- **Given** an invalid pre-filter configuration, including an invalid N
  **When** the caller evaluates rules
  **Then** the configuration is rejected before rule evaluation.

## Failure and empty states

- **Empty:** N = 0 selects no items; if there are no available items, selecting a positive N supplies no items.
- **Failure:** Invalid pre-filter configuration is rejected before rule evaluation; the exact error representation is not specified.
- **Partial:** Not applicable: the filter either supplies selected items to rule evaluation or rejects invalid configuration before evaluation.

## Permissions

Not applicable: the pinned request specifies no roles, permissions, or authorization behavior.

## Boundary conditions

N is a non-negative integer. N = 0 selects no items. N greater than the available item count selects all available items. No upper limit for N is specified. Invalid N or other invalid filter configuration is rejected before rule evaluation; the exact error representation is unspecified.

## Requirements

- The optional pre-filter on the existing rule-evaluation input orders items by a selected attribute using attribute value types already supported by the evaluator; equal values retain original input order. *(S1)* [ASHOK-2701:REQ-001]
- Before rule evaluation, the filter selects the first or last N items from the ordered items and supplies only those selected items to evaluation. *(S1)* [ASHOK-2701:REQ-002]
- When the pre-filter is omitted, rule evaluation proceeds unchanged. *(S2)* [ASHOK-2701:REQ-003]
- Invalid pre-filter configuration, including invalid N, is rejected before rule evaluation. *(S3)* [ASHOK-2701:REQ-004]
- N = 0 selects no items, while N greater than the available item count selects all available items. *(S2)* [ASHOK-2701:REQ-005]
- Unit tests verify ordering and tie behavior, first/last selection before rule evaluation, omitted-filter behavior, N boundary behavior, and rejection of invalid configuration. *(S1, S2, S3)* [ASHOK-2701:AC-001] [scope:SRI-302075ced360]

## Non-functional requirements

None: the pinned request and recorded answers specify no non-functional target.

## Assumptions

The existing rule evaluator already defines which attribute value types can be ordered; this change uses those supported types without extending them.

## Out of scope

No new UI, endpoint, or separate rule-evaluation interface is specified. The request does not change rule semantics beyond selecting the items supplied for evaluation.

> Exact source expansion: `sfref:v1:story:ashok-2701:d5dd267e8e1d7fea07523d9f39f888cd83f541da2f7234148f7c493e1155d23d`. Use `singularity-flow show sfref:v1:story:ashok-2701:d5dd267e8e1d7fea07523d9f39f888cd83f541da2f7234148f7c493e1155d23d --section "<heading>"` only when exact wording is needed.

## Approved phase input: planning

<!-- source=.sflow-state/artifacts/planning/plan.md sha256=5c367bfad66ddc881ade59ea6d14ffc3ef6ee630a5997c88f06985952cc1bb06 status=captured projection=approved-summary representation-sha256=sha256:431dc4e2d0f8a6c2b2c52bcc81ce67080e3f5c6af0a3542a4faf97bc47263be6 brief-sha256=431dc4e2d0f8a6c2b2c52bcc81ce67080e3f5c6af0a3542a4faf97bc47263be6 expansion=sfref:v1:story:ashok-2701:6c7d9568e5082d23d6290694bc1374bc0929284907ae7d9653275c2bb20a5f4c -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-2701`
- Producer: `planning` generation 1
- Consumer: `release`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `5c367bfad66ddc881ade59ea6d14ffc3ef6ee630a5997c88f06985952cc1bb06`

## Summary from “Agent brief”

Extend existing rule-evaluation request DTOs with an optional pre-filter configuration. A shared processor will make a defensive copy of the selected top-level collection in the request data, order its row objects by a selected attribute using existing comparison support, stably retain equal-key input order, and select first or last N before evaluation. Wire this preprocessing through all existing ad-hoc, batch, and stored-rule service evaluation methods without changing endpoint or response shapes. Test the processor and API propagation, including omission, invalid configuration, and N boundaries.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ASHOK-2701:AC-001` | - | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Unit tests cover ordering, ties, first/last N, evaluation ordering, omitted configuration, N boundaries, and invalid configuration. |
| `ASHOK-2701:REQ-001` | `src/main/java/com/ruleengine/model/PreFilter.java`, `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` | new | Supported numeric, temporal, and string keys order deterministically; equal keys retain input order. |
| `ASHOK-2701:REQ-002` | `src/main/java/com/ruleengine/engine/PreFilterProcessor.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The selected first/last N items are in the data passed to rule evaluation, before evaluator invocation. |
| `ASHOK-2701:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/SavedRuleEvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Requests without filter configuration retain existing evaluation behavior. |
| `ASHOK-2701:REQ-004` | `src/main/java/com/ruleengine/engine/PreFilterProcessor.java`, `src/main/java/com/ruleengine/engine/PreFilterException.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Invalid N, collection path, row attribute, or incomparable key fails before evaluation and is reported as HTTP 400. |
| `ASHOK-2701:REQ-005` | `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` | new | N = 0 yields an empty collection; N above collection size yields all available items. |

## Risks and rollback

The request does not specify collection placement, ordering direction, or behavior for missing/incomparable row values. The assumptions above make the implementation concrete; they should remain visible during review because changing them affects which rows reach rule evaluation. Additive optional request fields preserve existing clients, and the no-filter API test guards existing behavior. Rollback removes the optional request properties and service preprocessing, restoring the current direct `data`-to-evaluator flow.

> Exact source expansion: `sfref:v1:story:ashok-2701:6c7d9568e5082d23d6290694bc1374bc0929284907ae7d9653275c2bb20a5f4c`. Use `singularity-flow show sfref:v1:story:ashok-2701:6c7d9568e5082d23d6290694bc1374bc0929284907ae7d9653275c2bb20a5f4c --section "<heading>"` only when exact wording is needed.

## Approved phase input: implementation

<!-- source=.sflow-state/artifacts/implementation/implementation-summary.md sha256=fdb25f77964205d75240f5a48900be8395dcd1b352c26bf1510e92bf16457615 status=captured projection=full representation-sha256=sha256:755e116c4e3d02b8b1b59c6faf7ab41ec1f7f66fc45043b32410149268606abe expansion=sfref:v1:story:ashok-2701:214119cf9daf658655c66e1abe58a451f3daa7209f5785760d0ed80088741edf -->

# ashok-2701 — Implementation Summary

## Agent brief

Added an optional pre-filter to existing rule-evaluation requests. A shared processor copies and filters a top-level row collection before the evaluator, using stable attribute ordering and rejecting invalid configuration with HTTP 400; omitted filters preserve existing behavior.

## Changed components and decisions

- `src/main/java/com/ruleengine/model/PreFilter.java` and `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` add the optional sort/slice input and defensive stable selection logic (`ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-004`, `ASHOK-2701:REQ-005`).
- `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, and `src/main/java/com/ruleengine/model/SavedRuleEvaluationRequest.java` expose optional pre-filter configuration without changing required legacy fields (`ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-003`).
- `src/main/java/com/ruleengine/service/RuleService.java` applies filtering before each ad-hoc, batch, and stored-rule evaluator path (`ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003`).
- `src/main/java/com/ruleengine/engine/PreFilterException.java` and `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` surface invalid filter settings as HTTP 400 (`ASHOK-2701:REQ-004`).
- `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` and `src/test/java/com/ruleengine/RuleEngineApiTest.java` cover deterministic sorting, stable ties, first/last selection, omitted filter, N boundaries, invalid fields, and API integration (`ASHOK-2701:AC-001`).
- Unspecified choices follow the approved plan: ascending order, case-sensitive string comparison, top-level list field, and reject missing or incomparable row attributes. A repository brief mentions per-record result behavior not present in the approved specification/plan; this implementation preserves existing response shapes as planned.

## Tests and operational notes

The governed Maven suite ran via `singularity-flow tests run --work-id ashok-2701 --for-agent --json`: 14 tests passed, 0 failed. No application start-up or external service is required. Requests without `preFilter` retain the legacy behavior.

## Learnings to carry forward

None.

> Exact source expansion: `sfref:v1:story:ashok-2701:214119cf9daf658655c66e1abe58a451f3daa7209f5785760d0ed80088741edf`. Use `singularity-flow show sfref:v1:story:ashok-2701:214119cf9daf658655c66e1abe58a451f3daa7209f5785760d0ed80088741edf --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

## Verdict summary

<!-- singularity-flow:verdict-summary:start -->
Engine-written from the clause table; keep it. The table is the only place a verdict is stated.

- No clause in the table is partial, missing, deviated or unplanned.
<!-- singularity-flow:verdict-summary:end -->

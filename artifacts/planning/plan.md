# Implementation plan — ashok-2701

## Agent brief

Extend existing rule-evaluation request DTOs with an optional pre-filter configuration. A shared processor will make a defensive copy of the selected top-level collection in the request data, order its row objects by a selected attribute using existing comparison support, stably retain equal-key input order, and select first or last N before evaluation. Wire this preprocessing through all existing ad-hoc, batch, and stored-rule service evaluation methods without changing endpoint or response shapes. Test the processor and API propagation, including omission, invalid configuration, and N boundaries.

## Approach

Add a `PreFilter` request model with the collection field, row attribute, N, and first/last selection. Add it as an optional property to `EvaluationRequest`, `BatchEvaluationRequest`, and `SavedRuleEvaluationRequest`. A single `PreFilterProcessor` invoked by `RuleService` will validate and preprocess the data before calling `RuleEvaluator`; absent configuration returns the original input unchanged. The processor will use `ValueComparator.compare` so supported ordering types remain aligned with current evaluator behavior, and will preserve input order for equal values. Invalid N, missing or non-collection fields, missing row attributes, and incomparable values will produce a pre-filter validation error mapped to HTTP 400 through the existing exception advice pattern. No dependency changes are planned.

## Affected surfaces

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/PreFilter.java` | New optional filter configuration type | `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002` |
| `src/main/java/com/ruleengine/model/EvaluationRequest.java` | Add optional filter to ad-hoc evaluation input | `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003` |
| `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` | Add optional filter to batch evaluation input | `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003` |
| `src/main/java/com/ruleengine/model/SavedRuleEvaluationRequest.java` | Add optional filter to stored-rule evaluation inputs | `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003` |
| `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | New copy, validation, stable ordering, and selection logic | `ASHOK-2701:REQ-001`, `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-004`, `ASHOK-2701:REQ-005` |
| `src/main/java/com/ruleengine/engine/PreFilterException.java` | New explicit invalid-filter failure | `ASHOK-2701:REQ-004` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Apply preprocessing before each existing evaluator call | `ASHOK-2701:REQ-002`, `ASHOK-2701:REQ-003`, `ASHOK-2701:REQ-004`, `ASHOK-2701:REQ-005` |
| `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | Map invalid-filter failure to HTTP 400 | `ASHOK-2701:REQ-004` |

## Sequencing

1. Add the filter request model and processor, reusing `ValueComparator` for comparable value types and returning a defensive copy with only the selected collection changed.
2. Add the optional filter property to all existing evaluation request models and wire preprocessing through all four `RuleService` evaluation paths.
3. Add explicit invalid-filter HTTP 400 handling, then add focused processor tests and API tests for the integration and legacy no-filter path.
4. Run the Maven test suite and verify the planned coverage for every approved clause.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ASHOK-2701:AC-001` | - | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Unit tests cover ordering, ties, first/last N, evaluation ordering, omitted configuration, N boundaries, and invalid configuration. |
| `ASHOK-2701:REQ-001` | `src/main/java/com/ruleengine/model/PreFilter.java`, `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` | new | Supported numeric, temporal, and string keys order deterministically; equal keys retain input order. |
| `ASHOK-2701:REQ-002` | `src/main/java/com/ruleengine/engine/PreFilterProcessor.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The selected first/last N items are in the data passed to rule evaluation, before evaluator invocation. |
| `ASHOK-2701:REQ-003` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java`, `src/main/java/com/ruleengine/model/SavedRuleEvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Requests without filter configuration retain existing evaluation behavior. |
| `ASHOK-2701:REQ-004` | `src/main/java/com/ruleengine/engine/PreFilterProcessor.java`, `src/main/java/com/ruleengine/engine/PreFilterException.java`, `src/main/java/com/ruleengine/api/GlobalExceptionHandler.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Invalid N, collection path, row attribute, or incomparable key fails before evaluation and is reported as HTTP 400. |
| `ASHOK-2701:REQ-005` | `src/main/java/com/ruleengine/engine/PreFilterProcessor.java` | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` | new | N = 0 yields an empty collection; N above collection size yields all available items. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `ASHOK-2701:REQ-001` | property | Rows with supported numeric, temporal, or string sort values, including equal keys | `PreFilterProcessor.apply` | Output keys are ordered ascending and equal-key rows retain their relative input order. |
| P2 | `ASHOK-2701:REQ-002` | property | Non-empty list of row maps, N >= 0, first or last selection | `PreFilterProcessor.apply` | Output is the selected prefix or suffix of the stable ordered input and contains no other rows. |
| P3 | `ASHOK-2701:REQ-005` | property | Any finite list of rows and N >= 0 | `PreFilterProcessor.apply` | N = 0 returns no rows; N above input size returns all rows in order. |

## Independent check

```sflow-holdout
{"target":"junit5","source":"src/main/java/com/ruleengine/engine/PreFilterProcessor.java","function":"PreFilterProcessor.apply"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `ASHOK-2701:AC-001` | prefilter-unit | test | `src/test/java/com/ruleengine/engine/PreFilterProcessorTest.java` | primary | exact-local-observed |

## Supporting files

None: no manifests, lockfiles, CI, runtime configuration, or documentation changes are planned.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- The existing `data` map contains the rows in a named top-level collection, and each row is a map with a sort attribute. The filter configuration names that collection and attribute. This keeps existing endpoints and response shapes and makes the requested row selection possible without replacing the current single-data-map contract.
- Attribute ordering is ascending before selecting first or last N. For strings, use the existing comparator's case-sensitive ordering. This supplies a deterministic order where the approved specification does not choose direction or string case behavior.
- The processor copies the input map and selected collection rather than mutating caller-owned data. An absent or incomparable sort attribute is invalid filter configuration and is rejected before rule evaluation.

## Prior lessons addressed

- K-9472f545b434: test that selected row identity and stable tie order are preserved before evaluation in `ASHOK-2701:REQ-001` and `ASHOK-2701:REQ-002`.
- K-cbbec83e8cd6: Does not apply because this plan does not modify `ConditionNode` or its legacy string-field binding.
- K-045c90614e8b: Does not apply because no strict numeric predicate is changed; N = 0 and N above row count are explicitly covered by `ASHOK-2701:REQ-005`.

## Risks and rollback

The request does not specify collection placement, ordering direction, or behavior for missing/incomparable row values. The assumptions above make the implementation concrete; they should remain visible during review because changing them affects which rows reach rule evaluation. Additive optional request fields preserve existing clients, and the no-filter API test guards existing behavior. Rollback removes the optional request properties and service preprocessing, restoring the current direct `data`-to-evaluator flow.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=91d77a0a2c8f576a130c4e1bf7d05cf71e3380d093f6c42eb47f1849ce912707 status=captured projection=approved-summary representation-sha256=sha256:69d8c29c214a1e42e0fe2f32514a3d6d479ee1cc59ef57d30f4dc280b32a1833 brief-sha256=69d8c29c214a1e42e0fe2f32514a3d6d479ee1cc59ef57d30f4dc280b32a1833 expansion=sfref:v1:story:ashok-2701:d5dd267e8e1d7fea07523d9f39f888cd83f541da2f7234148f7c493e1155d23d -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-2701`
- Producer: `specification` generation 1
- Consumer: `planning`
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

<!-- singularity-flow:inputs:end -->

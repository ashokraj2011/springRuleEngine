# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-2701`
- Producer: `planning` generation 1
- Consumer: `implementation`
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

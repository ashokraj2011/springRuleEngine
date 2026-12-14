# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `ashok-11`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `757519660e13fa29137d0096cfd8557ce30516b053906836963772998886f8b4`

## Summary from “Agent brief”

Add a separate Spring MVC row-evaluation operation, preserving `POST /api/evaluate/batch` for its existing multiple-rules contract. Reuse the existing `RuleDefinition` grammar and `RuleEvaluator` comparison/logical evaluation for each account row, then return ordered per-row boolean results and a matching-row subset. Validate the three required row fields before evaluation, preserve input order, and leave the caller's data unchanged. Prove the behavior with focused API/functional tests plus the full Maven suite. Main risks are contract drift in existing batch evaluation and incorrect boundary handling at balance 100.

## Test strategy

Clause proof plan: add exactly one row per clause, using its fully qualified ID (for example, `ASHOK-11:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `ashok-11`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ASHOK-11:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | MockMvc functional tests exercise the supported rule grammar, row-wise results, matching subset, and malformed-input response. |
| `ASHOK-11:REQ-001` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/model/RowEvaluationRequest.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Every submitted row is evaluated with the existing comparison-and-AND grammar. |
| `ASHOK-11:REQ-002` | `src/main/java/com/ruleengine/model/RowEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response preserves input order, gives each valid row a boolean, and contains only true rows in the matching subset. |
| `ASHOK-11:REQ-003` | `src/main/java/com/ruleengine/model/RowEvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Missing/null fields and non-numeric balance are rejected with the existing API validation failure behavior. |
| `ASHOK-11:REQ-004` | `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/model/RowEvaluationResponse.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Empty row input returns an empty result. |

## Risks and rollback

 - **Risk:** Repurposing the existing batch endpoint could break clients. **Detection:** existing batch API tests and the full `mvn test` run. **Rollback:** remove the new row operation and retain the unchanged batch models/mapping.
 - **Risk:** A non-strict comparison could accept balance 100. **Detection:** focused tests for 100, 101 with active status, and inactive status. **Rollback:** correct the predicate/delegation without changing the public existing batch contract.
 - **Risk:** Malformed rows could produce partial success-shaped output. **Detection:** functional tests for missing/null fields and non-numeric balance. **Rollback:** restore validation-before-result assembly.

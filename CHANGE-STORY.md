<!-- singularity-flow:change-story {"summary":"6 files and 20 functions changed, 4 tests; SFlow's run: 9 passed.","steps":["implementation@1"]} -->
# What this change does: TASK-1, "ok lets start a new story from this branch for that"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Implement and test v1, published 2026-12-29 16:30 UTC.

## 1. What we had to do

ok lets start a new story from this branch for that

Requirements:

- `TASK-1:REQ-001` For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order.
- `TASK-1:REQ-002` The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record.

Acceptance criteria:

- None are recorded as criteria in the approved documents.

## 2. How it works

Added an additive POST /api/evaluate/filtered API for selecting and evaluating records without changing the existing single-record endpoint. The request carries sorting and selection controls, and the response contains one evaluation result per selected record. Unorderable sort values return a validation error; N must be positive, and an N larger than the input selects all available records.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step named none.

## 4. What we changed

**Edited** `README.md`

Documents the new public endpoint. Not applicable: documentation-only change; endpoint behavior is covered by API tests.

- Functions not listed for Markdown files; see the file itself.

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `TASK-1:REQ-002`)

- **New** `RuleController.evaluateFiltered`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `TASK-1:REQ-001`, `TASK-1:REQ-002`)

- **Edited** `RuleEvaluator.evaluate`: not described yet.
- **New** `RuleEvaluator.evaluateRecords`: not described yet.
- **New** `RuleEvaluator.evaluateValidated`: not described yet.
- **New** `RuleEvaluator.selectRecords`: not described yet.

**New** `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java`

Adds a separate validated request model so the existing single-record request and response contract remain unchanged.

- **New** `FilteredEvaluationRequest.getRule`, `FilteredEvaluationRequest.setRule`, `FilteredEvaluationRequest.getRecords`, `FilteredEvaluationRequest.setRecords`, `FilteredEvaluationRequest.getSortOrder`, `FilteredEvaluationRequest.setSortOrder`, `FilteredEvaluationRequest.getSelectionEnd`, `FilteredEvaluationRequest.setSelectionEnd`, `FilteredEvaluationRequest.getN`, `FilteredEvaluationRequest.setN`, `FilteredEvaluationRequest.isIncludeTrace`, `FilteredEvaluationRequest.setIncludeTrace`

**Edited** `src/main/java/com/ruleengine/model/RuleDefinition.java` (serves `TASK-1:REQ-001`)

- **New** `RuleDefinition.getSortField`: not described yet.
- **New** `RuleDefinition.setSortField`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `TASK-1:REQ-002`)

- **New** `RuleService.evaluateFiltered`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `TASK-1:REQ-001`, `TASK-1:REQ-002`)

- New test "filteredEvaluationSortsAndEvaluatesRequestedRecords", covers `TASK-1:REQ-001`, `TASK-1:REQ-002`
- New test "filteredEvaluationPreservesInputOrderForTies", covers `TASK-1:REQ-001`
- New test "filteredEvaluationRejectsMissingOrUnorderableSortValues", covers `TASK-1:REQ-001`
- New test "filteredEvaluationRejectsNonPositiveN", covers `TASK-1:REQ-001`

SFlow ran them on the delivered code (Implement and test version 1): 9 passed.

### Property-based tests

Implement and test version 1: 0/2 planned properties verified. Not proven: unplanned-TASK-1:REQ-001 (the plan has no property row for this requirement); unplanned-TASK-1:REQ-002 (the plan has no property row for this requirement).

- Planned property `unplanned-TASK-1:REQ-001` (`TASK-1:REQ-001`): not proven: the plan has no property row for this requirement — For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order.
- Planned property `unplanned-TASK-1:REQ-002` (`TASK-1:REQ-002`): not proven: the plan has no property row for this requirement — The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record.

### Bugs caught during mutation testing

Implement and test version 1: 21/31 valid synthetic bugs caught, 10 uncaught.

- Caught `M-002` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:42` — Return null instead of 'rule' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-003` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:50` — Return null instead of 'records' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-004` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:58` — Return null instead of 'sortOrder' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-005` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:66` — Return null instead of 'selectionEnd' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-006` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:74` — Return the negated value instead of 'n' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-008` at `src/main/java/com/ruleengine/api/RuleController.java:30` — Return null instead of 'service.evaluateFiltered(request)' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-010` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:51` — Return null instead of 'evaluateValidated(rule, data, includeTrace)' (caught by `RuleEngineApiTest.matchesNestedRuleAndResolvesOutput`)
- Caught `M-011` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:64` — Negate Java guard 'if (!validation.valid())' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-012` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:134` — Flip boundary comparison '<' to '<=' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-013` at `src/main/java/com/ruleengine/model/RuleDefinition.java:63` — Return empty string instead of 'sortField' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-014` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:67` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-015` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:137` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-018` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:70` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-019` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:142` — Flip logical operator '&&' to '||' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-023` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:146` — Remove Java statement 'ordered.add(new OrderedRecord(record, resolved.value(), inde' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-024` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:73` — Negate Java guard 'if (n <= 0)' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-026` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:76` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-029` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:151` — Negate Java guard 'if (compared.isEmpty())' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-030` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:80` — Leave out the call to 'selectRecords': 'selected' is 'records' unchanged (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-031` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:155` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.filteredEvaluationPreservesInputOrderForTies`)
- Caught `M-032` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:156` — Remove Java statement 'result = Integer.compare(0, result);' (caught by `RuleEngineApiTest.filteredEvaluationSortsAndEvaluatesRequestedRecords`)
- Uncaught `M-001` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:39` — Flip boolean 'true' to 'false'
- Uncaught `M-007` at `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:82` — Return the opposite boolean instead of 'includeTrace'
- Uncaught `M-009` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:64` — Remove TASK-1:REQ-002 implementation ('if (!validation.valid()) {')
- Uncaught `M-016` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:67` — Flip logical operator '||' to '&&'
- Uncaught `M-017` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:137` — Flip logical operator '||' to '&&'
- Uncaught `M-020` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:70` — Flip logical operator '||' to '&&'
- Uncaught `M-021` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:142` — Flip boolean 'false' to 'true'
- Uncaught `M-022` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:73` — Flip boundary comparison '<=' to '<'
- Uncaught `M-025` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:150` — Flip boolean 'false' to 'true'
- Uncaught `M-028` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:76` — Flip logical operator '||' to '&&'

## 6. Outside the plan

- `README.md`: by Copilot: documents the new public endpoint. Not applicable: documentation-only change; endpoint behavior is covered by API tests., as a supporting change
- `src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java`: by Copilot: adds a separate validated request model so the existing single-record request and response contract remain unchanged.

## Flags to review

- Implement and test version 1: Property unplanned-TASK-1:REQ-001 for TASK-1:REQ-001 is uncovered: For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order..
- Implement and test version 1: Property unplanned-TASK-1:REQ-002 for TASK-1:REQ-002 is uncovered: The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record..
- Implement and test version 1: Bug stress-test survivor (M-001) at src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:39: Flip boolean 'true' to 'false'
- Implement and test version 1: Bug stress-test survivor (M-007) at src/main/java/com/ruleengine/model/FilteredEvaluationRequest.java:82: Return the opposite boolean instead of 'includeTrace'
- Implement and test version 1: Bug stress-test survivor (M-009) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:64: Remove TASK-1:REQ-002 implementation ('if (!validation.valid()) {')
- Implement and test version 1: Bug stress-test survivor (M-016) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:67: Flip logical operator '||' to '&&'
- Implement and test version 1: Bug stress-test survivor (M-017) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:137: Flip logical operator '||' to '&&'
- Implement and test version 1: Bug stress-test survivor (M-020) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:70: Flip logical operator '||' to '&&'
- Implement and test version 1: Bug stress-test survivor (M-021) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:142: Flip boolean 'false' to 'true'
- Implement and test version 1: Bug stress-test survivor (M-022) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:73: Flip boundary comparison '<=' to '<'
- Implement and test version 1: Bug stress-test survivor (M-025) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:150: Flip boolean 'false' to 'true'
- Implement and test version 1: Bug stress-test survivor (M-028) at src/main/java/com/ruleengine/engine/RuleEvaluator.java:76: Flip logical operator '||' to '&&'
- Implement and test version 1: Planned property unplanned-TASK-1:REQ-001 (TASK-1:REQ-001) is uncovered: For a request containing multiple records, a rule definition with a sort field, and request-supplied sort order, selection end (first or last), and N, the service shall select the specified first or last N records after ordering by that field. Equal sort-field values shall retain their input order.
- Implement and test version 1: Planned property unplanned-TASK-1:REQ-002 (TASK-1:REQ-002) is uncovered: The service shall evaluate the rule independently once for every selected record and return one evaluation result for each selected record.

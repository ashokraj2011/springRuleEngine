<!-- singularity-flow:change-story {"summary":"12 files and 15 functions changed, 3 tests; SFlow's run: 8 passed. Flagged: 2 failures approved hands-free.","steps":["implementation@1"]} -->
# What this change does: dec-17-2, "evaluation groups 9"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-17 13:34 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Bug stress test found a planted bug that survived after 1 repair; approved hands-free with this flagged: src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:22 (Flip boolean 'true' to 'false') and 2 more.
- Build & review version 1: Independent review skipped with 0 of 0 packets received. No review credit.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata

Requirements:

- `DEC-17-2:REQ-001` The rule engine shall provide an evaluation-group construct in the rule grammar. *(S1, S2, S3)*
- `DEC-17-2:REQ-002` The engine shall evaluate each row in an evaluation group independently against the row's balance and status values. *(S1, S2)*
- `DEC-17-2:REQ-003` The engine shall retain customer ID and account number as metadata for each evaluated row. *(S2)*
- `DEC-17-2:REQ-004` Maven functional tests shall exercise the rule grammar, including matching rows, no-match rows, and primary-key metadata. *(S3)* [scope:SRI-e2761826092c]

Acceptance criteria:

- `DEC-17-2:AC-001` An evaluation row shall succeed only when balance is greater than 100 and status is active. *(S1)*
- `DEC-17-2:AC-002` A row with balance equal to 100 or inactive status shall fail its corresponding predicate and remain a normal no-match outcome. *(S1)*
- `DEC-17-2:AC-003` For rows with the same customer ID and different account numbers, each row's account-number metadata shall remain distinct and each outcome shall be reported independently. *(S2)*
- `DEC-17-2:AC-004` The Maven test suite shall include functional tests for the evaluation-group rule grammar that distinguish matching, no-match, and metadata-preserving cases. *(S3)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `DEC-17-2:REQ-001`)

- **New** `RuleController.evaluateGroups`: not described yet.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `DEC-17-2:AC-001`, `DEC-17-2:AC-002`, `DEC-17-2:REQ-002`, `DEC-17-2:REQ-003`)

- **New** `RuleEvaluator.evaluateGroup`: not described yet.
- **Edited** `RuleEvaluator.evaluateLogicalNode`: not described yet. Also adds a small helper, `RuleEvaluator.evaluateGroupLogicalNode`, used only here.

**Edited** `src/main/java/com/ruleengine/engine/RuleValidator.java`

- **Edited** `RuleValidator.validateLogicalNode`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` (serves `DEC-17-2:REQ-003`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` (serves `DEC-17-2:AC-003`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/model/ConditionNode.java` (serves `DEC-17-2:REQ-001`)

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java` (serves `DEC-17-2:REQ-003`)

- **New** `EvaluationGroupRequest.EvaluationGroupRequest`: not described yet.
- **New** `EvaluationGroupRequest.getRule`: not described yet.
- **New** `EvaluationGroupRequest.setRule`: not described yet.
- **New** `EvaluationGroupRequest.getRows`: not described yet.
- **New** `EvaluationGroupRequest.setRows`: not described yet.
- **New** `EvaluationGroupRequest.getMetadataFields`: not described yet.
- **New** `EvaluationGroupRequest.setMetadataFields`: not described yet.
- **New** `EvaluationGroupRequest.isIncludeTrace`: not described yet.
- **New** `EvaluationGroupRequest.setIncludeTrace`: not described yet.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java` (serves `DEC-17-2:REQ-002`, `DEC-17-2:REQ-003`)

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupResult.java` (serves `DEC-17-2:AC-003`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/model/LogicalOperator.java`

- **Edited** `LogicalOperator.fromValue`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/RuleDefinition.java` (serves `DEC-17-2:REQ-001`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java`

- **New** `RuleService.evaluateGroup`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `DEC-17-2:AC-001`, `DEC-17-2:AC-002`, `DEC-17-2:AC-003`, `DEC-17-2:AC-004`)

- New test "evaluationGroupMatchesActiveBalanceAboveBoundaryPerRow", covers `DEC-17-2:AC-002`
- New test "evaluationGroupPreservesPrimaryKeyMetadataPerRow", covers `DEC-17-2:AC-003`
- New test "evaluationGroupRejectsInvalidRuleGrammar", covers `DEC-17-2:AC-004`

SFlow ran them on the delivered code (Build & review version 1): 8 passed.

### Property-based tests

Build & review version 1: 0/4 planned properties verified. Not proven: P1 (no test SFlow counts as a property test covers it ('src/test/java/com/ruleengine/RuleEngineApiTest.java' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function); P3 (no test SFlow counts as a property test covers it ('src/test/java/com/ruleengine/RuleEngineApiTest.java' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function); P4 (no test SFlow counts as a property test covers it ('evaluationGroupMatchesActiveBalanceAboveBoundaryPerRow' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function) and 1 more.

- Planned property `P1` (`DEC-17-2:AC-001`): not proven: no test SFlow counts as a property test covers it ('src/test/java/com/ruleengine/RuleEngineApiTest.java' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/RuleEngineApiTest.java:92`) — A row matches exactly when status is active and balance is greater than 100.
- Planned property `P3` (`DEC-17-2:AC-003`): not proven: no test SFlow counts as a property test covers it ('src/test/java/com/ruleengine/RuleEngineApiTest.java' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/RuleEngineApiTest.java:114`) — Each output preserves its own customer ID and account number and its own matched flag.
- Planned property `P4` (`DEC-17-2:REQ-002`): not proven: no test SFlow counts as a property test covers it ('evaluationGroupMatchesActiveBalanceAboveBoundaryPerRow' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/RuleEngineApiTest.java:93`) — The result count and each result position correspond independently to the input row sequence.
- Planned property `P5` (`DEC-17-2:REQ-003`): not proven: no test SFlow counts as a property test covers it ('evaluationGroupPreservesPrimaryKeyMetadataPerRow' checks fixed examples); SFlow counts seeded loops passing 20 or more inputs to the function (`src/test/java/com/ruleengine/RuleEngineApiTest.java:115`) — Primary-key metadata is neither removed nor shared across rows.

### Bugs caught during mutation testing

Build & review version 1: 5/8 valid synthetic bugs caught, 3 uncaught.

- Caught `M-002` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:28` — Return null instead of 'rule' (caught by `RuleEngineApiTest.evaluationGroupPreservesPrimaryKeyMetadataPerRow`)
- Caught `M-003` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:36` — Return null instead of 'rows' (caught by `RuleEngineApiTest.evaluationGroupPreservesPrimaryKeyMetadataPerRow`)
- Caught `M-006` at `src/main/java/com/ruleengine/api/RuleController.java:36` — Return null instead of 'service.evaluateGroup(request)' (caught by `RuleEngineApiTest.evaluationGroupRejectsInvalidRuleGrammar`)
- Caught `M-007` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:156` — Negate Java guard 'if (!validation.valid())' (caught by `RuleEngineApiTest.evaluationGroupPreservesPrimaryKeyMetadataPerRow`)
- Caught `M-008` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:241` — Flip boolean 'true' to 'false' (caught by `RuleEngineApiTest.evaluationGroupPreservesPrimaryKeyMetadataPerRow`)
- Uncaught `M-001` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:22` — Flip boolean 'true' to 'false'
- Uncaught `M-004` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:44` — Return null instead of 'metadataFields'
- Uncaught `M-005` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:52` — Return the opposite boolean instead of 'includeTrace'

## 6. Outside the plan

- `src/main/java/com/ruleengine/engine/RuleValidator.java`: by Copilot: no reason written
- `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java`: by Copilot: no reason written
- `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java`: by Copilot: no reason written
- `src/main/java/com/ruleengine/model/EvaluationGroupResult.java`: by Copilot: no reason written
- `src/main/java/com/ruleengine/model/LogicalOperator.java`: by Copilot: no reason written
- `src/main/java/com/ruleengine/service/RuleService.java`: by Copilot: no reason written

## Flags to review

- Build & review version 1: Property P1 for DEC-17-2:AC-001 is example-only: A row matches exactly when status is active and balance is greater than 100..
- Build & review version 1: Property P3 for DEC-17-2:AC-003 is example-only: Each output preserves its own customer ID and account number and its own matched flag..
- Build & review version 1: Property P4 for DEC-17-2:REQ-002 is example-only: The result count and each result position correspond independently to the input row sequence..
- Build & review version 1: Property P5 for DEC-17-2:REQ-003 is example-only: Primary-key metadata is neither removed nor shared across rows..
- Build & review version 1: Bug stress-test survivor (M-001) at src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:22: Flip boolean 'true' to 'false'
- Build & review version 1: Bug stress-test survivor (M-004) at src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:44: Return null instead of 'metadataFields'
- Build & review version 1: Bug stress-test survivor (M-005) at src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:52: Return the opposite boolean instead of 'includeTrace'
- Build & review version 1: Planned property P1 (DEC-17-2:AC-001) is example-only: A row matches exactly when status is active and balance is greater than 100.
- Build & review version 1: Planned property P3 (DEC-17-2:AC-003) is example-only: Each output preserves its own customer ID and account number and its own matched flag.
- Build & review version 1: Planned property P4 (DEC-17-2:REQ-002) is example-only: The result count and each result position correspond independently to the input row sequence.
- Build & review version 1: Planned property P5 (DEC-17-2:REQ-003) is example-only: Primary-key metadata is neither removed nor shared across rows.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.

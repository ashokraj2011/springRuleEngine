<!-- singularity-flow:change-story {"summary":"5 files and 10 functions changed, 7 tests; SFlow's run: 12 passed. Flagged: 1 failure approved hands-free.","steps":["implementation@1"]} -->
# What this change does: gx-story, "evaluation groups 8"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-16 05:13 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Independent review reported 1 finding(s). Inspect the review before continuing.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata

Requirements:

- `GX-STORY:REQ-001` Each ordered tuple is evaluated independently as a row by the existing rule grammar. *(S1)*
- `GX-STORY:REQ-002` A row satisfies the example active-account rule only when status is active and balance is greater than 100. *(S1)* For any: number balance and string status Rule: activeAccountRow(balance, status) == (status == "active" AND balance > 100)
- `GX-STORY:REQ-003` Primary-key values must remain associated with their tuple row as named metadata. *(S2)*
- `GX-STORY:REQ-004` Primary-key field names may be configured differently for other evaluation contexts and must be supplied for each row. *(S2)*
- `GX-STORY:REQ-005` The row-wise evaluation shall not require an application to evaluate all tuples again when only one tuple changes. Verification method: functional tests inspect independent row inputs and outcomes. [scope:SRI-e2761826092c]
- `GX-STORY:REQ-006` The specification introduces no prescribed latency, throughput, availability, privacy, retention, or visual requirement. *(N/A)*

Acceptance criteria:

- `GX-STORY:AC-001` Maven tests shall include functional tests based on the rule grammar for independently evaluated and grouped account tuples. *(S3)* [scope:SRI-e2761826092c]
- `GX-STORY:AC-002` The Maven test suite shall cover at least one satisfying row, one non-satisfying row, and the association of each result with its primary-key metadata. *(S1, S2, S3)* [scope:SRI-e2761826092c]
- `GX-STORY:AC-003` Inspection confirms that this specification adds no UI, endpoint, database, migration, security, or deployment requirement beyond the pinned request. *(S1)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `GX-STORY:REQ-001`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/engine/RuleEvaluator.java` (serves `GX-STORY:REQ-001`, `GX-STORY:REQ-002`, `GX-STORY:REQ-003`, `GX-STORY:REQ-005`)

- **New** `RuleEvaluator.evaluateGroupedBatch`: not described yet.
- **New** `RuleEvaluator.activeAccountRow`: not described yet.
- **New** `RuleEvaluator.toBigDecimal`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java` (serves `GX-STORY:REQ-001`, `GX-STORY:REQ-003`, `GX-STORY:REQ-004`)

- **New** `BatchEvaluationRequest.getRows`: not described yet.
- **New** `BatchEvaluationRequest.setRows`: not described yet.
- **New** `BatchEvaluationRequest.getPrimaryKeyFields`: not described yet.
- **New** `BatchEvaluationRequest.setPrimaryKeyFields`: not described yet.
- **New** `BatchEvaluationRequest.isInputShapeValid`: not described yet.

**Edited** `src/main/java/com/ruleengine/model/BatchEvaluationResponse.java` (serves `GX-STORY:REQ-001`, `GX-STORY:REQ-003`)

- **New** `BatchEvaluationResponse.BatchEvaluationResponse`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `GX-STORY:REQ-001`, `GX-STORY:REQ-005`)

- **Edited** `RuleService.evaluateBatch`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `GX-STORY:AC-001`, `GX-STORY:AC-002`)

- New test "evaluatesGroupedAccountRowsIndependently", covers `GX-STORY:AC-001`, `GX-STORY:AC-002`
- New test "activeAccountRowProperty"
- New test "groupedRowCountProperty"
- New test "groupedRowMetadataProperty"
- New test "preservesNullPrimaryKeyMetadata"
- New test "configurablePrimaryKeyProperty"
- New test "groupedRowIndependenceProperty"

SFlow ran them on the delivered code (Build & review version 1): 12 passed.

### Property-based tests

Build & review version 1: 0/5 planned properties verified. Not proven: P1 (its property test 'groupedRowCountProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing)); P2 (its property test 'activeAccountRowProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing)); P3 (its property test 'groupedRowMetadataProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing)) and 1 more. Not run, SFlow's limit and not your tests: P4 (none of the 1 bug SFlow planted reached the test's own check: 1 broke the build).

- Property test "activeAccountRowProperty" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:100`) · deterministic-loop · covers `GX-STORY:REQ-002`
- Property test "groupedRowCountProperty" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:115`) · deterministic-loop · covers `GX-STORY:REQ-001`
- Property test "groupedRowMetadataProperty" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:130`) · deterministic-loop · covers `GX-STORY:REQ-003`
- Property test "configurablePrimaryKeyProperty" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:155`) · deterministic-loop · covers `GX-STORY:REQ-004`
- Property test "groupedRowIndependenceProperty" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:171`) · deterministic-loop · covers `GX-STORY:REQ-005`
- Planned property `P1` (`GX-STORY:REQ-001`): not proven: its property test 'groupedRowCountProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:115`) — Every submitted row produces at most one independent result and an empty list produces zero results.
- Planned property `P2` (`GX-STORY:REQ-002`): not proven: its property test 'activeAccountRowProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:100`) — A result is matched iff status is active and balance is strictly greater than 100.
- Planned property `P3` (`GX-STORY:REQ-003`): not proven: its property test 'groupedRowMetadataProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:130`) — Each returned result remains associated with the primary-key values of its own submitted row.
- Planned property `P4` (`GX-STORY:REQ-004`): not run, SFlow's limit (none of the 1 bug SFlow planted reached the test's own check: 1 broke the build) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:155`) — Primary-key field names and values supplied in the context are retained without assuming customerId/accountNumber outside the example.
- Planned property `P5` (`GX-STORY:REQ-005`): not proven: its property test 'groupedRowIndependenceProperty' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing) via deterministic-loop (`src/test/java/com/ruleengine/RuleEngineApiTest.java:171`) — Changing one row or its result does not change the independent result of any other unchanged row.

### Bugs caught during mutation testing

Build & review version 1: 5/6 valid synthetic bugs caught, 1 uncaught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:196` — Remove GX-STORY:REQ-002 implementation ('if (!"active".equals(status)) {') (caught by `RuleEngineApiTest.groupedRowIndependenceProperty`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:159` — Invert equality '!=' to '==' (caught by `RuleEngineApiTest.evaluatesGroupedAccountRowsIndependently`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/RuleEvaluator.java:196` — Negate Java guard 'if (!"active".equals(status))' (caught by `RuleEngineApiTest.groupedRowIndependenceProperty`)
- Caught `M-005` at `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java:53` — Return null instead of 'rows' (caught by `RuleEngineApiTest.evaluatesGroupedAccountRowsIndependently`)
- Caught `M-006` at `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java:61` — Return null instead of 'primaryKeyFields' (caught by `RuleEngineApiTest.configurablePrimaryKeyProperty`)
- Uncaught `M-007` at `src/main/java/com/ruleengine/model/BatchEvaluationRequest.java:71` — Invert equality '!=' to '=='

## Flags to review

- Build & review version 1: Property P1 for GX-STORY:REQ-001 is hollow: Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing..
- Build & review version 1: Property P2 for GX-STORY:REQ-002 is hollow: Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing..
- Build & review version 1: Property P3 for GX-STORY:REQ-003 is hollow: Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing..
- Build & review version 1: Property P5 for GX-STORY:REQ-005 is hollow: Cannot fail — Property test passed against all 3 challenge(s) (planted bugs and/or pre-Story code) without failing..
- Build & review version 1: Bug stress-test survivor (M-007) at src/main/java/com/ruleengine/model/BatchEvaluationRequest.java:71: Invert equality '!=' to '=='
- Build & review version 1: Planned property P1 (GX-STORY:REQ-001) is hollow: Every submitted row produces at most one independent result and an empty list produces zero results.
- Build & review version 1: Planned property P2 (GX-STORY:REQ-002) is hollow: A result is matched iff status is active and balance is strictly greater than 100.
- Build & review version 1: Planned property P3 (GX-STORY:REQ-003) is hollow: Each returned result remains associated with the primary-key values of its own submitted row.
- Build & review version 1: Planned property P4 (GX-STORY:REQ-004) is not-run: Primary-key field names and values supplied in the context are retained without assuming customerId/accountNumber outside the example.
- Build & review version 1: Planned property P5 (GX-STORY:REQ-005) is hollow: Changing one row or its result does not change the independent result of any other unchanged row.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.

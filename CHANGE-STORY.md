<!-- singularity-flow:change-story {"summary":"6 files and 14 functions changed, 5 tests; SFlow's run: 10 passed.","steps":["implementation@1"]} -->
# What this change does: dec-20-1, "evaluation groups (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-20 10:44 UTC.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata data will come in json and as array for that namespace ,namespace menas entity

Requirements:

- `DEC-20-1:REQ-001` The engine must accept a JSON array of records for a namespace and evaluate the supplied JSON-based condition against each record independently, producing one boolean outcome per row. The account example's rule is balance greater than 100 AND status equal to active. *(S1)* For any: account row with numeric balance, status text, and result boolean `b` Rule: `b == (balance > 100 AND status == "activ
- `DEC-20-1:REQ-002` Each row must carry its identifying key values as metadata; key-field definitions may vary by namespace. For the account example, the identifying metadata includes customer ID and account number. *(S2)*
- `DEC-20-1:REQ-003` The JSON-based rule grammar must express the account example's conjunction of a greater-than comparison and an equality comparison, and the engine must evaluate those conditions row-wise. *(S1, S3)*

Acceptance criteria:

- `DEC-20-1:AC-001` The Maven test suite must include tests for the specified row-wise behavior. *(S3)*
- `DEC-20-1:AC-002` Functional tests based on the JSON rule grammar must verify boolean outcomes for multiple rows evaluated against the account example's conditions. *(S3)* [scope:SRI-e2761826092c]

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `DEC-20-1:REQ-001`)

- **New** `RuleController.evaluateGroup`: not described yet.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java`

- **New** `EvaluationGroupRequest.EvaluationGroupRequest`: not described yet.
- **New** `EvaluationGroupRequest.getRule`: not described yet.
- **New** `EvaluationGroupRequest.setRule`: not described yet.
- **New** `EvaluationGroupRequest.getNamespace`: not described yet.
- **New** `EvaluationGroupRequest.setNamespace`: not described yet.
- **New** `EvaluationGroupRequest.getRows`: not described yet.
- **New** `EvaluationGroupRequest.setRows`: not described yet.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupResponse.java`

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupResult.java`

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/model/EvaluationGroupRow.java` (serves `DEC-20-1:REQ-001`)

- **New** `EvaluationGroupRow.EvaluationGroupRow`: not described yet.
- **New** `EvaluationGroupRow.getMetadata`: not described yet.
- **New** `EvaluationGroupRow.setMetadata`: not described yet.
- **New** `EvaluationGroupRow.getAttributes`: not described yet.
- **New** `EvaluationGroupRow.setAttributes`: not described yet.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `DEC-20-1:REQ-001`, `DEC-20-1:REQ-002`)

- **New** `RuleService.evaluateGroup`: not described yet. Also adds a small helper, `RuleService.evaluateGroupRow`, used only here.

Removed: nothing.

## 5. How it was tested

**New** `src/test/java/com/ruleengine/GroupEvaluationApiTest.java` (covers `DEC-20-1:AC-001`, `DEC-20-1:AC-002`)

- New test "evaluatesEachRowAndReturnsBooleanOutcomes", covers `DEC-20-1:AC-001`
- New test "evaluatesJsonGrammarAndReturnsEachRowsMetadata", covers `DEC-20-1:AC-002`
- New test "preservesRowwiseInvariantAcrossSeededInputs"
- New test "rejectsGroupRequestMissingRequiredRule"
- New test "rejectsMissingNamespaceRowsOrRowFields"

SFlow ran them on the delivered code (Build & review version 1): 10 passed.

### Property-based tests

Build & review version 1: Ran in part: The property checks verified 0 of 1 planned property; SFlow did not run the check that the test can fail for 1: P1 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs it on the code approval, or run the checks again once what stopped it is fixed.

- Property test "preservesRowwiseInvariantAcrossSeededInputs" (`src/test/java/com/ruleengine/GroupEvaluationApiTest.java:113`) · deterministic-loop · covers `DEC-20-1:REQ-001`
- Planned property `P1` (`DEC-20-1:REQ-001`): not run, SFlow's limit (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).) via deterministic-loop (`src/test/java/com/ruleengine/GroupEvaluationApiTest.java:113`) — Results preserve input order and count; each boolean equals applying the rule to that row's attributes alone.

### Bugs caught during mutation testing

Build & review version 1: 7/7 valid synthetic bugs caught.

- Caught `M-002` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:26` — Return null instead of 'rule' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)
- Caught `M-003` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:34` — Return empty string instead of 'namespace' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)
- Caught `M-004` at `src/main/java/com/ruleengine/model/EvaluationGroupRequest.java:42` — Return null instead of 'rows' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)
- Caught `M-005` at `src/main/java/com/ruleengine/model/EvaluationGroupRow.java:21` — Return null instead of 'metadata' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)
- Caught `M-006` at `src/main/java/com/ruleengine/model/EvaluationGroupRow.java:29` — Return null instead of 'attributes' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)
- Caught `M-007` at `src/main/java/com/ruleengine/api/RuleController.java:30` — Return null instead of 'service.evaluateGroup(request)' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)
- Caught `M-008` at `src/main/java/com/ruleengine/service/RuleService.java:53` — Return null instead of 'new EvaluationGroupResponse(request.getNamesp...' (caught by `GroupEvaluationApiTest.evaluatesJsonGrammarAndReturnsEachRowsMetadata`)

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: the approved rule for DEC-20-1:REQ-001 uses ``b == (balance > 100 AND status == "active")``, which SFlow cannot compute. This is the approved rule's shape, not the code; the code step's own tests check it.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: the approved rule for DEC-20-1:REQ-001 uses ``b == (balance > 100 AND status == "active")``, which SFlow cannot compute. This is the approved rule's shape, not the code; the code step's own tests check it.
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.

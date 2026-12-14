<!-- singularity-flow:change-story {"summary":"6 files and 20 functions changed, 8 tests; SFlow's run: 13 passed. Flagged: 3 failures approved hands-free.","steps":["implementation@1"]} -->
# What this change does: ashok-101, "evaluation groups 6 (copy) (copy)"

> Written by SFlow from its records, with the code step's own plain-English notes where they passed its checks. SFlow writes it again when the code or its tests change.

Approval evidence: Build & review v1, published 2026-12-14 21:14 UTC.

## Flagged: approved hands-free with a failure

- Build & review version 1: Bug stress test found a planted bug that survived after 1 repair; approved hands-free with this flagged: src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:126 (Flip boundary comparison '>=' to '>') and 1 more.
- Build & review version 1: Review this change against the approved behavior. Use a data parser for supplied values.
- Build & review version 1: Independent review skipped with 0 of 1 packets received. No review credit.

## 1. What we had to do

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .

Requirements:

- `ASHOK-101:REQ-001` A rule's namespace identifies the relation group whose rows are evaluated. *(S1, S2)*
- `ASHOK-101:REQ-002` The engine evaluates the rule independently against each row in the named namespace and makes a row-level match/no-match result observable. *(S1)*
- `ASHOK-101:REQ-003` The proposed minimum SQL-like grammar supports a namespace-qualified predicate, numeric `>` comparisons, string `=` comparisons, and `AND`, sufficient to express the pinned account example; attribute names may vary by namespace. The Maven test suite includes functional tests of this grammar and row-wise namespace evaluation [scope:SRI-e2761826092c]. *(S1, S2)* For any: account row with numeric `ba

Acceptance criteria:

- `ASHOK-101:AC-001` For the example predicate, a row matches only when its balance is greater than 100 and its status equals `active`; the test cases include balance 100 and an inactive row. *(S1)*
- `ASHOK-101:AC-002` Maven tests include functional tests of the rule grammar and row-wise namespace evaluation, including the account example and namespace-specific attributes. *(S1, S2)*

## 2. How it works

Not described yet: the code step wrote no explanation SFlow could show.

## 3. Why we did it this way

- No reason is recorded: the approved plan and design list no decisions, and the code step gave none.

## 4. What we changed

**Edited** `src/main/java/com/ruleengine/api/RuleController.java` (serves `ASHOK-101:AC-001`, `ASHOK-101:AC-002`, `ASHOK-101:REQ-001`, `ASHOK-101:REQ-002`)

- **New** `RuleController.evaluateGroups`: not described yet.

**New** `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java` (serves `ASHOK-101:AC-001`, `ASHOK-101:AC-002`, `ASHOK-101:REQ-001`, `ASHOK-101:REQ-002`)

- **New** `GroupedRuleEvaluator.GroupedRuleEvaluator`: not described yet.
- **New** `GroupedRuleEvaluator.evaluate`: not described yet.

**New** `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java` (serves `ASHOK-101:REQ-003`)

- **New** `SqlLikePredicateParser.parse`: not described yet. Also adds a small helper, `Cursor.Cursor`, used only here.
- **New** `SqlLikePredicateParser.invalid`: not described yet.
- **New** `Cursor.parseComparison`: not described yet. Also adds a small helper, `Cursor.parseLiteral`, used only here.
- **New** `Cursor.parseIdentifier`: not described yet. Also adds a small helper, `Cursor.isIdentifierStartAtCurrentPosition`, used only here. Also adds a small helper, `Cursor.isIdentifierPart`, used only here.
- **New** `Cursor.parseString`: not described yet.
- **New** `Cursor.parseNumber`: not described yet.
- **New** `Cursor.consumeDigits`: not described yet.
- **New** `Cursor.consumeAnd`: not described yet.
- **New** `Cursor.consume`: not described yet.
- **New** `Cursor.consumeCurrent`: not described yet.
- **New** `Cursor.peek`: not described yet.
- **New** `Cursor.atEnd`: not described yet.
- **New** `Cursor.skipWhitespace`: not described yet.
- **New** `Cursor.position`: not described yet.
- **New** `Cursor.isIdentifierStart`: not described yet.
- **New** `Cursor.isDigit`: not described yet.

**New** `src/main/java/com/ruleengine/model/GroupedEvaluationRequest.java` (serves `ASHOK-101:REQ-001`)

- No function was added, changed or removed; other lines changed.

**New** `src/main/java/com/ruleengine/model/GroupedEvaluationResponse.java` (serves `ASHOK-101:REQ-002`)

- No function was added, changed or removed; other lines changed.

**Edited** `src/main/java/com/ruleengine/service/RuleService.java` (serves `ASHOK-101:REQ-001`, `ASHOK-101:REQ-002`)

- **New** `RuleService.evaluateGrouped`: not described yet.

Removed: nothing.

## 5. How it was tested

**Edited** `src/test/java/com/ruleengine/RuleEngineApiTest.java` (covers `ASHOK-101:AC-001`, `ASHOK-101:AC-002`)

- New test "evaluatesEachAccountRowAndReportsTheStrictBoundary", covers `ASHOK-101:AC-001`
- New test "evaluatesNamespaceSpecificAttributes", covers `ASHOK-101:AC-002`
- New test "selectsRowsUsingThePredicateNamespaceAndAllowsAnEmptyGroup"
- New test "evaluatesGeneratedRowListsIndependentlyAndPreservesTheirOrder"

**New** `src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java` (covers `ASHOK-101:AC-002`)

- New test "parsesTheSupportedAccountGrammar", covers `ASHOK-101:AC-002`
- New test "parsesGeneratedPredicatesIntoEquivalentConditionTrees"
- New test "rejectsUnsupportedAndCrossNamespaceExpressions", covers `ASHOK-101:AC-002`
- New test "permitsTrailingWhitespaceAndDoubledQuotesInStringLiterals"

SFlow ran them on the delivered code (Build & review version 1): 13 passed.

### Property-based tests

Build & review version 1: Property-based verification verified 2/2 planned properties via deterministic-loop. No approved plan row or property test covers evaluateGroups (src/main/java/com/ruleengine/api/RuleController.java:32), evaluateGrouped (src/main/java/com/ruleengine/service/RuleService.java:51). Add a property test for each (for evaluateGroups, for example: for any valid input the result meets the rule the specification states; the same input always gives the same result) or write why not as `@property-none: <reason>` in a comment above it.

- Property test "evaluatesGeneratedRowListsIndependentlyAndPreservesTheirOrder" (`src/test/java/com/ruleengine/RuleEngineApiTest.java:90`) · deterministic-loop · 200 cases · covers `ASHOK-101:REQ-002`
- Property test "parsesGeneratedPredicatesIntoEquivalentConditionTrees" (`src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java:38`) · deterministic-loop · 200 cases · covers `ASHOK-101:REQ-003`
- Planned property `P1` (`ASHOK-101:REQ-002`): verified via deterministic-loop (200 cases) (`src/test/java/com/ruleengine/RuleEngineApiTest.java:90`) — The result contains one match boolean per input row in input order; each boolean depends only on its corresponding row.
- Planned property `P2` (`ASHOK-101:REQ-003`): verified via deterministic-loop (200 cases) (`src/test/java/com/ruleengine/engine/SqlLikePredicateParserTest.java:38`) — Parsing retains the namespace and produces the equivalent `ConditionNode` tree for each supported comparison and conjunction.

### Bugs caught during mutation testing

Build & review version 1: 5/7 valid synthetic bugs caught, 2 uncaught.

- Caught `M-001` at `src/main/java/com/ruleengine/engine/GroupedRuleEvaluator.java:34` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.selectsRowsUsingThePredicateNamespaceAndAllowsAnEmptyGroup`)
- Caught `M-002` at `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:16` — Invert equality '==' to '!=' (caught by `RuleEngineApiTest.selectsRowsUsingThePredicateNamespaceAndAllowsAnEmptyGroup`)
- Caught `M-003` at `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:52` — Return null instead of 'new RuleValidationException(List.of(message +...' (caught by `SqlLikePredicateParserTest.rejectsUnsupportedAndCrossNamespaceExpressions`)
- Caught `M-004` at `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:77` — Negate Java guard 'if (!consume('.'))' (caught by `RuleEngineApiTest.selectsRowsUsingThePredicateNamespaceAndAllowsAnEmptyGroup`)
- Caught `M-005` at `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:115` — Negate Java guard 'if (!isIdentifierStartAtCurrentPosition())' (caught by `RuleEngineApiTest.selectsRowsUsingThePredicateNamespaceAndAllowsAnEmptyGroup`)
- Uncaught `M-006` at `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:126` — Flip boundary comparison '>=' to '>'
- Uncaught `M-007` at `src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:138` — Flip boundary comparison '<' to '<='

### Independent check from the approved Specification

Build & review version 1: The independent check from the approved Specification did not run: the approved rule for ASHOK-101:REQ-003 is not one expression SFlow can read: `match(row) = (row.balance > 100 AND row.status = 'active')`. This is the approved rule's shape, not the code; the code step's own tests check it.

## Flags to review

- Build & review version 1: The independent check from the approved Specification did not run: the approved rule for ASHOK-101:REQ-003 is not one expression SFlow can read: `match(row) = (row.balance > 100 AND row.status = 'active')`. This is the approved rule's shape, not the code; the code step's own tests check it.
- Build & review version 1: Bug stress-test survivor (M-006) at src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:126: Flip boundary comparison '>=' to '>'
- Build & review version 1: Bug stress-test survivor (M-007) at src/main/java/com/ruleengine/engine/SqlLikePredicateParser.java:138: Flip boundary comparison '<' to '<='
- Specification version 1: No independent source-grounded review report exists.
- Planning version 1: No independent source-grounded review report exists.
- Build & review version 1: No independent source-grounded review report exists.

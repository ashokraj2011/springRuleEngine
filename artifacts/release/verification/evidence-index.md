<!-- singularity-flow:record-document sha256:2f4e042fd364a40ae4c06f5fa99a5ac265b14f7357d46edade497af7288ae291 -->
# Release verification evidence index — eval-ccre

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-cd406ec1a94c6ab98b8f (implementation) | `context/code-delivery/tests/attempts/implementation/TA-cd406ec1a94c6ab98b8f.json` | `6fc6ced8c25272f64398adbeb6d7abc4fa58d61e646ec11a40c884c2a0814103` |

## Observed results

- `.-maven-tests` (implementation): passed, 9 passed, 0 failed, 0 skipped.

## Gaps

- Bug stress test ran in part: it did not finish every planted bug.
- Property checks ran in part: the property checks verified 0 of 3 planned properties; SFlow did not run the check that the test can fail for 3: P1 (The test ran but its completed checks were not measured.); P2 (The test ran but its completed checks were not measured.); P3 (The test ran but its completed checks were not measured.). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs them on the code approval, or run the checks again once what stopped them is fixed; no property test or reason for getRule (src/main/java/com/ruleengine/model/RowEvaluationRequest.java:24), setRule (src/main/java/com/ruleengine/model/RowEvaluationRequest.java:28), setRows (src/main/java/com/ruleengine/model/RowEvaluationRequest.java:36) and 2 more.
- Independent check not run: the approved inputs state no executable rule with a public function to check it on.
- Independent check not run: Specification still gave it no input it can run after 1 repair (The rule for EVAL-CCRE:REQ-001 is not one expression SFlow can read: `rowMatches == (b > 100 AND s == "active")`, so the independent check cannot run it in Java; nor EVAL-CCRE:REQ-002).

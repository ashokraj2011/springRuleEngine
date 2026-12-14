<!-- singularity-flow:record-document sha256:c10ca4ea77faa6f8013e07df2ec616cbe00ef0d4fd903f6736e714e6021eff2b -->
# Release verification evidence index — evaluation-groups-5

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-5d6306a9aae9f2a2226f (implementation) | `context/code-delivery/tests/attempts/implementation/TA-5d6306a9aae9f2a2226f.json` | `f5665f86d7d1cfd6d3f7ddae19c21a770e0bb81bc9c15be041d85321fb8816ec` |

## Observed results

- `.-maven-tests` (implementation): passed, 11 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: the approved rule for EVALUATION-GROUPS-5:REQ-001 uses `status`, which is not one of its inputs. This is the approved rule's shape, not the code; the code step's own tests check it.

## Gaps

- Property checks failed for EVALUATION-GROUPS-5:REQ-001; went on: 1/2 planned properties verified. Not proven: P1 (its property test 'seededRowsMatchTheAccountPredicate' ran and failed SFlow's check: it passes whatever the code does (Cannot fail — Property test passed against all 2 challenge(s) (planted bugs and/or pre-Story code) without failing)).
- Independent check not run: the approved rule for EVALUATION-GROUPS-5:REQ-001 uses `status`, which is not one of its inputs. This is the approved rule's shape, not the code; the code step's own tests check it.
- Edge cases and assertions ran in part: 1 changed edge case has no matching test (error-path in evaluateGroup at src/main/java/com/ruleengine/service/RuleService.java:52).
- Property checks ran in part: Build & review still gave it no input it can run after 1 repair (1 planned correctness property has no passing non-hollow property test yet: P1 (EVALUATION-GROUPS-5:REQ-001: hollow — Cannot fail — Property test passed against all 2 challenge(s) (planted bugs and/or pre-Story code) without failing).
- Independent code review not run: Independent review skipped with 0 of 0 packets received. No review credit.
- Independent check not run: Specification still gave it no input it can run after 1 repair (The rule for EVALUATION-GROUPS-5:REQ-001 uses `status`, which is not one of its inputs, so the independent check cannot run it in Java).

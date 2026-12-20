<!-- singularity-flow:record-document sha256:b9e1f40587cd4d9006f40e5e7ee19be2b9497d5f6657724d95c6ce0db6413dc5 -->
# Release verification evidence index — dec-20-1

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path | SHA-256 |
|---|---|---|
| Test run TA-9f021879dbe2f14f807d (implementation) | `context/code-delivery/tests/attempts/implementation/TA-9f021879dbe2f14f807d.json` | `c61f2a7b96256852fe231296c8fd0402abca5bd5ffda09cc58d69a81645a3840` |

## Observed results

- `.-maven-tests` (implementation): passed, 10 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: the approved rule for DEC-20-1:REQ-001 uses ``b == (balance > 100 AND status == "active")``, which SFlow cannot compute. This is the approved rule's shape, not the code; the code step's own tests check it.

## Gaps

- Property checks ran in part: the property checks verified 0 of 1 planned property; SFlow did not run the check that the test can fail for 1: P1 (The test ran, but SFlow could not count the inputs it checked (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs it on the code approval, or run the checks again once what stopped it is fixed.
- Independent check not run: the approved rule for DEC-20-1:REQ-001 uses ``b == (balance > 100 AND status == "active")``, which SFlow cannot compute. This is the approved rule's shape, not the code; the code step's own tests check it.
- Independent check not run: Specification still gave it no input it can run after 1 repair (The rule for DEC-20-1:REQ-001 uses ``b == (balance > 100 AND status == "active")``, which SFlow cannot compute, so the independent check cannot run it in Java).

<!-- singularity-flow:record-document sha256:731aa23d3758b3cd35a86581d56699c118fbe29eeffb83b55d3e9de236c5d6b4 -->
# Release verification evidence index — ashok-2701

> Written by SFlow from its records. Leave it as it is: SFlow writes it again from those records when this step is published.

No approved verification step precedes this release; the evidence below is the code step's.

| Evidence | Path |
|---|---|
| Test run of maven-tests (implementation) | `context/code-delivery/tests/attempts/implementation/TA-fd50ee93f9905414de25.json` |

The Story's record keeps the checksum of each file.

## Observed results

- `maven-tests` (implementation): passed, 14 passed, 0 failed, 0 skipped.
- Independent check from the approved Specification: not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.

## Gaps

- Bug stress test ran in part: it did not finish every planted bug.
- Property checks ran in part: the property checks verified 2 of 3 planned properties; SFlow did not run the check that the test can fail for 1: P3 (The test ran and can fail, but SFlow could not count the inputs it checked: 200 declared, not measured (SFlow's limit, not the test).). That is SFlow's limit, not the tests, but it is not passed. Way on: the approver weighs it on the code approval, or run the checks again once what stopped it is fixed.
- Independent check not run: Private examples need a declared Java interface. Use inputStyle "scalar" for one scalar input and result, a typed JUnit fixture for structured calls, or an approved HTTP fixture for a service.
- Edge cases and assertions ran in part: SFlow can't tell whether a test covers 15 changed edge cases: no changed test calls validateConfiguration; compareValues by name.

# Implementation plan — avereage

<!-- sflow:guidance Derived from the approved specification. Cite the clause each decision serves, so convergence can join intent to implementation at requirement altitude rather than by path `[SPK:REQ-071]`. -->

## Agent brief

<!-- sflow:guidance Summarize the selected approach, affected surfaces, sequencing, proof strategy, and principal risks for downstream agents. Keep exact commands and source paths when they are operationally important. The complete approved plan remains available through its hash-bound expansion reference. -->

TODO: Summarize the selected implementation approach, affected surfaces, proof strategy, and principal risks.

## Approach

TODO: Explain how this will be built and why this approach was selected.

## Affected surfaces

TODO: Identify the modules, contracts, data, and interfaces this touches. Expected paths are a planning aid; the authority on what actually changed remains reconciliation `[SPK:CON-031]`.

<!-- sflow:guidance Inspect relevant entry points, page/layout shells, assets, data/contracts, manifests and test/runtime setup. A browser title or theme may touch an entry HTML file as well as component styles; an API or CLI has different entry points. Map product changes to approved clauses and configuration to supporting files. Newly discovered implementation paths are reconciled in that phase through a narrow plan amendment or private preservation; they never require rewriting this approved plan. -->

| Surface | Change | Serves |
|---|---|---|
| `<path or module>` | <what changes> | [AVEREAGE:REQ-001] |

## Sequencing

TODO: State the implementation order and what each step unblocks.

## Test strategy

TODO: Explain how each authoritative clause will be proved. Add exactly one row per clause, using its fully qualified ID (for example, `AVEREAGE:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `avereage`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AVEREAGE:AC-001` | - | TODO | - | TODO |
| `AVEREAGE:REQ-001` | - | TODO | - | TODO |
| `AVEREAGE:REQ-002` | - | TODO | - | TODO |
| `AVEREAGE:REQ-003` | - | TODO | - | TODO |
| `AVEREAGE:REQ-004` | - | TODO | - | TODO |
| `AVEREAGE:REQ-005` | - | TODO | - | TODO |

<!-- sflow:guidance Fulfillment: new, modified, existing (behaviour already at the listed paths), removed, test-only (tests are the whole delivery; Expected paths is -), document, configuration, or evidence (retained files under this Story's evidence/ directory). Do not put screenshots in Planned tests or product-source rows. An evidence AC needs a primary visual/inspection Verification contract; file presence is not a visual pass. Observable result states what is observed. Multi-code-step plans add Steps to allocate each row. -->

## Correctness properties

<!-- sflow:guidance One row for each public function this plan adds or changes, and for each requirement that must hold for every input. Use a Property | Validates | Kind | Input domain | Function | Invariant table: Validates is the fully qualified clause ID in backticks; Kind is `property` (then Input domain, Function and Invariant say what is checked on every input), `example: <reason>` (examples prove it and the reason says why that is enough) or `not-applicable: <reason>`. When no function or requirement needs one, write `None: <reason>` instead of the table. The code step asks for a property test for each changed public function no row covers. An example row, written on one line so SFlow never reads it as a row: P1, `WORK-1:REQ-001`, property, number x between -1000 and 1000, `MathUtil.cos`, cos(-x) equals cos(x) and the result stays between -1 and 1. -->


| Property | Validates | Kind | Input domain | Function | Invariant |
| --- | --- | --- | --- | --- | --- |
| P1 | `AVEREAGE:AC-001` | property | TODO (input range; or set Kind to example: <reason>) | TODO (`name` or `Class.method`) | Unit tests verify the MEAN, MEDIAN, and MODE results (including MODE ties), existing rule-evaluation availability, and clear failure for empty or undefined… |
| P2 | `AVEREAGE:REQ-001` | property | TODO (input range; or set Kind to example: <reason>) | TODO (`name` or `Class.method`) | For any non-empty list of decimal numbers, MEAN returns their arithmetic mean as one decimal result. *(S1)* |
| P3 | `AVEREAGE:REQ-002` | property | TODO (input range; or set Kind to example: <reason>) | TODO (`name` or `Class.method`) | For any non-empty list of decimal numbers, MEDIAN returns the middle ordered value for an odd list, or the mean of the two middle ordered values for an even… |
| P4 | `AVEREAGE:REQ-003` | property | TODO (input range; or set Kind to example: <reason>) | TODO (`name` or `Class.method`) | For any non-empty list of decimal numbers, MODE returns a most-frequent value and selects the smallest value when the greatest frequency is tied. *(S1)* |
| P5 | `AVEREAGE:REQ-005` | property | TODO (input range; or set Kind to example: <reason>) | TODO (`name` or `Class.method`) | For empty input or an undefined selected statistic, the operation fails clearly and does not return a fabricated numeric result. *(S2)* |

## Independent check

<!-- sflow:guidance
The public function the independent check calls, so the Specification's rules run against the code outside its own tests. Name it in a fenced block tagged sflow-holdout holding one JSON object: target (node-test, pytest, junit5, go-test, cargo-test or swift-test), source (the product file that declares it) and function (`price` for node-test, `Class.method` for junit5, `package.Function` for go-test). When the Specification states no executable rule, write `None: <reason>` instead, and Ready for review says the independent check did not run. An example of the JSON, in a text block SFlow never runs:
```text
{"target": "junit5", "source": "src/main/java/demo/MathUtil.java", "function": "MathUtil.cos"}
```
-->

## Verification contracts

<!-- sflow:guidance
Optional for default automated tests, required for retained screenshot/inspection criteria. Use a Criterion | Slot | Method | Witness | Role | Required assurance table. For a screenshot AC, its Test strategy row has Fulfillment evidence and the exact Story evidence path under Expected paths. The contract has a primary visual (screen/scenario) or inspection (exact path) witness, with source-bound assurance. Prose describing a "primary visual verification contract" is not a contract row. Criterion must be an exact approved AC ID, Slot a lower-hyphen identifier, Method test/inspection/visual, and Role primary/supporting; scenario/reviewer prose belongs outside these cells. Never classify the screenshot as product source or an executable test. The Witness cell holds one backticked value and nothing else. Required assurance holds one word or stays empty: module-observed or exact-local-observed for a test, declared or source-bound for an inspection or visual witness. For example (a fenced example is never read as a contract):
```text
| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `ORDER:AC-001` | unit | test | `test/orders.test.js` | primary | module-observed |
| `ORDER:AC-002` | runbook | inspection | `docs/runbook.md` | primary | source-bound |
| `ORDER:AC-003` | screen | visual | `Order confirmation page` | primary | source-bound |
```
-->

## Supporting files

<!-- sflow:guidance Optional. List each file the code may change that cannot carry a @clause tag (a manifest, a lockfile, CI configuration, repository metadata, documentation): one exact backticked repository path per bullet, then its reason, for example: - `go.mod` — adds the ledger client, or - `.github/workflows/ci.yml` — runs the new job. Application source, tests and migrations are never supporting files: give them a clause row. Approval refuses any other changed path no clause claims. Delete this section when there are none. -->

## Constitution articles

TODO: List the constitution article IDs this plan is bound by `[SPK:REQ-100]`.

## Risks and rollback

TODO: Describe what could go wrong, how it would be detected, and how to roll it back.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=e5d11f55802d12997e560c4c1632167464d1331b3edb753440d8a7f18c929855 status=captured projection=approved-summary representation-sha256=sha256:b5bcbdb7acdabdce02c785939c80fb599a1886a7b9010efdfcf3cfa0724a540a brief-sha256=b5bcbdb7acdabdce02c785939c80fb599a1886a7b9010efdfcf3cfa0724a540a expansion=sfref:v1:story:avereage:c27c14a9fbfed83e2c5819925b0d142dbb7fa7bcf1d604deff412ae02c678635 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `avereage`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `e5d11f55802d12997e560c4c1632167464d1331b3edb753440d8a7f18c929855`

## Summary from “Agent brief”

Provide a central-tendency operation for the rule engine. A caller selects MEAN, MEDIAN, or MODE and supplies a list of decimal numbers; the operation returns one decimal result for valid input, and that result is available to the existing rule-evaluation flow. Empty input or an undefined result must fail clearly rather than yield a fabricated number. MODE ties resolve to the smallest tied value. No additional interface or behavior is requested.

## Actors

- **Rule-evaluation caller:** selects the central-tendency type and provides the values.
- **Rule evaluator:** consumes the computed decimal result in the existing rule-evaluation flow.

## User scenarios

### S1 — Evaluate a rule using a central-tendency result

**Priority:** P1
**Actor:** Rule-evaluation caller
**Context:** A non-empty list of decimal numbers is available for rule evaluation.

- **Given** a non-empty list of decimal numbers and a selected type of MEAN
  **When** the caller requests the central-tendency result
  **Then** the result is the arithmetic mean of the values as one decimal number.

- **Given** a non-empty list of decimal numbers and a selected type of MEDIAN
  **When** the caller requests the central-tendency result
  **Then** the result is the middle value after ordering an odd-length list, or the arithmetic mean of the two middle values for an even-length list.

- **Given** a non-empty list of decimal numbers and a selected type of MODE
  **When** the caller requests the central-tendency result
  **Then** the result is a value with the greatest frequency, choosing the smallest value if multiple values tie for greatest frequency.

- **Given** a valid central-tendency result
  **When** the existing rule-evaluation flow evaluates the rule
  **Then** it can use that result.

### S2 — Handle empty input

**Priority:** P1
**Actor:** Rule-evaluation caller

- **Given** an empty list of values
  **When** the caller requests a central-tendency result
  **Then** the operation fails clearly and does not return a fabricated numeric result.

## Failure and empty states

- **Empty:** An empty values list produces a clear failure and no numeric result.
- **Failure:** A selected statistic that has no defined result fails clearly; no error wording or failure representation is prescribed.
- **Partial:** Not applicable: this operation returns one result or fails; partial results are not requested.

## Permissions

Not applicable: no access-control or permission behavior is specified for this operation.

## Boundary conditions

- A non-empty list of decimal numbers is the input for a defined result.
- MEAN returns the arithmetic mean.
- MEDIAN uses the middle ordered value for an odd-length list and the mean of the two middle values for an even-length list.
- MODE returns a most-frequent value; when the maximum frequency is tied, return the smallest tied value.
- Empty input, or any input for which the selected statistic is undefined, fails clearly without returning a fabricated number.
- No limits on list size, numeric range, or precision are specified.

## Requirements

- For any non-empty list of decimal numbers, MEAN returns their arithmetic mean as one decimal result. *(S1)* [AVEREAGE:REQ-001]
- For any non-empty list of decimal numbers, MEDIAN returns the middle ordered value for an odd list, or the mean of the two middle ordered values for an even list. *(S1)* [AVEREAGE:REQ-002]
- For any non-empty list of decimal numbers, MODE returns a most-frequent value and selects the smallest value when the greatest frequency is tied. *(S1)* [AVEREAGE:REQ-003]
- The computed decimal result is available to the existing rule-evaluation flow without requiring an additional interface or behavior. *(S1)* [AVEREAGE:REQ-004]
- For empty input or an undefined selected statistic, the operation fails clearly and does not return a fabricated numeric result. *(S2)* [AVEREAGE:REQ-005]
- Unit tests verify the MEAN, MEDIAN, and MODE results (including MODE ties), existing rule-evaluation availability, and clear failure for empty or undefined input. *(S1, S2)* [AVEREAGE:AC-001] [scope:SRI-302075ced360]

## Non-functional requirements

None: no non-functional requirement was specified.

## Assumptions

- Decimal input and output use the numeric representation supported by the existing rule-evaluation flow; no particular language type or public API shape is prescribed.
- A MODE result is defined for a non-empty list of decimal numbers, including a list where every value occurs once; tied maximum frequencies follow the clarified smallest-value rule.

## Out of scope

- Adding a new user interface, endpoint, command-line interface, or rule-evaluation interface.
- Specifying numeric range, list-size limits, precision/rounding policy, or error wording.
- Changing rule-evaluation behavior beyond making the computed result available to its existing flow.

> Exact source expansion: `sfref:v1:story:avereage:c27c14a9fbfed83e2c5819925b0d142dbb7fa7bcf1d604deff412ae02c678635`. Use `singularity-flow show sfref:v1:story:avereage:c27c14a9fbfed83e2c5819925b0d142dbb7fa7bcf1d604deff412ae02c678635 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** How should the calculation connect to rule evaluation? _(version 1)_
  - **Answer:** Add a condition/operator in the existing rule contract.
- **Q-002:** Where the number list comes from _(version 1)_
  - **Answer:** Resolve a list from a field path in evaluation data.
- **Q-003:** What the condition compares _(version 1)_
  - **Answer:** Compare the statistic with the condition's existing numeric value/valueField using its comparison operator.
- **Q-004:** Which direction should govern the conflict between adding a condition/operator and the approved specification's no-additional-interface/behavior clause? _(version 1)_
  - **Answer:** Request a formal specification amendment to include a central-tendency rule condition/operator.
<!-- singularity-flow:planning-clarifications:end -->

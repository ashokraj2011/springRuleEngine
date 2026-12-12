# Implementation plan — claude-1

## Agent brief

Add a stateless central-tendency library boundary under the existing `com.ruleengine.engine` package, using the repository's established `BigDecimal` numeric convention from `ValueComparator`. Define a supported tendency type and a calculator method over a caller-owned numeric list; do not add an HTTP endpoint or modify the evaluator until an existing integration hook is identified. Cover mean, mode, median, even-sized median, decimal/negative values, determinism, and input immutability with focused JUnit 5 tests. The main risks are choosing a compatible public signature and preserving mode behavior where the specification defers to repository conventions.

## Approach

1. Reuse `BigDecimal` for inputs and results because `ValueComparator.toBigDecimal` already normalizes repository numeric values without floating-point precision loss.
2. Add a small enum for the three supported tendency types and a stateless calculator in `com.ruleengine.engine`; keep the method public and independent of Spring wiring unless an existing caller requires component injection.
3. Compute mean with `BigDecimal` arithmetic, median from a defensive sorted copy, and mode using a deterministic iteration/tie rule that matches any repository convention discovered during implementation. Do not mutate the supplied list.
4. Add a focused unit-test class alongside the existing Java tests. Keep rule-evaluator/API behavior unchanged because no current tendency interface or hook exists in the inspected codebase.
5. Run the repository's Maven test command and trace every approved clause to the new tests.

## Affected surfaces

The implementation adds a library API and unit tests only; existing REST contracts and rule-evaluation flow remain unchanged.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/engine/CentralTendency.java` | Defines the supported `MEAN`, `MODE`, and `MEDIAN` type values. | [CLAUDE-1:REQ-001] |
| `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | Exposes the public numeric calculation boundary and preserves caller input. | [CLAUDE-1:REQ-001], [CLAUDE-1:REQ-002], [CLAUDE-1:REQ-003], [CLAUDE-1:REQ-004] |
| `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | Verifies supported calculations, boundaries, determinism, and non-mutation. | [CLAUDE-1:AC-001] |

## Sequencing

First confirm the final numeric/signature convention against `ValueComparator`; then add the type and calculator, followed by focused unit tests. Run tests after the calculator and again after any mode or boundary adjustment. No API/controller migration is planned, so the new library boundary is independently usable by a later evaluator integration.

## Test strategy

Describe how each authoritative clause will be proved. Add exactly one row per clause, using its fully qualified ID (for example, `CLAUDE-1:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `claude-1`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `CLAUDE-1:AC-001` | - | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | test-only | JUnit tests cover all three types, negative/decimal values, even-sized median, deterministic results, and caller-list preservation. |
| `CLAUDE-1:REQ-001` | `src/main/java/com/ruleengine/engine/CentralTendency.java`, `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | A public method accepts a supported type and numeric list and returns the numeric result. |
| `CLAUDE-1:REQ-002` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | Mean and median retain negative/decimal values; even-sized median averages its two middle values. |
| `CLAUDE-1:REQ-003` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | Mode returns one deterministic value under the established repository convention. |
| `CLAUDE-1:REQ-004` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | Repeated calls are deterministic and the original list is unchanged. |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| Mean/median numeric correctness | `CLAUDE-1:REQ-002` | property | finite `BigDecimal` lists with negative, decimal, odd, and even sizes | `CentralTendencyCalculator.calculate` | mean equals the arithmetic average; median equals the middle value or average of the two middle sorted values |
| Determinism and non-mutation | `CLAUDE-1:REQ-004` | property | supported types and caller-owned finite `BigDecimal` lists | `CentralTendencyCalculator.calculate` | repeated results are equal and the input list has identical order and values after each call |

## Independent check

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `CLAUDE-1:AC-001` | central-tendency-unit | test | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | primary | module-observed |

## Supporting files

None: no manifest, CI, runtime configuration, or documentation change is planned.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The new public signature may conflict with an existing numeric convention; detect this during implementation by checking `ValueComparator` and existing model types before coding, and revise the open implementation boundary only through the planning decision route. Mode ties, no-repeat input, and empty/null input are intentionally delegated to established conventions or a later product decision; tests must not invent behavior. If the calculator is incompatible or tests expose a regression, remove the two new production files and their focused test file; existing API/evaluator behavior is unaffected because no existing caller is changed.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=515456b71fb42af1c9a76845327a374b626bc8408de69e4159ef746af18877d8 status=captured projection=approved-summary representation-sha256=sha256:875761d0e7d32e499c16710c0ff48bdcac9fd2f3b095951a7f8dd1a7d181cc68 brief-sha256=875761d0e7d32e499c16710c0ff48bdcac9fd2f3b095951a7f8dd1a7d181cc68 expansion=sfref:v1:story:claude-1:7656a5192430034da06f242cd60675fa1d438463c8fc235d07446760f173191f -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `claude-1`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `515456b71fb42af1c9a76845327a374b626bc8408de69e4159ef746af18877d8`

## Summary from “Agent brief”

The rule evaluator needs a public library method that computes one central-tendency value from a numeric list using `MEAN`, `MODE`, or `MEDIAN`. The rule evaluator is the caller; the method must return a numeric result, preserve the caller's list, and behave deterministically. Mean and median must support negative and decimal values, with an even-sized median averaging the two middle sorted values. Unit tests are the acceptance evidence. Empty/null inputs and mode cases not settled by existing repository conventions remain outside this specification's fixed behavior.

## Actors

The rule evaluator may call the central-tendency library method and consume its numeric result. A library maintainer implements the method and its unit tests. No end-user or authorization role is introduced by this library change.

## User scenarios

### S1 — Evaluating a rule with a supported central tendency

**Priority:** P1
**Actor:** Rule evaluator
**Context:** A numeric list and one supported tendency type are available.

- **Given** a supported type of `MEAN`, `MODE`, or `MEDIAN` and a numeric list
  **When** the evaluator calls the central-tendency method
  **Then** the method returns the corresponding numeric central-tendency result.

- **Given** negative or decimal numeric values
  **When** the evaluator requests `MEAN` or `MEDIAN`
  **Then** the method computes the result without excluding those values.

### S2 — Computing an even-sized median without changing inputs

**Priority:** P2

- **Given** an even-sized numeric list
  **When** the evaluator requests `MEDIAN`
  **Then** the method sorts conceptually as needed and returns the average of the two middle values.

- **Given** a caller-owned numeric list
  **When** the evaluator requests any supported tendency
  **Then** the caller's list remains unmodified and repeated calls with the same input are deterministic.

## Failure and empty states

- **Empty:** Empty or null input behavior is not fixed by the request; an existing repository convention, if present, governs it, otherwise it requires a later product decision before implementation.
- **Failure:** An unsupported tendency type or other invalid input behavior is not specified by the request and must follow an existing repository convention if one exists.
- **Partial:** Not applicable: this is a synchronous library calculation with no partial external state.

## Permissions

The rule evaluator and other existing library callers may invoke the method. This Story introduces no access-control boundary; callers without a library reference cannot invoke it, and no alternate response is specified.

## Boundary conditions

The supported tendency types are exactly `MEAN`, `MODE`, and `MEDIAN`. Numeric lists may contain negative and decimal values. An even-sized list uses the two middle values for median; empty/null input, unsupported types, and numeric special values are governed by existing repository conventions if established, otherwise they remain open for a later decision. The method is synchronous and has no Story-defined timeout or size limit.

## Requirements

- A public library method accepts one of `MEAN`, `MODE`, or `MEDIAN` plus a numeric list and returns the corresponding numeric result for the rule evaluator. *(S1)* [CLAUDE-1:REQ-001]
- `MEAN` and `MEDIAN` include negative and decimal values; `MEDIAN` averages the two middle values for an even-sized list. *(S1, S2)* [CLAUDE-1:REQ-002]
- `MODE` returns one deterministic result according to existing repository conventions, including tie or no-repeat cases where those conventions define behavior. *(S1)* [CLAUDE-1:REQ-003]
- The method does not mutate the caller's list and produces a deterministic result for repeated calls with the same input. *(S2)* [CLAUDE-1:REQ-004] [scope:SRI-0740874d4f1e]

- Unit tests cover `MEAN`, `MODE`, and `MEDIAN`, including negative and decimal values, even-sized median input, determinism, and preservation of the caller's list. *(S1, S2)* [CLAUDE-1:AC-001] [scope:SRI-302075ced360] [scope:SRI-0740874d4f1e]

## Non-functional requirements

None: this Story specifies library behavior and unit-test evidence, but no latency, throughput, availability, accessibility, privacy, or retention target.

## Assumptions

 - The repository's existing numeric type and public library conventions define the concrete class/package signature and numeric return representation.
 - The repository's existing conventions define empty/null input, unsupported type, numeric special-value, and unresolved mode-case behavior when available; otherwise those cases require a later product decision.
 - The evaluator supplies a numeric list and supported tendency type.

## Out of scope

This change does not define a UI, endpoint, persistence model, rule syntax, authorization policy, new numeric type, explicit error wording, size/performance target, or behavior for empty/null input and mode cases not established by repository conventions.

> Exact source expansion: `sfref:v1:story:claude-1:7656a5192430034da06f242cd60675fa1d438463c8fc235d07446760f173191f`. Use `singularity-flow show sfref:v1:story:claude-1:7656a5192430034da06f242cd60675fa1d438463c8fc235d07446760f173191f --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Repository inspection found no existing central-tendency class, method, enum, or rule-evaluator hook. To make the implementation plan concrete, which new library boundary should be used? This affects the public API and test location. _(version 1)_
  - **Answer:** Use existing numeric conventions after further repository design review
<!-- singularity-flow:planning-clarifications:end -->

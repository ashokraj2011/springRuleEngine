# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `claude-1`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `b99067d39c4918e35e551863dccbcf62ad7ecba0db225f5642dbc96621e84f5a`

## Summary from “Agent brief”

Add a stateless central-tendency library boundary under the existing `com.ruleengine.engine` package, using the repository's established `BigDecimal` numeric convention from `ValueComparator`. Define a supported tendency type and a calculator method over a caller-owned numeric list; do not add an HTTP endpoint or modify the evaluator until an existing integration hook is identified. Cover mean, mode, median, even-sized median, decimal/negative values, determinism, and input immutability with focused JUnit 5 tests. The main risks are choosing a compatible public signature and preserving mode behavior where the specification defers to repository conventions.

## Test strategy

Describe how each authoritative clause will be proved. Add exactly one row per clause, using its fully qualified ID (for example, `CLAUDE-1:REQ-001`, never only `REQ-001`). `Expected paths` and `Planned tests` must contain exact repository-relative paths in backticks; directories, globs, module names, and prose are not paths. Multiple exact paths may be listed as separate backticked values. For new/modified delivery, `Expected paths` contains product source only and `Planned tests` contains test files only; never repeat a test file in both columns. A test-only obligation uses fulfillment `test-only`, an unquoted dash (-) in Expected paths, and its exact tests under `Planned tests`. Never backtick the empty dash: that names a file. Retained screenshots/documents use fulfillment `evidence` and exact paths under `claude-1`'s Story evidence directory, not product source. A planned test never saves its capture straight to that path, because every later run would replace the reviewed file: it saves under its runner's output (for example `test-results/`), and the code step copies the image to the evidence path once, when it produces the evidence. For a genuinely non-testable clause, write `not-applicable:` followed by your concrete reviewed explanation in `Planned tests`. Do not use it to defer a test or to replace an unknown path. For approved visual/inspection proof without an executable test, write `verification: <AC-ID>` instead, naming its exact approved Criterion, and define the primary witness below. This is proof, not an exemption; human visual acceptance remains separate. Inherit all Specification methods.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `CLAUDE-1:AC-001` | - | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | test-only | JUnit tests cover all three types, negative/decimal values, even-sized median, deterministic results, and caller-list preservation. |
| `CLAUDE-1:REQ-001` | `src/main/java/com/ruleengine/engine/CentralTendency.java`, `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | A public method accepts a supported type and numeric list and returns the numeric result. |
| `CLAUDE-1:REQ-002` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | Mean and median retain negative/decimal values; even-sized median averages its two middle values. |
| `CLAUDE-1:REQ-003` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | Mode returns one deterministic value under the established repository convention. |
| `CLAUDE-1:REQ-004` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/engine/CentralTendencyCalculatorTest.java` | new | Repeated calls are deterministic and the original list is unchanged. |

## Risks and rollback

The new public signature may conflict with an existing numeric convention; detect this during implementation by checking `ValueComparator` and existing model types before coding, and revise the open implementation boundary only through the planning decision route. Mode ties, no-repeat input, and empty/null input are intentionally delegated to established conventions or a later product decision; tests must not invent behavior. If the calculator is incompatible or tests expose a regression, remove the two new production files and their focused test file; existing API/evaluator behavior is unaffected because no existing caller is changed.

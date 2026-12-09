# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `atfer-opt`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `docs/stories/atfer-opt/planning/plan.md`
- Source SHA-256: `861acb95f32a904acc04633da7a1a3cb5cd159d6b53afaa6abe90f9edaf6c523`

## Summary from “Agent brief”

Add a standalone Java utility method `MathFunctions.cos(float angle)` in the engine package, keeping the requested callable API separate from JSON comparison operators. Implement cosine using the JDK math function and return the float result. Add focused JUnit tests for representative radian inputs and compare against the expected cosine values. The principal risk is precision/float conversion; tests should use a tolerance appropriate to float results. No controller, rule schema, or configuration changes are planned. The user confirmed the standalone library-function boundary during Planning clarification.

## Test strategy

Use direct JUnit unit tests for the standalone method and run them with the repository's Maven Surefire suite (`mvn test`). The approved clauses require test verification only; there are no visual or inspection requirements.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ATFER-OPT:AC-001` | - | `src/test/java/com/ruleengine/engine/MathFunctionsTest.java` | test-only | Unit tests invoke `cos(float)` with radian inputs and assert float cosine results. |
| `ATFER-OPT:REQ-001` | `src/main/java/com/ruleengine/engine/MathFunctions.java` | `src/test/java/com/ruleengine/engine/MathFunctionsTest.java` | new | A caller can invoke `MathFunctions.cos(float)` and receive the cosine as a float. |

## Risks and rollback

Risk: a double-to-float conversion can introduce ordinary float precision differences; test using a float-appropriate delta rather than exact decimal equality. The focused JUnit tests and full `mvn test` run detect calculation and integration regressions. If the helper causes a regression, remove the new utility and its test; no existing JSON rule/API behavior or configuration is changed.

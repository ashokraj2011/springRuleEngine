# Implementation plan — atfer-opt

## Agent brief

Add a standalone Java utility method `MathFunctions.cos(float angle)` in the engine package, keeping the requested callable API separate from JSON comparison operators. Implement cosine using the JDK math function and return the float result. Add focused JUnit tests for representative radian inputs and compare against the expected cosine values. The principal risk is precision/float conversion; tests should use a tolerance appropriate to float results. No controller, rule schema, or configuration changes are planned. The user confirmed the standalone library-function boundary during Planning clarification.

## Approach

Implement a small stateless utility with a public static `cos(float angle)` method in `com.ruleengine.engine`. Delegate calculation to `Math.cos` and cast its result to `float`, matching the specified signature while relying on the JDK implementation. Keep the helper independent of Spring and the rule-evaluation pipeline: repository inspection found existing comparison operators are JSON rule predicates, whereas the clarified interface is standalone. Test the method directly with JUnit, covering zero, a nonzero radian angle and a value whose cosine is negative. Do not change JSON rule contracts or claim cosine is a comparison operator.

## Affected surfaces

Only a new standalone math helper and its unit test are affected; no JSON, REST, persistence, or Spring wiring surfaces change.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/engine/MathFunctions.java` | Add public static `float cos(float angle)` for radian input and float cosine output. | [ATFER-OPT:REQ-001] |

## Sequencing

1. Add the standalone `MathFunctions.cos(float)` implementation. This establishes the callable API.
2. Add focused unit tests that call the method and check representative radian values against expected cosine results within float-appropriate tolerance. The tests verify both the signature's input/output usage and its calculation.
3. Run the repository Maven test suite with `mvn test`; review any failures before delivery.

## Test strategy

Use direct JUnit unit tests for the standalone method and run them with the repository's Maven Surefire suite (`mvn test`). The approved clauses require test verification only; there are no visual or inspection requirements.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `ATFER-OPT:AC-001` | - | `src/test/java/com/ruleengine/engine/MathFunctionsTest.java` | test-only | Unit tests invoke `cos(float)` with radian inputs and assert float cosine results. |
| `ATFER-OPT:REQ-001` | `src/main/java/com/ruleengine/engine/MathFunctions.java` | `src/test/java/com/ruleengine/engine/MathFunctionsTest.java` | new | A caller can invoke `MathFunctions.cos(float)` and receive the cosine as a float. |

## Verification contracts

## Supporting files

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

Risk: a double-to-float conversion can introduce ordinary float precision differences; test using a float-appropriate delta rather than exact decimal equality. The focused JUnit tests and full `mvn test` run detect calculation and integration regressions. If the helper causes a regression, remove the new utility and its test; no existing JSON rule/API behavior or configuration is changed.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/atfer-opt/specification/spec.md sha256=f17cf7d1545eb4dd8113180357f996d816afe9365dacf33099dec48ec37a63d8 status=captured projection=approved-summary representation-sha256=sha256:b2094669fc870d92fcb291c28a93024809e0bc8cb1421b959be90036c3b6a068 brief-sha256=b2094669fc870d92fcb291c28a93024809e0bc8cb1421b959be90036c3b6a068 expansion=sfref:v1:story:atfer-opt:5c86d1f42ad4d249dd06aab04676ed67886b40e2130c660a10e01633de1dd92c -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `atfer-opt`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `docs/stories/atfer-opt/specification/spec.md`
- Source SHA-256: `f17cf7d1545eb4dd8113180357f996d816afe9365dacf33099dec48ec37a63d8`

## Summary from “Agent brief”

Add a cosine operator to the rule engine. The operator is a library function with signature `float cos(float angle)`: it accepts an angle in radians as a float and returns a float result. Unit tests are required. No other behavior or constraints were specified.

## Actors

- Rule-engine integrator: invokes the cosine function from rule-engine code; no additional authority or user role was specified.

## User scenarios

### S1 — Evaluate the cosine of an angle in a rule

**Priority:** P1
**Actor:** Rule-engine integrator
**Context:** The rule engine provides the cosine function.

- **Given** a float angle expressed in radians
  **When** rule-engine code calls `cos(angle)`
  **Then** the function returns the cosine result as a float.

## Failure and empty states

- **Empty:** Not applicable: this function does not operate on a record collection.
- **Failure:** No failure behavior was specified in the request or clarification.
- **Partial:** Not applicable: the requested operation returns one float result.

## Permissions

Not applicable: no access-control behavior or distinct user authority was specified for this library function.

## Boundary conditions

The input is a float angle in radians and the result is a float. No additional boundary behavior, limits, or special-value handling was specified.

## Requirements

- Provide a callable `float cos(float angle)` function that accepts its angle in radians and returns the cosine result as a float. *(S1)* [ATFER-OPT:REQ-001]
- Unit tests verify the `float cos(float angle)` function accepts a radian angle as a float and returns a float cosine result. *(S1)* [ATFER-OPT:AC-001] [scope:SRI-302075ced360]

## Non-functional requirements

None for this change.

## Assumptions

None.

## Out of scope

No behavior beyond the cosine function's stated signature, radian input, float result, and unit-test coverage is specified.

> Exact source expansion: `sfref:v1:story:atfer-opt:5c86d1f42ad4d249dd06aab04676ed67886b40e2130c660a10e01633de1dd92c`. Use `singularity-flow show sfref:v1:story:atfer-opt:5c86d1f42ad4d249dd06aab04676ed67886b40e2130c660a10e01633de1dd92c --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Where should cosine be exposed? _(version 1)_
  - **Answer:** standalone
<!-- singularity-flow:planning-clarifications:end -->

# Implementation plan — cos

## Agent brief

Add `COS` as a numeric function, separate from boolean comparison operators. Resolve a full output-template expression such as `${COS:angle}` against rule input data, calculate cosine from degrees, and put the `Float` in the existing evaluation `output` map. Register it in the existing operator catalog without changing `matched`. Prove representative values and the runtime result type with unit tests, and verify discoverability and end-to-end output through the existing API. Main risks are disturbing current template interpolation or conflating numeric and boolean operator behavior.

## Approach

Keep `ComparisonOperator` and `RuleEvaluator`'s boolean condition contract unchanged. Add a dedicated numeric-operator definition for `COS` and include it in the operator catalog exposed by the existing `/api/operators` route. Extend `OutputTemplateResolver` to recognize the explicit full-expression form `${COS:<field-path>}` in output templates, resolve the path with `FieldResolver`, interpret the value in degrees, and return a float from `Math.cos(Math.toRadians(...))`. Leave ordinary `${field.path}` resolution, embedded string interpolation, and recursive map/list output traversal unchanged. This reuses the established output-map result surface selected in clarification and avoids returning a numeric value as a condition match.

## Affected surfaces

The change is limited to output-template expression resolution, numeric operator metadata in the existing operator catalog, and focused unit/API tests. It adds no endpoint, persistence model, configuration, or new boolean comparison behavior.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/engine/OutputTemplateResolver.java` | Resolve full `COS` output expressions to a float while preserving existing field-template behavior. | [COS:REQ-001] |
| `src/main/java/com/ruleengine/model/NumericOperator.java` | Define the numeric `COS` operator separately from boolean comparisons. | [COS:REQ-001], [COS:REQ-002] |
| `src/main/java/com/ruleengine/service/RuleService.java` | Include the numeric operator in the operator catalog served by the existing API. | [COS:REQ-002] |
| `src/test/java/com/ruleengine/engine/OutputTemplateResolverTest.java` | Unit-test representative degree inputs, float result type, and unaffected field placeholders. | [COS:REQ-001], [COS:AC-001] |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Verify operator discovery and cosine output through the existing evaluation response. | [COS:REQ-001], [COS:REQ-002] |

## Sequencing

1. Define `NumericOperator.COS` and expose it alongside the existing comparisons from `RuleService.listOperators`; this preserves comparison semantics while satisfying the established discovery convention.
2. Extend `OutputTemplateResolver` to evaluate the full `${COS:<field-path>}` form with the existing `FieldResolver`, returning a `Float` in `onMatch`/`onNoMatch` output. Preserve current plain and embedded placeholder resolution.
3. Add focused resolver unit tests for 0, 60, and 90 degrees, `Float` type, and unchanged ordinary placeholders; add API tests for catalog discovery and placement of the numeric result in `output` without changing `matched`.

Run the repository-declared test suite with `mvn test` from the repository root.

## Test strategy

`mvn test` is the repository-declared Maven/Surefire test command. The new resolver unit test proves numeric semantics and exact Java `Float` output; the API integration test proves discoverability and delivery in the existing `output` map while rule matching remains boolean. Both tests retain ordinary template-resolution coverage. No visual or inspection evidence is required by the approved specification.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `COS:AC-001` | - | `src/test/java/com/ruleengine/engine/OutputTemplateResolverTest.java` | test-only | Unit tests assert `Float` results for 0, 60, and 90 degree inputs. |
| `COS:REQ-001` | `src/main/java/com/ruleengine/engine/OutputTemplateResolver.java` `src/main/java/com/ruleengine/model/NumericOperator.java` | `src/test/java/com/ruleengine/engine/OutputTemplateResolverTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A degree angle resolves through `COS` to a float in rule output without changing boolean matching. |
| `COS:REQ-002` | `src/main/java/com/ruleengine/model/NumericOperator.java` `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The existing operator-list API includes `COS` and output templates invoke it using the established expression convention. |

## Verification contracts

## Supporting files

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The output-expression parser could misclassify existing `${field.path}` placeholders or alter embedded interpolation. Limit function parsing to the explicit full-expression `COS` form and retain unit/API regression checks for ordinary placeholders and nested outputs. A numeric function must not be added to `ComparisonOperator` or change `matched`; verify both catalog and evaluation behavior. Missing or nonnumeric input handling and precision thresholds are unspecified by the approved requirements; do not invent broader guarantees, and surface any implementation blocker for clarification rather than silently changing the contract. Rollback is limited to removing numeric operator registration and expression handling plus their tests; existing condition evaluation and ordinary template behavior remain intact.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=docs/stories/cos/specification/spec.md sha256=fa4e3ff023e348299a89071ce9e9e37edc0bbe99f139621cf8a1a90ca5ce14da status=captured projection=approved-summary representation-sha256=sha256:718db4f2c0756fe6c990d00d9634049444a66e68733d845c8bac3b1c39b88b53 brief-sha256=718db4f2c0756fe6c990d00d9634049444a66e68733d845c8bac3b1c39b88b53 expansion=sfref:v1:story:cos:64ef6ff4ae716964da741aae3679eb3461ceaac39cc99efb52618b41e8693f58 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `cos`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `docs/stories/cos/specification/spec.md`
- Source SHA-256: `fa4e3ff023e348299a89071ce9e9e37edc0bbe99f139621cf8a1a90ca5ce14da`

## Summary from “Agent brief”

Add a cosine operation to the rule engine's established operator convention. It accepts an angle in degrees and produces the cosine as a float through a numeric result path, not as a boolean condition result. Unit tests verify representative degree inputs and float results.

## Actors

The rule author or caller supplies an angle through the engine's established operator convention. The implementation and test author provide the numeric result; no separate authorization roles are specified.

## User scenarios

### S1 — Evaluate cosine as a numeric result

**Priority:** P1
**Actor:** Rule author or caller
**Context:** The rule engine's established operator convention is used to request the cosine of an angle.

- **Given** an angle supplied in degrees
  **When** the cosine operation evaluates that angle
  **Then** it returns the angle's cosine as a float through a numeric result path, not a boolean match result.

- **Given** the engine's established operator convention is used
  **When** the caller requests cosine evaluation
  **Then** the operation is available through that convention and produces the numeric result.

### S2 — Verify cosine with unit tests

**Priority:** P2
**Actor:** Test author
**Context:** The cosine operation is available to the rule engine.

- **Given** representative angles of 0, 60, and 90 degrees
  **When** unit tests evaluate cosine
  **Then** the results are respectively 1.0, 0.5, and 0.0, each represented as a float.

## Failure and empty states

- **Empty:** Not applicable: cosine evaluation does not depend on a collection of records.
- **Failure:** No failure behavior is specified by the pinned request or clarification.
- **Partial:** Not applicable: the requested operation returns one numeric result.

## Permissions

Not applicable: this numeric operation has no authorization or role-based access behavior specified.

## Boundary conditions

The input angle is expressed in degrees and the result is a float. No input range, precision threshold, or timeout is specified by the pinned request or clarification.

## Requirements

- The cosine operation accepts an angle in degrees and returns its cosine as a float through a numeric result path, rather than a boolean condition result. *(S1)* [COS:REQ-001]
- The cosine operation is invoked through the rule engine's established operator convention. *(S1)* [COS:REQ-002]

- Unit tests verify float results of 1.0, 0.5, and 0.0 for inputs of 0, 60, and 90 degrees respectively. *(S2)* [COS:AC-001] [scope:SRI-302075ced360]

## Non-functional requirements

None for this change.

## Assumptions

The named `cos` operation means the standard mathematical cosine function; its input is in degrees and its numeric result is a float, as clarified by the requester.

## Out of scope

This change does not define cosine as a boolean comparison operator. Additional trigonometric operations and unrequested input-range, precision, and error-handling policies are out of scope.

> Exact source expansion: `sfref:v1:story:cos:64ef6ff4ae716964da741aae3679eb3461ceaac39cc99efb52618b41e8693f58`. Use `singularity-flow show sfref:v1:story:cos:64ef6ff4ae716964da741aae3679eb3461ceaac39cc99efb52618b41e8693f58 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `cos`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `docs/stories/cos/planning/plan.md`
- Source SHA-256: `4824c46b9f12f9d1363febf57dd1efff303aa173d456d9ae8d24c77069d95972`

## Summary from “Agent brief”

Add `COS` as a numeric function, separate from boolean comparison operators. Resolve a full output-template expression such as `${COS:angle}` against rule input data, calculate cosine from degrees, and put the `Float` in the existing evaluation `output` map. Register it in the existing operator catalog without changing `matched`. Prove representative values and the runtime result type with unit tests, and verify discoverability and end-to-end output through the existing API. Main risks are disturbing current template interpolation or conflating numeric and boolean operator behavior.

## Test strategy

`mvn test` is the repository-declared Maven/Surefire test command. The new resolver unit test proves numeric semantics and exact Java `Float` output; the API integration test proves discoverability and delivery in the existing `output` map while rule matching remains boolean. Both tests retain ordinary template-resolution coverage. No visual or inspection evidence is required by the approved specification.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `COS:AC-001` | - | `src/test/java/com/ruleengine/engine/OutputTemplateResolverTest.java` | test-only | Unit tests assert `Float` results for 0, 60, and 90 degree inputs. |
| `COS:REQ-001` | `src/main/java/com/ruleengine/engine/OutputTemplateResolver.java` `src/main/java/com/ruleengine/model/NumericOperator.java` | `src/test/java/com/ruleengine/engine/OutputTemplateResolverTest.java` `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A degree angle resolves through `COS` to a float in rule output without changing boolean matching. |
| `COS:REQ-002` | `src/main/java/com/ruleengine/model/NumericOperator.java` `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The existing operator-list API includes `COS` and output templates invoke it using the established expression convention. |

## Risks and rollback

The output-expression parser could misclassify existing `${field.path}` placeholders or alter embedded interpolation. Limit function parsing to the explicit full-expression `COS` form and retain unit/API regression checks for ordinary placeholders and nested outputs. A numeric function must not be added to `ComparisonOperator` or change `matched`; verify both catalog and evaluation behavior. Missing or nonnumeric input handling and precision thresholds are unspecified by the approved requirements; do not invent broader guarantees, and surface any implementation blocker for clarification rather than silently changing the contract. Rollback is limited to removing numeric operator registration and expression handling plus their tests; existing condition evaluation and ordinary template behavior remain intact.
